package com.example.data.repository

import com.example.data.network.AdminDecisionRequestDto
import com.example.data.network.ApiStatusResponseDto
import com.example.data.network.BookingOptionsDto
import com.example.data.network.ChairRequestDto
import com.example.data.network.CreateShopRequestDto
import com.example.data.network.GullyGroomNetworkClient
import com.example.data.network.HoldVisitRequestDto
import com.example.data.network.LoginRequestDto
import com.example.data.network.OwnerShopResponseDto
import com.example.data.network.PolicyRequestDto
import com.example.data.network.PolicyResponseDto
import com.example.data.network.PublicReviewsResponseDto
import com.example.data.network.PublicServiceDto
import com.example.data.network.PublicShopDetailResponseDto
import com.example.data.network.PublicShopSummaryResponseDto
import com.example.data.network.PublicStaffDto
import com.example.data.network.RazorpayVerifyRequestDto
import com.example.data.network.RegisterRequestDto
import com.example.data.network.RegisterResponseDto
import com.example.data.network.ResendEmailOtpRequestDto
import com.example.data.network.ReviewCreateRequestDto
import com.example.data.network.ReviewReplyRequestDto
import com.example.data.network.ServiceItemRequestDto
import com.example.data.network.SessionResponseDto
import com.example.data.network.StaffProfileRequestDto
import com.example.data.network.StaffStatusRequestDto
import com.example.data.network.UpdateProfileRequestDto
import com.example.data.network.UpdateShopRequestDto
import com.example.data.network.UserMeResponseDto
import com.example.data.network.VerifyEmailRequestDto
import com.example.data.network.VisitDecisionDto
import com.example.data.network.VisitListResponseDto
import com.example.data.network.VisitPickDto
import com.example.data.network.VisitQuoteDto
import com.example.data.network.VisitReviewStatusDto
import com.example.data.network.VisitSlotSearchDto
import retrofit2.HttpException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val isUnauthorized: Boolean = false,
        val isOffline: Boolean = false,
        val isTimeout: Boolean = false,
    ) : ApiResult<Nothing>
}

/**
 * Production repository wrapping every GullyGroom Spring Boot API group.
 * - Maps RFC 7807 ProblemDetail, timeout, TLS, and offline errors into typed ApiResult.Error
 * - Performs single-flight access-token refresh once on HTTP 401 for protected calls
 * - Clears persisted credentials and notifies listener when refresh fails or returns 401
 * - Never returns fake or fallback domain records on failure
 */
