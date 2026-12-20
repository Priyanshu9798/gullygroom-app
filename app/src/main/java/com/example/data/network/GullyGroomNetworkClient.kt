package com.example.data.network

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Network client engineered for the GullyGroom Spring Boot security model:
 * - CookieJar storing HttpOnly `gg_refresh_token` and `XSRF-TOKEN` cookies
 * - Automatic `X-Correlation-Id` UUID header per request
 * - Automatic CSRF token header (`X-XSRF-TOKEN`) on mutating auth requests
 * - Bearer JWT Authorization header when signed in
 * - RFC 7807 ProblemDetail error decoding
 */
class InMemoryCookieJar : CookieJar {
    private val store = ConcurrentHashMap<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val list = store.getOrPut(url.host) { mutableListOf() }
        synchronized(list) {
            cookies.forEach { incoming ->
                list.removeAll { it.name == incoming.name && it.path == incoming.path }
                if (incoming.expiresAt > System.currentTimeMillis()) {
                    list.add(incoming)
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

    fun clear() = store.clear()
}

class GullyGroomNetworkClient(
    baseUrl: String = BuildConfig.API_BASE_URL,
) {
    private val cookieJar = InMemoryCookieJar()
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var accessToken: String? = null

    @Volatile
    private var csrfHeaderName: String? = null

    @Volatile
    private var csrfToken: String? = null

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val original = chain.request()
            val builder = original.newBuilder()
                .header("Accept", "application/json")
                .header("X-Correlation-Id", UUID.randomUUID().toString())

            val token = accessToken
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }

            val isMutating = original.method in setOf("POST", "PUT", "PATCH", "DELETE")
            val headerName = csrfHeaderName
            val csrf = csrfToken
            if (isMutating && !headerName.isNullOrBlank() && !csrf.isNullOrBlank()) {
                builder.header(headerName, csrf)
            }

            chain.proceed(builder.build())
        }
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            },
        )
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val publicApi: GullyGroomPublicApi = retrofit.create(GullyGroomPublicApi::class.java)
    val authApi: GullyGroomAuthApi = retrofit.create(GullyGroomAuthApi::class.java)
    val userApi: GullyGroomUserApi = retrofit.create(GullyGroomUserApi::class.java)
    val ownerApi: GullyGroomOwnerApi = retrofit.create(GullyGroomOwnerApi::class.java)
    val adminApi: GullyGroomAdminApi = retrofit.create(GullyGroomAdminApi::class.java)
    val bookingApi: GullyGroomBookingApi = retrofit.create(GullyGroomBookingApi::class.java)

    fun setAccessToken(token: String?) {
        accessToken = token
    }

    fun clearSession() {
        accessToken = null
        csrfToken = null
        csrfHeaderName = null
        cookieJar.clear()
    }

    suspend fun ensureCsrf(): CsrfTokenResponseDto {
        val response = authApi.getCsrf()
        csrfToken = response.token
        csrfHeaderName = response.headerName
        return response
    }

    fun parseError(throwable: Throwable): String {
        if (throwable is HttpException) {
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
            return defaultHttpMessage(throwable.code())
        }
        return "Unable to reach the GullyGroom server."
    }

    private fun defaultHttpMessage(code: Int): String = when (code) {
        400, 422 -> "Check the submitted details."
        401 -> "Sign in again to continue."
        403 -> "Access denied for this action."
        404 -> "The requested resource was not found."
        409 -> "This record changed. Refresh and try again."
        429 -> "Too many attempts. Please wait before trying again."
        in 500..599 -> "The service is temporarily unavailable."
        else -> "The request could not be completed."
    }

    companion object {
        val isBackendUrlConfigured: Boolean
            get() = BuildConfig.API_BASE_URL.isNotBlank() &&
                !BuildConfig.API_BASE_URL.contains("example")
    }
}
