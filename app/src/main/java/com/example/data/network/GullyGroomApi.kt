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
 * Complete Retrofit API contracts synced 1:1 with https://github.com/Priyanshu9798/gullygroom
 * (branch `feature/phase-06-reviews-retention` commit `7337368`).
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
        @Query("minimumRating") minimumRating: Int = 0,
        @Query("topRated") topRated: Boolean = false,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<PublicShopSummaryResponseDto>

    @GET("shops/{slug}")
    suspend fun getShopDetail(@Path("slug") slug: String): PublicShopDetailResponseDto

    @GET("amenities")
    suspend fun listAmenities(): List<AmenityResponseDto>

    @GET("shops/{slug}/services")
    suspend fun listShopServices(@Path("slug") slug: String): List<PublicServiceDto>

    @GET("shops/{slug}/staff")
    suspend fun listShopStaff(@Path("slug") slug: String): List<PublicStaffDto>

    @GET("shops/{slug}/staff/{id}/services")
    suspend fun listStaffServices(
        @Path("slug") slug: String,
        @Path("id") staffId: Long,
    ): List<StaffOfferDto>

    @GET("shops/{slug}/chairs")
    suspend fun listShopChairs(@Path("slug") slug: String): List<PublicChairDto>

    @GET("shops/{slug}/media")
    suspend fun listShopMedia(@Path("slug") slug: String): List<MediaItemDto>

    @GET("shops/{slug}/reviews")
    suspend fun listShopReviews(
        @Path("slug") slug: String,
        @Query("page") page: Int = 0,
        @Query("order") order: String = "NEWEST",
        @Query("staff") staffId: Long? = null,
    ): PublicReviewsResponseDto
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
    suspend fun updateShop(@Path("shopId") shopId: Long, @Body request: UpdateShopRequestDto): OwnerShopResponseDto

    @PUT("owner/shops/{shopId}/address")
    suspend fun putAddress(@Path("shopId") shopId: Long, @Body request: AddressRequestDto): AddressResponseDto

    @GET("owner/shops/{shopId}/business-hours")
    suspend fun getBusinessHours(@Path("shopId") shopId: Long): List<DayBusinessHoursDto>

    @PUT("owner/shops/{shopId}/business-hours")
    suspend fun putBusinessHours(
        @Path("shopId") shopId: Long,
        @Body request: PutBusinessHoursRequestDto,
    ): List<DayBusinessHoursDto>

    @POST("owner/shops/{shopId}/holidays")
    suspend fun addHoliday(@Path("shopId") shopId: Long, @Body request: HolidayRequestDto): HolidayResponseDto

    @GET("owner/shops/{shopId}/holidays")
    suspend fun listHolidays(@Path("shopId") shopId: Long): List<HolidayResponseDto>

    @PATCH("owner/shops/{shopId}/holidays/{holidayId}")
    suspend fun updateHoliday(
        @Path("shopId") shopId: Long,
        @Path("holidayId") holidayId: String,
        @Body request: HolidayRequestDto,
    ): HolidayResponseDto

    @DELETE("owner/shops/{shopId}/holidays/{holidayId}")
    suspend fun deleteHoliday(@Path("shopId") shopId: Long, @Path("holidayId") holidayId: String)

    @PUT("owner/shops/{shopId}/amenities")
    suspend fun putAmenities(
        @Path("shopId") shopId: Long,
        @Body request: PutAmenitiesRequestDto,
    ): List<AmenityResponseDto>

    @GET("owner/shops/{shopId}/policies")
    suspend fun getPolicies(@Path("shopId") shopId: Long): PolicyResponseDto

    @PUT("owner/shops/{shopId}/policies")
    suspend fun putPolicies(@Path("shopId") shopId: Long, @Body request: PolicyRequestDto): PolicyResponseDto

    @POST("owner/shops/{shopId}/submit")
    suspend fun submitShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/pause")
    suspend fun pauseShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/resume")
    suspend fun resumeShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("owner/shops/{shopId}/archive")
    suspend fun archiveShop(@Path("shopId") shopId: Long): OwnerShopResponseDto
}

interface GullyGroomCatalogApi {
    @GET("owner/shops/{shop}/services")
    suspend fun listServices(@Path("shop") shopId: Long): List<ServiceItemResponseDto>

