package com.example.data.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API contracts matching every controller in https://github.com/Priyanshu9798/gullygroom
 * Base URL MUST end with `/api/v1/` (e.g., `http://10.0.2.2:8080/api/v1/` or `https://api.gullygroom.in/api/v1/`).
 */
interface GullyGroomPublicApi {
    @GET("status")
    suspend fun getStatus(): ApiStatusResponseDto

    @GET("shops")
    suspend fun listShops(
        @Query("city") city: String? = null,
        @Query("locality") locality: String? = null,
        @Query("shopType") shopType: String? = null,
        @Query("q") query: String? = null,
        @Query("amenity") amenity: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<PublicShopSummaryResponseDto>

    @GET("shops/{slug}")
    suspend fun getShopDetail(@Path("slug") slug: String): PublicShopDetailResponseDto

    @GET("amenities")
    suspend fun listAmenities(): List<AmenityResponseDto>
}

interface GullyGroomAuthApi {
    @GET("auth/csrf")
    suspend fun getCsrf(): CsrfTokenResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): RegisterResponseDto

    @POST("auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequestDto): MessageResponseDto

    @POST("auth/resend-email-otp")
    suspend fun resendEmailOtp(@Body request: ResendEmailOtpRequestDto): MessageResponseDto

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): TokenResponseDto

    @POST("auth/refresh")
    suspend fun refresh(): TokenResponseDto

    @POST("auth/logout")
    suspend fun logout(): MessageResponseDto

    @POST("auth/logout-all")
    suspend fun logoutAll(): MessageResponseDto

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): MessageResponseDto

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto): MessageResponseDto

    @POST("auth/mobile/send-otp")
    suspend fun sendMobileOtp(@Body request: SendMobileOtpRequestDto): MessageResponseDto

    @POST("auth/mobile/verify-otp")
    suspend fun verifyMobileOtp(@Body request: VerifyMobileOtpRequestDto): MessageResponseDto

    @POST("auth/staff-invitations/accept")
    suspend fun acceptStaffInvitation(@Body request: AcceptStaffInvitationRequestDto): MessageResponseDto
}

interface GullyGroomUserApi {
    @GET("users/me")
    suspend fun getMe(): UserMeResponseDto

    @PATCH("users/me")
    suspend fun updateMe(@Body request: UpdateProfileRequestDto): UserMeResponseDto

    @POST("users/me/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequestDto): MessageResponseDto

    @GET("users/me/sessions")
    suspend fun getSessions(): List<SessionResponseDto>

    @DELETE("users/me/sessions/{sessionId}")
    suspend fun revokeSession(@Path("sessionId") sessionId: String): MessageResponseDto

    @PATCH("users/{userId}/status")
    suspend fun adminUpdateUserStatus(
        @Path("userId") userId: Long,
        @Body request: AdminUpdateUserStatusRequestDto,
    ): UserMeResponseDto
}

interface GullyGroomOwnerApi {
    @POST("owner/shops")
    suspend fun createShop(@Body request: CreateShopRequestDto): OwnerShopResponseDto

    @GET("owner/shops")
    suspend fun listMyShops(): List<OwnerShopResponseDto>

    @GET("owner/shops/{shopId}")
    suspend fun getMyShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @PATCH("owner/shops/{shopId}")
    suspend fun updateShop(
        @Path("shopId") shopId: Long,
        @Body request: UpdateShopRequestDto,
    ): OwnerShopResponseDto

    @PUT("owner/shops/{shopId}/address")
    suspend fun putAddress(
        @Path("shopId") shopId: Long,
        @Body request: AddressRequestDto,
    ): AddressResponseDto

    @GET("owner/shops/{shopId}/business-hours")
    suspend fun getBusinessHours(@Path("shopId") shopId: Long): List<DayBusinessHoursDto>

