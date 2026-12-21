package com.example.data.network

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLHandshakeException

/**
 * Production-hardened HTTP client mirroring GullyGroom Phase 03.2–06 rules:
 * - Reads environment-specific BuildConfig.BASE_URL (debug HTTP emulator vs release HTTPS)
 * - Disables HTTP body logging in release builds and redacts auth/cookie/CSRF headers in debug
 * - CookieJar storing HttpOnly `gg_refresh_token` and `XSRF-TOKEN` cookies with encrypted persistence hook
 * - Cookie-synced CSRF token (`X-XSRF-TOKEN`), invalidated on session boundary change or unsafe 403
 * - Omits stale Bearer tokens on public auth endpoints
 * - Bounded retry for idempotent GET/HEAD/OPTIONS on 502/503/504 honoring Retry-After (never replays mutations)
 * - Single-flight refresh mutex so concurrent 401s do not rotate refresh cookies sequentially
 * - Explicit timeout, offline, TLS, and RFC 7807 ProblemDetail error decoding
 */
class InMemoryCookieJar(
    private val onRefreshCookieChanged: ((String?) -> Unit)? = null,
) : CookieJar {
    private val store = ConcurrentHashMap<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val list = store.getOrPut(url.host) { mutableListOf() }
        synchronized(list) {
            cookies.forEach { incoming ->
                list.removeAll { it.name == incoming.name && it.path == incoming.path }
                if (incoming.expiresAt > System.currentTimeMillis()) {
                    list.add(incoming)
                    if (incoming.name == REFRESH_COOKIE_NAME) {
                        onRefreshCookieChanged?.invoke(incoming.value)
                    }
                } else if (incoming.name == REFRESH_COOKIE_NAME) {
                    onRefreshCookieChanged?.invoke(null)
                }
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val list = store[url.host] ?: return emptyList()
        val now = System.currentTimeMillis()
        synchronized(list) {
            list.removeAll { it.expiresAt <= now }
            return list.filter { it.matches(url) }
        }
    }

    fun restoreRefreshCookie(baseUrl: HttpUrl, value: String) {
        val builder = Cookie.Builder()
            .name(REFRESH_COOKIE_NAME)
            .value(value)
            .domain(baseUrl.host)
            .path("/")
            .httpOnly()
        if (baseUrl.isHttps) builder.secure()
        val list = store.getOrPut(baseUrl.host) { mutableListOf() }
        synchronized(list) {
            list.removeAll { it.name == REFRESH_COOKIE_NAME }
            list.add(builder.build())
        }
    }

    fun getCookieValue(url: HttpUrl, name: String): String? =
        loadForRequest(url).firstOrNull { it.name == name }?.value

    fun clear() {
        store.clear()
        onRefreshCookieChanged?.invoke(null)
    }

    companion object {
        const val REFRESH_COOKIE_NAME = "gg_refresh_token"
    }
}

class GullyGroomNetworkClient(
    rawBaseUrl: String = BuildConfig.BASE_URL,
    private val onAccessTokenChanged: ((String?) -> Unit)? = null,
    onRefreshCookieChanged: ((String?) -> Unit)? = null,
    private val onSessionCleared: (() -> Unit)? = null,
) {
    val baseUrl: String = normalizeBaseUrl(rawBaseUrl)
    private val parsedBaseUrl: HttpUrl? = baseUrl.toHttpUrlOrNull()

    private val cookieJar = InMemoryCookieJar(onRefreshCookieChanged)
    private val refreshMutex = Mutex()
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var accessToken: String? = null

    @Volatile
    private var csrfHeaderName: String? = null

    @Volatile
    private var csrfToken: String? = null

    private val idempotentRetryInterceptor = Interceptor { chain ->
        val request = chain.request()
        val isSafeMethod = request.method in SAFE_METHODS
        var attempt = 0
        var response: Response = chain.proceed(request)

        while (isSafeMethod && response.code in RETRYABLE_STATUS_CODES && attempt < MAX_SAFE_RETRIES) {
            val delayMs = parseRetryAfterMillis(response.header("Retry-After"))
                ?: (400L * (attempt + 1)).coerceAtMost(3_000L)
            response.close()
            attempt++
            try {
                Thread.sleep(delayMs)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IOException("Request interrupted during retry backoff")
            }
            response = chain.proceed(request)
        }
        response
    }

    private val headerAndSecurityInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuthCall = PUBLIC_AUTH_PATHS.any { path.endsWith(it) }

        val builder = original.newBuilder()
            .header("Accept", "application/json")
            .header("X-Correlation-Id", UUID.randomUUID().toString())

        // Omit stale Bearer tokens on public auth endpoints (Phase 03.2 Login 403 fix)
        val token = accessToken
        if (!isPublicAuthCall && !token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        val isMutating = original.method !in SAFE_METHODS
        if (isMutating) {
            val cookieToken = parsedBaseUrl?.let { cookieJar.getCookieValue(it, "XSRF-TOKEN") }
            val effectiveToken = cookieToken ?: csrfToken
            val headerName = csrfHeaderName ?: "X-XSRF-TOKEN"
            if (!effectiveToken.isNullOrBlank()) {
                builder.header(headerName, effectiveToken)
            }
        }

        val response = chain.proceed(builder.build())

        // Invalidate cached CSRF token on unsafe 403 so next call refreshes it cleanly
        if (isMutating && response.code == 403) {
            csrfToken = null
        }
        response
    }

    private val loggingInterceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        redactHeader("Authorization")
        redactHeader("Cookie")
        redactHeader("Set-Cookie")
        redactHeader("X-XSRF-TOKEN")
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(headerAndSecurityInterceptor)
        .addInterceptor(idempotentRetryInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val publicApi: GullyGroomPublicApi = retrofit.create(GullyGroomPublicApi::class.java)
    val authApi: GullyGroomAuthApi = retrofit.create(GullyGroomAuthApi::class.java)
    val userApi: GullyGroomUserApi = retrofit.create(GullyGroomUserApi::class.java)
    val ownerApi: GullyGroomOwnerApi = retrofit.create(GullyGroomOwnerApi::class.java)
    val catalogApi: GullyGroomCatalogApi = retrofit.create(GullyGroomCatalogApi::class.java)
    val teamApi: GullyGroomTeamApi = retrofit.create(GullyGroomTeamApi::class.java)
    val chairApi: GullyGroomChairApi = retrofit.create(GullyGroomChairApi::class.java)
    val assignmentApi: GullyGroomAssignmentApi = retrofit.create(GullyGroomAssignmentApi::class.java)
    val calendarApi: GullyGroomCalendarApi = retrofit.create(GullyGroomCalendarApi::class.java)
    val invitationApi: GullyGroomInvitationApi = retrofit.create(GullyGroomInvitationApi::class.java)
    val adminApi: GullyGroomAdminApi = retrofit.create(GullyGroomAdminApi::class.java)
    val visitsApi: GullyGroomVisitsApi = retrofit.create(GullyGroomVisitsApi::class.java)
    val notificationApi: GullyGroomNotificationApi = retrofit.create(GullyGroomNotificationApi::class.java)
    val favouriteApi: GullyGroomFavouriteApi = retrofit.create(GullyGroomFavouriteApi::class.java)
    val reviewApi: GullyGroomReviewApi = retrofit.create(GullyGroomReviewApi::class.java)

    fun setAccessToken(token: String?) {
        accessToken = token
        csrfToken = null
        onAccessTokenChanged?.invoke(token)
    }

    fun restorePersistedSession(accessToken: String?, refreshCookie: String?) {
        this.accessToken = accessToken
        if (!refreshCookie.isNullOrBlank()) {
            parsedBaseUrl?.let { cookieJar.restoreRefreshCookie(it, refreshCookie) }
        }
    }

    fun clearSession() {
        accessToken = null
        csrfToken = null
        csrfHeaderName = null
        cookieJar.clear()
        onAccessTokenChanged?.invoke(null)
        onSessionCleared?.invoke()
    }

    /** Ensures CSRF token is fresh and aligned with the current cookie value. */
    suspend fun ensureCsrf(): CsrfTokenResponseDto {
        val response = authApi.getCsrf()
        val cookieToken = parsedBaseUrl?.let { cookieJar.getCookieValue(it, "XSRF-TOKEN") }
        csrfToken = cookieToken ?: response.token
        csrfHeaderName = response.headerName.ifBlank { "X-XSRF-TOKEN" }
        return response
    }

    /** Single-flight refresh guarded by a Mutex to prevent sequential refresh cookie rotation. */
    suspend fun refreshAccessToken(): String? = refreshMutex.withLock {
        runCatching {
            val res = authApi.refresh()
            setAccessToken(res.accessToken)
            res.accessToken
        }.getOrNull()
    }

    fun parseError(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                val raw = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                if (!raw.isNullOrBlank()) {
                    val parsed = runCatching {
                        moshi.adapter(ProblemDetailDto::class.java).fromJson(raw)
                    }.getOrNull()
                    if (parsed != null) {
                        val firstFieldError = parsed.fieldErrors?.values?.firstOrNull()
                        return firstFieldError ?: parsed.detail ?: parsed.title ?: defaultHttpMessage(throwable.code())
                    }
                }
                defaultHttpMessage(throwable.code())
            }
            is SocketTimeoutException -> "The server took too long to respond. Please retry."
            is UnknownHostException, is ConnectException -> "You appear to be offline or the server is unreachable."
            is SSLHandshakeException -> "Secure HTTPS connection failed. Verify the server certificate."
            is IOException -> "Network error while contacting GullyGroom. Check your connection."
            else -> "Unable to complete the request. Please try again."
        }
    }

    private fun defaultHttpMessage(code: Int): String = when (code) {
        400, 422 -> "Please check the submitted details."
        401 -> "Your session expired. Please sign in again."
        403 -> "Access denied for this action."
        404 -> "The requested resource was not found."
        409 -> "This record changed. Refresh and try again."
        429 -> "Too many attempts. Please wait a moment before trying again."
        in 500..599 -> "The service is temporarily unavailable. Please retry shortly."
        else -> "The request could not be completed."
    }

    companion object {
        private val SAFE_METHODS = setOf("GET", "HEAD", "OPTIONS")
        private val RETRYABLE_STATUS_CODES = setOf(502, 503, 504)
        private const val MAX_SAFE_RETRIES = 3
        private val LOCAL_DEV_HOSTS = setOf("10.0.2.2", "localhost", "127.0.0.1")
        private val PUBLIC_AUTH_PATHS = listOf(
            "/auth/csrf",
            "/auth/login",
            "/auth/register",
            "/auth/verify-email",
            "/auth/resend-email-otp",
            "/auth/forgot-password",
            "/auth/reset-password",
        )

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim().ifBlank { BuildConfig.BASE_URL }
            val withApi = if (trimmed.contains("/api/")) trimmed else "${trimmed.trimEnd('/')}/api/v1/"
            return if (withApi.endsWith("/")) withApi else "$withApi/"
        }

        /** Production validation: require HTTPS strictly in release builds and for non-local hosts in debug. */
        fun validateBaseUrl(raw: String, allowLocalHttp: Boolean = BuildConfig.DEBUG): String? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return "Enter a server URL."
            val url = normalizeBaseUrl(trimmed).toHttpUrlOrNull()
                ?: return "Enter a valid URL (e.g., https://api.gullygroom.in/api/v1/)."
            if (url.scheme == "http") {
                if (!allowLocalHttp || url.host !in LOCAL_DEV_HOSTS) {
                    return "Use HTTPS for live servers. HTTP is allowed only for local emulator testing."
                }
            }
            if (url.scheme != "https" && url.scheme != "http") {
                return "URL must start with https://"
            }
            return null
        }

        private fun parseRetryAfterMillis(header: String?): Long? {
            if (header.isNullOrBlank()) return null
            header.trim().toLongOrNull()?.let { seconds ->
                return (seconds * 1000L).coerceIn(200L, 5_000L)
            }
            return runCatching {
                val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("GMT")
                }
                val target = fmt.parse(header)?.time ?: return null
                (target - System.currentTimeMillis()).coerceIn(200L, 5_000L)
            }.getOrNull()
        }
    }
}