    @GET("owner/shops/{shop}/services/{id}")
    suspend fun getService(@Path("shop") shopId: Long, @Path("id") serviceId: Long): ServiceItemResponseDto

    @POST("owner/shops/{shop}/services")
    suspend fun addService(@Path("shop") shopId: Long, @Body request: ServiceItemRequestDto): ServiceItemResponseDto

    @PATCH("owner/shops/{shop}/services/{id}")
    suspend fun updateService(
        @Path("shop") shopId: Long,
        @Path("id") serviceId: Long,
        @Body request: ServiceItemRequestDto,
    ): ServiceItemResponseDto

    @DELETE("owner/shops/{shop}/services/{id}")
    suspend fun archiveService(
        @Path("shop") shopId: Long,
        @Path("id") serviceId: Long,
        @Query("version") version: Long,
    )
}

interface GullyGroomTeamApi {
    @GET("owner/shops/{shop}/staff")
    suspend fun listStaff(@Path("shop") shopId: Long): List<StaffMemberResponseDto>

    @POST("owner/shops/{shop}/staff")
    suspend fun addStaff(@Path("shop") shopId: Long, @Body request: StaffProfileRequestDto): StaffMemberResponseDto

    @PATCH("owner/shops/{shop}/staff/{id}")
    suspend fun updateStaff(
        @Path("shop") shopId: Long,
        @Path("id") staffId: Long,
        @Body request: StaffProfileRequestDto,
    ): StaffMemberResponseDto

    @PATCH("owner/shops/{shop}/staff/{id}/status")
    suspend fun updateStaffStatus(
        @Path("shop") shopId: Long,
        @Path("id") staffId: Long,
        @Body request: StaffStatusRequestDto,
    )

    @DELETE("owner/shops/{shop}/staff/{id}")
    suspend fun archiveStaff(
        @Path("shop") shopId: Long,
        @Path("id") staffId: Long,
        @Query("version") version: Long,
    )

    @GET("staff/memberships")
    suspend fun listMyMemberships(): List<StaffMemberResponseDto>
}

interface GullyGroomChairApi {
    @GET("owner/shops/{shop}/chairs")
    suspend fun listChairs(@Path("shop") shopId: Long): List<ChairResponseDto>

    @POST("owner/shops/{shop}/chairs")
    suspend fun addChair(@Path("shop") shopId: Long, @Body request: ChairRequestDto): ChairResponseDto

    @PATCH("owner/shops/{shop}/chairs/{id}")
    suspend fun updateChair(
        @Path("shop") shopId: Long,
        @Path("id") chairId: Long,
        @Body request: ChairRequestDto,
    ): ChairResponseDto

    @DELETE("owner/shops/{shop}/chairs/{id}")
    suspend fun archiveChair(
        @Path("shop") shopId: Long,
        @Path("id") chairId: Long,
        @Query("version") version: Long,
    )

    @GET("owner/shops/{shop}/chairs/{id}/unavailability")
    suspend fun listBlocks(@Path("shop") shopId: Long, @Path("id") chairId: Long): List<ChairBlockResponseDto>

    @POST("owner/shops/{shop}/chairs/{id}/unavailability")
    suspend fun addBlock(
        @Path("shop") shopId: Long,
        @Path("id") chairId: Long,
        @Body request: ChairBlockRequestDto,
    )

    @DELETE("owner/shops/{shop}/chairs/{id}/unavailability/{block}")
    suspend fun cancelBlock(
        @Path("shop") shopId: Long,
        @Path("id") chairId: Long,
        @Path("block") blockId: Long,
        @Query("version") version: Long,
    )
}

interface GullyGroomAssignmentApi {
    @GET("owner/shops/{shop}/assignments")
    suspend fun listAssignments(@Path("shop") shopId: Long): List<AssignmentLinkResponseDto>

    @PUT("owner/shops/{shop}/staff/{staff}/services/{service}")
    suspend fun upsertAssignment(
        @Path("shop") shopId: Long,
        @Path("staff") staffId: Long,
        @Path("service") serviceId: Long,
        @Body request: AssignmentLinkRequestDto,
    )

    @GET("staff/shops/{shop}/{staff}/services")
    suspend fun listMyAssignedServices(
        @Path("shop") shopId: Long,
        @Path("staff") staffId: Long,
    ): List<StaffOfferDto>
}