    @PUT("owner/shops/{shopId}/business-hours")
    suspend fun putBusinessHours(
        @Path("shopId") shopId: Long,
        @Body request: PutBusinessHoursRequestDto,
    ): List<DayBusinessHoursDto>

    @POST("owner/shops/{shopId}/holidays")
    suspend fun addHoliday(
        @Path("shopId") shopId: Long,
        @Body request: HolidayRequestDto,
    ): HolidayResponseDto

    @GET("owner/shops/{shopId}/holidays")
    suspend fun listHolidays(@Path("shopId") shopId: Long): List<HolidayResponseDto>

    @PATCH("owner/shops/{shopId}/holidays/{holidayId}")
    suspend fun updateHoliday(
        @Path("shopId") shopId: Long,
        @Path("holidayId") holidayId: String,
        @Body request: HolidayRequestDto,
    ): HolidayResponseDto

    @DELETE("owner/shops/{shopId}/holidays/{holidayId}")
    suspend fun deleteHoliday(
        @Path("shopId") shopId: Long,
        @Path("holidayId") holidayId: String,
    )

    @PUT("owner/shops/{shopId}/amenities")
    suspend fun putAmenities(
        @Path("shopId") shopId: Long,
        @Body request: PutAmenitiesRequestDto,
    ): List<AmenityResponseDto>

    @GET("owner/shops/{shopId}/policies")
    suspend fun getPolicies(@Path("shopId") shopId: Long): PolicyResponseDto

    @PUT("owner/shops/{shopId}/policies")
    suspend fun putPolicies(
        @Path("shopId") shopId: Long,
        @Body request: PolicyRequestDto,
    ): PolicyResponseDto

    @POST("owner/shops/{shopId}/submit")
    suspend fun submitShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/pause")
    suspend fun pauseShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/resume")
    suspend fun resumeShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/archive")
    suspend fun archiveShop(@Path("shopId") shopId: Long): OwnerShopResponseDto
}

interface GullyGroomAdminApi {
    @GET("admin/shops")
    suspend fun listShops(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<OwnerShopResponseDto>

    @GET("admin/shops/{shopId}")
    suspend fun getShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/approve")
    suspend fun approveShop(
        @Path("shopId") shopId: Long,
        @Body request: AdminDecisionRequestDto,
    ): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/reject")
    suspend fun rejectShop(
        @Path("shopId") shopId: Long,
        @Body request: AdminDecisionRequestDto,
    ): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/suspend")
    suspend fun suspendShop(
        @Path("shopId") shopId: Long,
        @Body request: AdminDecisionRequestDto,
    ): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/restore")
    suspend fun restoreShop(
        @Path("shopId") shopId: Long,
        @Body request: AdminDecisionRequestDto,
    ): OwnerShopResponseDto

    @GET("admin/shops/{shopId}/status-history")
    suspend fun getStatusHistory(@Path("shopId") shopId: Long): List<StatusHistoryResponseDto>

    @POST("admin/amenities")
    suspend fun createAmenity(@Body request: CreateAmenityRequestDto): AmenityResponseDto

    @PATCH("admin/amenities/{amenityId}")
    suspend fun updateAmenity(
        @Path("amenityId") amenityId: Long,
        @Body request: UpdateAmenityRequestDto,
    ): AmenityResponseDto
}

/**
 * Planned backend Module 04 endpoints (not yet implemented in gullygroom_backend).
 * Bookings are currently persisted locally in DataStore until this controller ships.
 */
interface GullyGroomBookingApi {
    @GET("shops/{slug}/slots")
    suspend fun getAvailableSlots(
        @Path("slug") slug: String,
        @Query("date") dateIso: String,
    ): List<String>

    @POST("bookings")
    suspend fun createBooking(@Body request: CreateBookingRequestDto): BookingResponseDto

    @GET("bookings/me")
    suspend fun getMyBookings(): List<BookingResponseDto>

    @POST("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") bookingId: String): BookingResponseDto
}