class GullyGroomRepository(
    @Volatile var client: GullyGroomNetworkClient,
    var onSessionExpired: (() -> Unit)? = null,
) {
    private suspend fun <T> safeCall(
        requiresAuth: Boolean = false,
        block: suspend (GullyGroomNetworkClient) -> T,
    ): ApiResult<T> {
        val current = client
        return try {
            ApiResult.Success(block(current))
        } catch (err: HttpException) {
            if (requiresAuth && err.code() == 401) {
                val refreshed = current.refreshAccessToken()
                if (!refreshed.isNullOrBlank()) {
                    return try {
                        ApiResult.Success(block(current))
                    } catch (retryErr: HttpException) {
                        if (retryErr.code() == 401) {
                            current.clearSession()
                            onSessionExpired?.invoke()
                        }
                        toError(current, retryErr)
                    } catch (retryErr: Throwable) {
                        toError(current, retryErr)
                    }
                } else {
                    current.clearSession()
                    onSessionExpired?.invoke()
                }
            }
            toError(current, err)
        } catch (err: Throwable) {
            toError(current, err)
        }
    }

    private fun toError(current: GullyGroomNetworkClient, err: Throwable): ApiResult.Error {
        val code = (err as? HttpException)?.code()
        val isTimeout = err is java.net.SocketTimeoutException
        return ApiResult.Error(
            message = current.parseError(err),
            statusCode = code,
            isUnauthorized = code == 401,
            isOffline = err !is HttpException && !isTimeout,
            isTimeout = isTimeout,
        )
    }

    // --- Health & Public Discovery ---

    suspend fun getStatus(): ApiResult<ApiStatusResponseDto> =
        safeCall { it.publicApi.getStatus() }

    suspend fun listShops(
        city: String? = null,
        shopType: String? = null,
        query: String? = null,
        topRated: Boolean = false,
        page: Int = 0,
        size: Int = 50,
    ): ApiResult<List<PublicShopSummaryResponseDto>> = safeCall {
        it.publicApi.listShops(
            city = city?.takeIf { c -> c.isNotBlank() },
            shopType = shopType?.takeIf { t -> t.isNotBlank() },
            query = query?.takeIf { q -> q.isNotBlank() },
            topRated = topRated,
            page = page,
            size = size,
        ).items.orEmpty()
    }

    suspend fun getShopDetail(slug: String): ApiResult<PublicShopDetailResponseDto> =
        safeCall { it.publicApi.getShopDetail(slug) }

    suspend fun listShopServices(slug: String): ApiResult<List<PublicServiceDto>> =
        safeCall { it.publicApi.listShopServices(slug) }

    suspend fun listShopStaff(slug: String): ApiResult<List<PublicStaffDto>> =
        safeCall { it.publicApi.listShopStaff(slug) }

    suspend fun listShopReviews(slug: String, order: String = "NEWEST"): ApiResult<PublicReviewsResponseDto> =
        safeCall { it.publicApi.listShopReviews(slug = slug, order = order) }

    // --- Authentication ---

    suspend fun login(identifier: String, password: String): ApiResult<UserMeResponseDto> = safeCall {
        it.ensureCsrf()
        val token = it.authApi.login(LoginRequestDto(identifier = identifier.trim(), password = password))
        it.setAccessToken(token.accessToken)
        it.userApi.getMe()
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        mobile: String?,
        role: String,
    ): ApiResult<RegisterResponseDto> = safeCall {
        it.ensureCsrf()
        it.authApi.register(
            RegisterRequestDto(
                fullName = fullName.trim(),
                email = email.trim(),
                password = password,
                mobile = mobile?.trim()?.takeIf { m -> m.isNotEmpty() },
                role = role,
                termsAccepted = true,
            ),
        )
    }

    suspend fun verifyEmail(email: String, otp: String): ApiResult<String> = safeCall {
        it.ensureCsrf()
        it.authApi.verifyEmail(VerifyEmailRequestDto(email.trim(), otp.trim())).message
    }

    suspend fun resendEmailOtp(email: String): ApiResult<String> = safeCall {
        it.ensureCsrf()
        it.authApi.resendEmailOtp(ResendEmailOtpRequestDto(email.trim())).message
    }

    suspend fun logout(): ApiResult<Unit> = safeCall {
        runCatching {
            it.ensureCsrf()
            it.authApi.logout()
        }
        it.clearSession()
    }

    suspend fun getMe(): ApiResult<UserMeResponseDto> =
        safeCall(requiresAuth = true) { it.userApi.getMe() }

    suspend fun updateMe(
        fullName: String?,
        reminderChannel: String?,
        reminderLeadMinutes: Int?,
    ): ApiResult<UserMeResponseDto> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.userApi.updateMe(
            UpdateProfileRequestDto(
                fullName = fullName?.trim()?.takeIf { n -> n.isNotEmpty() },
                reminderChannel = reminderChannel,
                reminderLeadMinutes = reminderLeadMinutes,
            ),
        )
    }

    suspend fun getSessions(): ApiResult<List<SessionResponseDto>> =
        safeCall(requiresAuth = true) { it.userApi.getSessions() }

    suspend fun revokeSession(sessionId: String): ApiResult<Unit> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.userApi.revokeSession(sessionId)
    }

    // --- Favourites ---

    suspend fun listFavourites() = safeCall(requiresAuth = true) { it.favouriteApi.listFavourites() }

    suspend fun saveFavourite(slug: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.favouriteApi.saveFavourite(slug)
    }

    suspend fun removeFavourite(slug: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.favouriteApi.removeFavourite(slug)
    }

    // --- Notifications ---

    suspend fun listNotifications() = safeCall(requiresAuth = true) { it.notificationApi.listNotifications() }

    suspend fun markNotificationRead(id: Long) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.notificationApi.markRead(id)
    }

    suspend fun markAllNotificationsRead() = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.notificationApi.markAllRead()
    }

    suspend fun setRemindersEnabled(enabled: Boolean) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.notificationApi.setRemindersEnabled(enabled)
    }

    suspend fun setOptionalConsent(kind: String, enabled: Boolean) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.notificationApi.setOptionalConsent(kind, enabled)
    }

    // --- Visits & Booking ---

    suspend fun getBookingOptions(slug: String): ApiResult<BookingOptionsDto> =
        safeCall(requiresAuth = true) { it.visitsApi.getOptions(slug) }

    suspend fun searchSlots(search: VisitSlotSearchDto): ApiResult<List<VisitQuoteDto>> =
        safeCall(requiresAuth = true) { it.visitsApi.searchSlots(search) }

    suspend fun quoteVisit(pick: VisitPickDto): ApiResult<VisitQuoteDto> =
        safeCall(requiresAuth = true) { it.visitsApi.quote(pick) }

    suspend fun holdVisit(request: HoldVisitRequestDto): ApiResult<String> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.visitsApi.holdVisit(request).id
    }

    suspend fun listVisits(owner: Boolean = false, staff: Boolean = false): ApiResult<VisitListResponseDto> =
        safeCall(requiresAuth = true) { it.visitsApi.listVisits(owner = owner, staff = staff) }

    suspend fun performVisitAction(
        visitId: String,
        action: String,
        decision: VisitDecisionDto? = null,
    ): ApiResult<Map<String, String>> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.visitsApi.performAction(visitId, action, decision)
    }

    suspend fun verifyPayment(visitId: String, request: RazorpayVerifyRequestDto) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.visitsApi.verifyPayment(visitId, request)
    }

    // --- Reviews & Reputation ---

    suspend fun getVisitReviewStatus(visitId: String): ApiResult<VisitReviewStatusDto> =
        safeCall(requiresAuth = true) { it.reviewApi.getVisitReviewStatus(visitId) }

    suspend fun confirmVisit(visitId: String, kind: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.reviewApi.confirmVisit(visitId, kind)
    }

    suspend fun createReview(visitId: String, subject: String, rating: Int, text: String) =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.reviewApi.createReview(visitId, subject, ReviewCreateRequestDto(rating, text.trim()))
        }

    suspend fun replyToReview(reviewId: String, text: String, revision: Long) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.reviewApi.replyToReview(reviewId, ReviewReplyRequestDto(text.trim(), revision))
    }

    suspend fun getReputation(shopId: Long? = null, days: Int = 30) =
        safeCall(requiresAuth = true) { it.reviewApi.getReputation(shopId = shopId, days = days) }

    // --- Owner Operations ---

    suspend fun listOwnerShops(): ApiResult<List<OwnerShopResponseDto>> =
        safeCall(requiresAuth = true) { it.ownerApi.listMyShops() }

    suspend fun createOwnerShop(request: CreateShopRequestDto): ApiResult<OwnerShopResponseDto> =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.ownerApi.createShop(request)
        }

    suspend fun updateOwnerShop(shopId: Long, request: UpdateShopRequestDto): ApiResult<OwnerShopResponseDto> =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.ownerApi.updateShop(shopId, request)
        }

    suspend fun submitOwnerShop(shopId: Long): ApiResult<OwnerShopResponseDto> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.ownerApi.submitShop(shopId)
    }

    suspend fun pauseOwnerShop(shopId: Long): ApiResult<OwnerShopResponseDto> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.ownerApi.pauseShop(shopId)
    }

    suspend fun resumeOwnerShop(shopId: Long): ApiResult<OwnerShopResponseDto> = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.ownerApi.resumeShop(shopId)
    }

    suspend fun putOwnerPolicy(shopId: Long, request: PolicyRequestDto): ApiResult<PolicyResponseDto> =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.ownerApi.putPolicies(shopId, request)
        }

    suspend fun getReadinessDetails(shopId: Long) = safeCall(requiresAuth = true) {
        it.visitsApi.getReadinessDetails(shopId)
    }

    suspend fun listOwnerServices(shopId: Long) = safeCall(requiresAuth = true) {
        it.catalogApi.listServices(shopId)
    }

    suspend fun addOwnerService(shopId: Long, request: ServiceItemRequestDto) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.catalogApi.addService(shopId, request)
    }

    suspend fun updateOwnerService(shopId: Long, serviceId: Long, request: ServiceItemRequestDto) =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.catalogApi.updateService(shopId, serviceId, request)
        }

    suspend fun archiveOwnerService(shopId: Long, serviceId: Long, version: Long) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.catalogApi.archiveService(shopId, serviceId, version)
    }

    suspend fun listOwnerStaff(shopId: Long) = safeCall(requiresAuth = true) {
        it.teamApi.listStaff(shopId)
    }

    suspend fun addOwnerStaff(shopId: Long, request: StaffProfileRequestDto) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.teamApi.addStaff(shopId, request)
    }

    suspend fun updateOwnerStaffStatus(shopId: Long, staffId: Long, status: String, version: Long) =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.teamApi.updateStaffStatus(shopId, staffId, StaffStatusRequestDto(status, version))
        }

    suspend fun listOwnerChairs(shopId: Long) = safeCall(requiresAuth = true) {
        it.chairApi.listChairs(shopId)
    }

    suspend fun addOwnerChair(shopId: Long, request: ChairRequestDto) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.chairApi.addChair(shopId, request)
    }

    // --- Admin Console ---

    suspend fun listAdminShops(status: String? = null): ApiResult<List<OwnerShopResponseDto>> =
        safeCall(requiresAuth = true) { it.adminApi.listShops(status = status).items.orEmpty() }

    suspend fun approveAdminShop(shopId: Long, reason: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.adminApi.approveShop(shopId, AdminDecisionRequestDto(reason = reason))
    }

    suspend fun rejectAdminShop(shopId: Long, reason: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.adminApi.rejectShop(shopId, AdminDecisionRequestDto(reason = reason))
    }

    suspend fun suspendAdminShop(shopId: Long, reason: String) = safeCall(requiresAuth = true) {
        it.ensureCsrf()
        it.adminApi.suspendShop(shopId, AdminDecisionRequestDto(reason = reason))
    }

    suspend fun restoreAdminShop(shopId: Long, reason: String, restoreToStatus: String = "ACTIVE") =
        safeCall(requiresAuth = true) {
            it.ensureCsrf()
            it.adminApi.restoreShop(shopId, AdminDecisionRequestDto(reason = reason, restoreToStatus = restoreToStatus))
        }
}