interface GullyGroomCalendarApi {
    @GET("owner/shops/{shop}/staff/{staff}/schedule")
    suspend fun getSchedule(@Path("shop") shopId: Long, @Path("staff") staffId: Long): ScheduleWeekDto

    @PUT("owner/shops/{shop}/staff/{staff}/schedule")
    suspend fun replaceSchedule(
        @Path("shop") shopId: Long,
        @Path("staff") staffId: Long,
        @Body week: ScheduleWeekDto,
    )

    @GET("owner/shops/{shop}/leaves")
    suspend fun listLeaves(@Path("shop") shopId: Long): List<LeaveResponseDto>

    @PATCH("owner/shops/{shop}/leaves/{id}")
    suspend fun reviewLeave(
        @Path("shop") shopId: Long,
        @Path("id") leaveId: Long,
        @Body request: LeaveReviewRequestDto,
    )

    @GET("staff/shops/{shop}/{staff}/schedule")
    suspend fun getMySchedule(@Path("shop") shopId: Long, @Path("staff") staffId: Long): ScheduleWeekDto

    @GET("staff/shops/{shop}/{staff}/leaves")
    suspend fun listMyLeaves(@Path("shop") shopId: Long, @Path("staff") staffId: Long): List<LeaveResponseDto>

    @POST("staff/shops/{shop}/{staff}/leaves")
    suspend fun requestLeave(
        @Path("shop") shopId: Long,
        @Path("staff") staffId: Long,
        @Body request: LeaveRequestDto,
    )
}

interface GullyGroomInvitationApi {
    @GET("owner/shops/{shop}/invitations")
    suspend fun listInvitations(@Path("shop") shopId: Long): List<InvitationResponseDto>

    @POST("owner/shops/{shop}/invitations")
    suspend fun sendInvitation(@Path("shop") shopId: Long, @Body request: InvitationCreateDto)

    @POST("owner/shops/{shop}/invitations/{id}/resend")
    suspend fun resendInvitation(
        @Path("shop") shopId: Long,
        @Path("id") invitationId: String,
        @Query("version") version: Long,
    )

    @POST("owner/shops/{shop}/invitations/{id}/revoke")
    suspend fun revokeInvitation(
        @Path("shop") shopId: Long,
        @Path("id") invitationId: String,
        @Query("version") version: Long,
    )

    @GET("staff/invitations")
    suspend fun listInbox(): List<StaffInboxInvitationDto>

    @POST("staff/invitations/accept")
    suspend fun accept(@Body request: InvitationAnswerDto)

    @POST("staff/invitations/decline")
    suspend fun decline(@Body request: InvitationAnswerDto)
}

interface GullyGroomAdminApi {
    @GET("admin/shops")
    suspend fun listShops(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageResponseDto<OwnerShopResponseDto>

    @GET("admin/shops/{shopId}")
    suspend fun getShop(@Path("shopId") shopId: Long): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/approve")
    suspend fun approveShop(@Path("shopId") shopId: Long, @Body request: AdminDecisionRequestDto): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/reject")
    suspend fun rejectShop(@Path("shopId") shopId: Long, @Body request: AdminDecisionRequestDto): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/suspend")
    suspend fun suspendShop(@Path("shopId") shopId: Long, @Body request: AdminDecisionRequestDto): OwnerShopResponseDto

    @POST("admin/shops/{shopId}/restore")
    suspend fun restoreShop(@Path("shopId") shopId: Long, @Body request: AdminDecisionRequestDto): OwnerShopResponseDto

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

interface GullyGroomVisitsApi {
    @GET("visits/options")
    suspend fun getOptions(@Query("slug") slug: String): BookingOptionsDto

    @GET("visits/readiness/{shop}")
    suspend fun getReadiness(@Path("shop") shopId: Long): List<String>

    @GET("visits/readiness/{shop}/details")
    suspend fun getReadinessDetails(@Path("shop") shopId: Long): BookingReadinessReportDto

    @POST("visits/slots")
    suspend fun searchSlots(@Body search: VisitSlotSearchDto): List<VisitQuoteDto>

    @POST("visits/quote")
    suspend fun quote(@Body pick: VisitPickDto): VisitQuoteDto

    @POST("visits")
    suspend fun holdVisit(@Body request: HoldVisitRequestDto): VisitIdResponseDto

    @POST("visits/walk")
    suspend fun createWalkIn(@Body request: WalkVisitRequestDto): VisitIdResponseDto

    @GET("visits")
    suspend fun listVisits(
        @Query("owner") owner: Boolean = false,
        @Query("staff") staff: Boolean = false,
        @Query("visit") visitId: String? = null,
        @Query("page") page: Int = 0,
        @Query("search") search: String = "",
        @Query("status") status: String = "",
        @Query("day") dayIso: String? = null,
    ): VisitListResponseDto

    @POST("visits/{id}/{action}")
    suspend fun performAction(
        @Path("id") visitId: String,
        @Path("action") action: String,
        @Body body: VisitDecisionDto? = null,
    ): Map<String, String>

    @POST("visits/{id}/verify")
    suspend fun verifyPayment(
        @Path("id") visitId: String,
        @Body callback: RazorpayVerifyRequestDto,
    ): RazorpayVerifyResponseDto

    @POST("visits/policy/{shop}/{instant}")
    suspend fun setInstantBooking(@Path("shop") shopId: Long, @Path("instant") instant: Boolean)

    @POST("visits/reception/{shop}/{staff}/{allowed}")
    suspend fun setReceptionAccess(
        @Path("shop") shopId: Long,
        @Path("staff") staffId: Long,
        @Path("allowed") allowed: Boolean,
    )
}

interface GullyGroomNotificationApi {
    @GET("notifications/count")
    suspend fun getCount(): NotificationCountDto

    @GET("notifications")
    suspend fun listNotifications(@Query("before") before: Long = 0): NotificationPageDto

    @POST("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: Long): NotificationCountDto

    @POST("notifications/read-all")
    suspend fun markAllRead(): NotificationCountDto

    @POST("notifications/optional/{kind}/{enabled}")
    suspend fun setOptionalConsent(@Path("kind") kind: String, @Path("enabled") enabled: Boolean)

    @POST("notifications/reminders/{enabled}")
    suspend fun setRemindersEnabled(@Path("enabled") enabled: Boolean)
}

interface GullyGroomFavouriteApi {
    @GET("favourites")
    suspend fun listFavourites(@Query("before") before: Long = 0): FavouritesPageDto

    @GET("favourites/membership")
    suspend fun isFavourite(@Query("slug") slug: String, @Query("staff") staffId: Long? = null): FavouriteSavedDto

    @PUT("favourites/{slug}")
    suspend fun saveFavourite(@Path("slug") slug: String, @Query("staff") staffId: Long? = null): FavouriteSavedDto

    @DELETE("favourites/{slug}")
    suspend fun removeFavourite(@Path("slug") slug: String, @Query("staff") staffId: Long? = null): FavouriteSavedDto
}

interface GullyGroomReviewApi {
    @GET("reviews/visits/{visit}")
    suspend fun getVisitReviewStatus(@Path("visit") visitId: String): VisitReviewStatusDto

    @PUT("reviews/visits/{visit}/confirm/{kind}")
    suspend fun confirmVisit(@Path("visit") visitId: String, @Path("kind") kind: String)

    @POST("reviews/visits/{visit}/{subject}")
    suspend fun createReview(
        @Path("visit") visitId: String,
        @Path("subject") subject: String,
        @Body body: ReviewCreateRequestDto,
    ): String

    @PUT("reviews/{id}")
    suspend fun editReview(
        @Path("id") reviewId: String,
        @Query("revision") revision: Long,
        @Body body: ReviewCreateRequestDto,
    )

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") reviewId: String, @Query("revision") revision: Long)

    @PUT("reviews/{id}/reply")
    suspend fun replyToReview(@Path("id") reviewId: String, @Body body: ReviewReplyRequestDto)

    @DELETE("reviews/{id}/reply")
    suspend fun removeReply(@Path("id") reviewId: String, @Query("revision") revision: Long)

    @POST("reviews/{id}/reports/{category}")
    suspend fun reportReview(@Path("id") reviewId: String, @Path("category") category: String)

    @GET("reputation")
    suspend fun getReputation(
        @Query("shop") shopId: Long? = null,
        @Query("days") days: Int = 30,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
    ): ReputationReportDto
}
