package com.example.data.network

import com.squareup.moshi.JsonClass

/**
 * Moshi DTO mirrors synced 1:1 with https://github.com/Priyanshu9798/gullygroom
 * (branch `feature/phase-06-reviews-retention` commit `7337368`).
 */

// --- Common Envelopes ---

@JsonClass(generateAdapter = true)
data class PageResponseDto<T>(
    val items: List<T>? = emptyList(),
    val page: Int = 0,
    val size: Int = 20,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class ApiStatusResponseDto(
    val service: String? = null,
    val apiVersion: String? = null,
    val status: String? = null,
    val schemaVersion: String? = null,
    val timestamp: String? = null,
    val correlationId: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProblemDetailDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null,
    val code: String? = null,
    val fieldErrors: Map<String, String>? = null,
    val correlationId: String? = null,
    val timestamp: String? = null,
)

// --- Auth DTOs (/api/v1/auth) ---

@JsonClass(generateAdapter = true)
data class CsrfTokenResponseDto(
    val token: String,
    val headerName: String,
    val parameterName: String? = null,
)

@JsonClass(generateAdapter = true)
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val mobile: String? = null,
    val role: String, // CUSTOMER or OWNER
    val termsAccepted: Boolean,
)

@JsonClass(generateAdapter = true)
data class RegisterResponseDto(
    val userId: Long,
    val email: String,
    val role: String,
    val accountStatus: String,
    val emailVerified: Boolean,
    val message: String,
)

@JsonClass(generateAdapter = true)
data class VerifyEmailRequestDto(val email: String, val otp: String)

@JsonClass(generateAdapter = true)
data class ResendEmailOtpRequestDto(val email: String)

@JsonClass(generateAdapter = true)
data class LoginRequestDto(val identifier: String, val password: String)

@JsonClass(generateAdapter = true)
data class TokenResponseDto(
    val accessToken: String,
    val tokenType: String? = "Bearer",
    val expiresInSeconds: Long = 900,
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequestDto(val email: String)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequestDto(val token: String, val newPassword: String)

@JsonClass(generateAdapter = true)
data class SendMobileOtpRequestDto(val mobile: String, val currentPassword: String? = null)

@JsonClass(generateAdapter = true)
data class VerifyMobileOtpRequestDto(val mobile: String, val otp: String)

@JsonClass(generateAdapter = true)
data class AcceptStaffInvitationRequestDto(val token: String, val fullName: String, val password: String)

@JsonClass(generateAdapter = true)
data class MessageResponseDto(val message: String)

// --- User DTOs (/api/v1/users) ---

@JsonClass(generateAdapter = true)
data class UserMeResponseDto(
    val id: Long,
    val email: String,
    val mobileE164: String? = null,
    val role: String,
    val accountStatus: String,
    val emailVerified: Boolean = false,
    val mobileVerified: Boolean = false,
    val fullName: String? = null,
    val reminderChannel: String? = null,
    val reminderLeadMinutes: Int? = null,
    val lastLoginAt: String? = null,
    val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class UpdateProfileRequestDto(
    val fullName: String? = null,
    val reminderChannel: String? = null,
    val reminderLeadMinutes: Int? = null,
)

@JsonClass(generateAdapter = true)
data class ChangePasswordRequestDto(val currentPassword: String, val newPassword: String)

@JsonClass(generateAdapter = true)
data class SessionResponseDto(
    val id: String,
    val current: Boolean = false,
    val deviceLabel: String? = null,
    val ipAddress: String? = null,
    val createdAt: String? = null,
    val lastUsedAt: String? = null,
    val expiresAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class AdminUpdateUserStatusRequestDto(val status: String, val reason: String)

// --- Shop DTOs (/api/v1/shops, /api/v1/owner/shops, /api/v1/admin/shops) ---

@JsonClass(generateAdapter = true)
data class CreateShopRequestDto(
    val name: String,
    val description: String? = null,
    val shopType: String,
    val contactEmail: String? = null,
    val contactMobile: String? = null,
    val websiteUrl: String? = null,
    val businessRegNumber: String? = null,
)

@JsonClass(generateAdapter = true)
data class UpdateShopRequestDto(
    val name: String? = null,
    val description: String? = null,
    val shopType: String? = null,
    val contactEmail: String? = null,
    val contactMobile: String? = null,
    val websiteUrl: String? = null,
    val businessRegNumber: String? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class AddressRequestDto(
    val addressLine1: String,
    val addressLine2: String? = null,
    val landmark: String? = null,
    val locality: String,
    val city: String,
    val district: String? = null,
    val state: String,
    val postalCode: String,
    val countryCode: String? = "IN",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = "Asia/Kolkata",
)

@JsonClass(generateAdapter = true)
data class AddressResponseDto(
    val addressLine1: String? = null,
    val addressLine2: String? = null,
    val landmark: String? = null,
    val locality: String? = null,
    val city: String? = null,
    val district: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val countryCode: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
)

@JsonClass(generateAdapter = true)
data class BusinessIntervalDto(val startTime: String, val endTime: String)

@JsonClass(generateAdapter = true)
data class DayBusinessHoursDto(
    val dayOfWeek: Int,
    val closed: Boolean,
    val intervals: List<BusinessIntervalDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PutBusinessHoursRequestDto(val days: List<DayBusinessHoursDto>)

@JsonClass(generateAdapter = true)
data class HolidayRequestDto(
    val startDate: String,
    val endDate: String,
    val closed: Boolean,
    val specialOpenTime: String? = null,
    val specialCloseTime: String? = null,
    val reason: String,
    val revision: String? = null,
)

@JsonClass(generateAdapter = true)
data class HolidayResponseDto(
    val id: String,
    val startDate: String,
    val endDate: String,
    val closed: Boolean,
    val specialOpenTime: String? = null,
    val specialCloseTime: String? = null,
    val reason: String,
    val revision: String? = null,
)

@JsonClass(generateAdapter = true)
data class AmenityResponseDto(
    val id: Long,
    val code: String,
    val name: String,
    val active: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class PutAmenitiesRequestDto(val amenityIds: List<Long>)

@JsonClass(generateAdapter = true)
data class CreateAmenityRequestDto(val code: String, val name: String)

@JsonClass(generateAdapter = true)
data class UpdateAmenityRequestDto(val name: String? = null, val active: Boolean? = null)

@JsonClass(generateAdapter = true)
data class PolicyRequestDto(
    val minAdvanceMinutes: Int,
    val maxAdvanceDays: Int,
    val freeCancellationHours: Int,
    val cleanupBufferMinutes: Int,
    val lateGraceMinutes: Int,
    val walkInsAccepted: Boolean,
    val onlinePaymentAccepted: Boolean,
    val payAtSalonAccepted: Boolean,
    val groupBookingAccepted: Boolean,
    val revision: Long = 0,
    val slotMinutes: Int = 15,
    val reconcile: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class PolicyResponseDto(
    val minAdvanceMinutes: Int = 60,
    val maxAdvanceDays: Int = 14,
    val freeCancellationHours: Int = 0,
    val cleanupBufferMinutes: Int = 10,
    val lateGraceMinutes: Int = 15,
    val walkInsAccepted: Boolean = true,
    val onlinePaymentAccepted: Boolean = true,
    val payAtSalonAccepted: Boolean = true,
    val groupBookingAccepted: Boolean = false,
    val revision: Long = 0,
    val slotMinutes: Int = 15,
    val legacy: String? = null,
)

@JsonClass(generateAdapter = true)
data class AdminDecisionRequestDto(val reason: String, val restoreToStatus: String? = null)

@JsonClass(generateAdapter = true)
data class StatusHistoryResponseDto(
    val id: Long,
    val actorUserId: Long? = null,
    val previousStatus: String? = null,
    val newStatus: String? = null,
    val reason: String? = null,
    val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class OwnerShopResponseDto(
    val id: Long,
    val publicId: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val shopType: String,
    val contactEmail: String? = null,
    val contactMobile: String? = null,
    val websiteUrl: String? = null,
    val businessRegNumber: String? = null,
    val status: String,
    val latestRejectionReason: String? = null,
    val verifiedAt: String? = null,
    val version: Long? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val address: AddressResponseDto? = null,
    val policy: PolicyResponseDto? = null,
    val amenities: List<AmenityResponseDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ShopReputationSummaryDto(
    val votes: Long = 0,
    val mean: Double? = null,
    val average: Double? = null,
)

@JsonClass(generateAdapter = true)
data class PublicShopSummaryResponseDto(
    val publicId: String,
    val slug: String,
    val name: String,
    val description: String? = null,
    val shopType: String,
    val locality: String? = null,
    val city: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val amenities: List<AmenityResponseDto> = emptyList(),
    val cover: Map<String, String>? = null,
    val reputation: ShopReputationSummaryDto? = null,
)

@JsonClass(generateAdapter = true)
data class PublicShopDetailResponseDto(
    val publicId: String,
    val slug: String,
    val name: String,
    val description: String? = null,
    val shopType: String,
    val contactEmail: String? = null,
    val contactMobile: String? = null,
    val websiteUrl: String? = null,
    val address: AddressResponseDto? = null,
    val amenities: List<AmenityResponseDto> = emptyList(),
    val businessHours: List<DayBusinessHoursDto> = emptyList(),
    val policy: PolicyResponseDto? = null,
    val cover: Map<String, String>? = null,
)

// --- Phase 04: Public Directory (matches Responses.java EXACTLY) ---

@JsonClass(generateAdapter = true)
data class ServiceTermsDto(
    val price: Double? = null,
    val duration: Int? = null,
    val buffer: Int? = null,
)

@JsonClass(generateAdapter = true)
data class StaffOfferDto(
    val staffId: Long,
    val serviceId: Long,
    val name: String,
    val terms: ServiceTermsDto? = null,
)

@JsonClass(generateAdapter = true)
data class PublicServiceDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val category: String? = null,
    val price: Double? = null,
    val duration: Int? = null,
    val buffer: Int? = null,
    val featured: Boolean? = null,
    val has_image: Boolean? = null,
    val unavailableReason: String? = null,
)

@JsonClass(generateAdapter = true)
data class PublicStaffDto(
    val id: Long,
    val display_name: String,
    val title: String? = null,
    val experience: Int? = null,
    val level: String? = null,
    val specialization: String? = null,
    val average: Double? = null,
    val votes: Long = 0,
    val services: List<StaffOfferDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PublicChairDto(
    val number: Int,
    val name: String,
)

// --- Phase 04: Owner Operations (Catalog, Team, Chairs, Assignments, Schedule, Leaves, Invitations, Media) ---

@JsonClass(generateAdapter = true)
data class ServiceItemRequestDto(
    val name: String,
    val description: String = "",
    val category: String, // HAIR | BEARD | FACE | KIDS | OTHER
    val price: Double,
    val duration: Int,
    val buffer: Int = 0,
    val featured: Boolean = false,
    val displayOrder: Int = 0,
    val status: String = "ACTIVE", // ACTIVE | INACTIVE
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class ServiceItemResponseDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val category: String? = null,
    val price: Double? = null,
    val duration: Int? = null,
    val buffer: Int? = null,
    val featured: Boolean? = null,
    val display_order: Int? = null,
    val has_image: Boolean? = null,
    val status: String? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class StaffProfileRequestDto(
    val displayName: String,
    val title: String = "",
    val bio: String = "",
    val experience: Int = 0,
    val level: String = "SENIOR", // TRAINEE | JUNIOR | SENIOR
    val specialization: String = "",
    val bookable: Boolean = true,
    val self: Boolean = false,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class StaffStatusRequestDto(
    val status: String, // ACTIVE | INACTIVE | SUSPENDED | ARCHIVED
    val version: Long,
)

@JsonClass(generateAdapter = true)
data class StaffMemberResponseDto(
    val id: Long,
    val shop_id: Long? = null,
    val shop_name: String? = null,
    val timezone: String? = null,
    val display_name: String,
    val title: String? = null,
    val bio: String? = null,
    val experience: Int? = null,
    val level: String? = null,
    val specialization: String? = null,
    val bookable: Boolean? = null,
    val status: String? = null,
    val version: Long? = null,
    val linked: Boolean = false,
    val self: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class ChairRequestDto(
    val number: Int,
    val name: String,
    val description: String = "",
    val preferredStaffId: Long? = null,
    val status: String = "ACTIVE", // ACTIVE | INACTIVE | MAINTENANCE
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class ChairResponseDto(
    val id: Long,
    val number: Int,
    val name: String,
    val description: String? = null,
    val preferred_staff_id: Long? = null,
    val status: String? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class ChairBlockRequestDto(
    val starts: String,
    val ends: String,
    val reason: String,
)

@JsonClass(generateAdapter = true)
data class ChairBlockResponseDto(
    val id: Long,
    val chair_id: Long,
    val starts: String,
    val ends: String,
    val reason: String,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class AssignmentLinkRequestDto(
    val customPrice: Double? = null,
    val customDuration: Int? = null,
    val active: Boolean = true,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class AssignmentLinkResponseDto(
    val staff_id: Long,
    val service_id: Long,
    val custom_price: Double? = null,
    val custom_duration: Int? = null,
    val active: Boolean? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class ScheduleWindowDto(
    val weekday: Int,
    val workDate: String? = null,
    val kind: String, // SHIFT | BREAK | OFF
    val label: String? = null,
    val starts: String, // HH:mm:ss
    val ends: String,
)

@JsonClass(generateAdapter = true)
data class ScheduleWeekDto(
    val version: Long,
    val windows: List<ScheduleWindowDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class LeaveRequestDto(
    val starts: String,
    val ends: String,
    val reason: String,
)

@JsonClass(generateAdapter = true)
data class LeaveReviewRequestDto(
    val version: Long,
    val status: String, // APPROVED | REJECTED
    val comment: String? = null,
)

@JsonClass(generateAdapter = true)
data class LeaveResponseDto(
    val id: Long,
    val staff_id: Long,
    val starts: String,
    val ends: String,
    val reason: String,
    val status: String,
    val comment: String? = null,
    val reviewed_at: String? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class InvitationCreateDto(val email: String, val name: String)

@JsonClass(generateAdapter = true)
data class InvitationAnswerDto(val token: String, val displayName: String? = null)

@JsonClass(generateAdapter = true)
data class InvitationResponseDto(
    val id: String,
    val email: String,
    val status: String,
    val expires_at: String? = null,
    val version: Long? = null,
)

@JsonClass(generateAdapter = true)
data class StaffInboxInvitationDto(
    val id: String? = null,
    val shopName: String? = null,
    val shopSlug: String? = null,
    val email: String? = null,
    val status: String? = null,
    val token: String? = null,
    val expires_at: String? = null,
)

@JsonClass(generateAdapter = true)
data class MediaItemDto(
    val id: String,
    val kind: String,
    val target: Long,
    val width: Int = 0,
    val height: Int = 0,
    val sources: Map<String, String> = emptyMap(),
)

// --- Phase 05: Visits (Bookings, Readiness, Options, Slots, Quotes, Payments) ---

@JsonClass(generateAdapter = true)
data class BookingReadinessCheckDto(
    val code: String,
    val ready: Boolean,
    val message: String,
    val target: String,
)

@JsonClass(generateAdapter = true)
data class BookingUnavailableServiceDto(
    val service: Long,
    val treatment: String,
    val code: String,
    val message: String,
)

@JsonClass(generateAdapter = true)
data class BookingOfferDto(
    val shop: Long? = null,
    val instant: Boolean? = null,
    val service: Long? = null,
    val staff: Long? = null,
    val name: String? = null,
    val category: String? = null,
    val price: Double? = null,
    val duration: Int? = null,
    val buffer: Int? = null,
)

@JsonClass(generateAdapter = true)
data class BookingOptionsDto(
    val offers: List<BookingOfferDto> = emptyList(),
    val missing: List<String> = emptyList(),
    val unavailable: List<BookingUnavailableServiceDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class BookingReadinessReportDto(
    val published: Boolean = false,
    val ready: Boolean = false,
    val instant: Boolean = false,
    val ownerProfile: Boolean = false,
    val checks: List<BookingReadinessCheckDto> = emptyList(),
    val options: BookingOptionsDto? = null,
)

@JsonClass(generateAdapter = true)
data class VisitPickDto(
    val shop: Long,
    val staff: Long = 0,
    val chair: Long = 0,
    val services: List<Long>,
    val mode: String = "AUTO", // SPECIFIC | AUTO | FASTEST | ANY
    val start: String? = null, // ISO-8601 Instant
)

@JsonClass(generateAdapter = true)
data class VisitQuoteDto(
    val pick: VisitPickDto,
    val price: Double = 0.0,
    val token: Int = 0,
    val completion: String = "",
    val release: String = "",
    val barber: String = "",
    val seat: Int = 0,
    val items: List<StaffOfferDto> = emptyList(),
    val additional: Boolean = false,
    val atSalon: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class VisitSlotSearchDto(
    val pick: VisitPickDto,
    val date: String, // yyyy-MM-dd
)

@JsonClass(generateAdapter = true)
data class HoldVisitRequestDto(
    val id: String, // UUID idempotency key
    val pick: VisitPickDto,
    val price: Double,
    val release: String, // ISO-8601 Instant
    val instant: Boolean,
    val notes: String = "",
    val token: Int = 0,
    val additional: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class WalkVisitRequestDto(
    val id: String,
    val pick: VisitPickDto,
    val name: String,
    val phone: String,
    val method: String = "CASH",
    val offline: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class VisitDecisionDto(
    val reason: String? = null,
    val time: String? = null, // ISO-8601 Instant
)

@JsonClass(generateAdapter = true)
data class VisitSummaryDto(
    val id: String,
    val slug: String? = null,
    val shop: Long? = null,
    val staff: Long? = null,
    val salon: String? = null,
    val barber: String? = null,
    val treatment: String? = null,
    val seat: Int? = null,
    val price: Double? = null,
    val token: Int? = null,
    val notes: String? = null,
    val starts: String? = null,
    val finishes: String? = null,
    val deadline: String? = null,
    val paid: Boolean = false,
    val ordered: Boolean = false,
    val state: String? = null,
    val source: String? = null,
    val method: String? = null,
    val reason: String? = null,
    val timeline: String? = null,
    val customer_name: String? = null,
    val payment_status: String? = null,
    val refund: String? = null,
    val grace_minutes: Int? = null,
    val repeat_services: String? = null,
)

@JsonClass(generateAdapter = true)
data class VisitShopMetaDto(
    val id: Long,
    val name: String,
    val slot_minutes: Int = 15,
    val notice_minutes: Int = 60,
    val advance_days: Int = 14,
    val grace_minutes: Int = 15,
    val instant: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class VisitListResponseDto(
    val rows: List<VisitSummaryDto> = emptyList(),
    val hasMore: Boolean = false,
    val queueScope: String? = null,
    val shops: List<VisitShopMetaDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class VisitIdResponseDto(val id: String)

@JsonClass(generateAdapter = true)
data class RazorpayVerifyRequestDto(
    val razorpay_order_id: String,
    val razorpay_payment_id: String,
    val razorpay_signature: String,
)

@JsonClass(generateAdapter = true)
data class RazorpayVerifyResponseDto(val received: Boolean = false)

// --- Phase 05–06: Notifications Inbox (/api/v1/notifications) ---

@JsonClass(generateAdapter = true)
data class NotificationCountDto(
    val revision: Long = 0,
    val unread: Int = 0,
    val latest: Long = 0,
)

@JsonClass(generateAdapter = true)
data class NotificationItemDto(
    val id: Long,
    val visit: String? = null,
    val event: String? = null,
    val title: String? = null,
    val message: String? = null,
    val created: String? = null,
    val read_at: String? = null,
    val audience: String? = null,
    val shop: Long? = null,
    val link: String? = null,
)

@JsonClass(generateAdapter = true)
data class NotificationOptionalPrefsDto(
    val review: Boolean = false,
    val rebook: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class NotificationPageDto(
    val rows: List<NotificationItemDto> = emptyList(),
    val more: Boolean = false,
    val optional: NotificationOptionalPrefsDto? = null,
    val reminders: Boolean = true,
)

// --- Phase 06: Favourites (/api/v1/favourites) ---

@JsonClass(generateAdapter = true)
data class FavouriteItemDto(
    val id: Long,
    val created: String? = null,
    val slug: String,
    val name: String,
    val staff: Long? = null,
    val display_name: String? = null,
    val average: Double? = null,
    val votes: Long = 0,
    val available: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class FavouritesPageDto(
    val rows: List<FavouriteItemDto> = emptyList(),
    val more: Boolean = false,
    val total: Long = 0,
)

@JsonClass(generateAdapter = true)
data class FavouriteSavedDto(val saved: Boolean = false)

// --- Phase 06: Public Reviews & Discussion (/api/v1/shops/{slug}/reviews, /api/v1/reviews) ---

@JsonClass(generateAdapter = true)
data class ReviewSummaryDto(
    val count: Long = 0,
    val average: Double? = null,
)

@JsonClass(generateAdapter = true)
data class ReviewDistributionDto(
    val rating: Int,
    val votes: Long = 0,
)

@JsonClass(generateAdapter = true)
data class PublicReviewRowDto(
    val id: String,
    val salon: String? = null,
    val slug: String? = null,
    val rating: Int,
    val body: String? = null,
    val reply: String? = null,
    val photos: String? = null,
    val published: String? = null,
    val edited: Boolean = false,
    val reviewer: String? = null,
)

@JsonClass(generateAdapter = true)
data class PublicReviewsResponseDto(
    val summary: ReviewSummaryDto = ReviewSummaryDto(),
    val distribution: List<ReviewDistributionDto> = emptyList(),
    val rows: List<PublicReviewRowDto> = emptyList(),
    val more: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class VisitReviewEntryDto(
    val id: String,
    val subject: String,
    val rating: Int,
    val body: String? = null,
    val visibility: String? = null,
    val revision: Long = 0,
    val editable: Boolean = false,
    val edit_until: Long? = null,
)

@JsonClass(generateAdapter = true)
data class VisitReviewStatusDto(
    val available: Boolean = false,
    val customer: Boolean = false,
    val received: Boolean = false,
    val performed: Boolean = false,
    val open: Boolean = false,
    val submit_until: Long? = null,
    val reviews: List<VisitReviewEntryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ReviewCreateRequestDto(
    val rating: Int,
    val text: String,
)

@JsonClass(generateAdapter = true)
data class ReviewReplyRequestDto(val text: String, val revision: Long)

// --- Phase 06: Reputation & Analytics (/api/v1/reputation) ---

@JsonClass(generateAdapter = true)
data class ReputationPeriodDto(
    val votes: Long = 0,
    val average: Double? = null,
    val awaiting: Long? = null,
)

@JsonClass(generateAdapter = true)
data class ReputationTrendPointDto(
    val day: String,
    val votes: Long = 0,
    val average: Double? = null,
)

@JsonClass(generateAdapter = true)
data class BarberReputationDto(
    val barber: String,
    val votes: Long = 0,
    val average: Double? = null,
)

@JsonClass(generateAdapter = true)
data class ReputationReportDto(
    val zone: String? = null,
    val start: String? = null,
    val end: String? = null,
    val lifetime: ReputationPeriodDto = ReputationPeriodDto(),
    val period: ReputationPeriodDto = ReputationPeriodDto(),
    val distribution: List<ReviewDistributionDto> = emptyList(),
    val trend: List<ReputationTrendPointDto> = emptyList(),
    val barbers: List<BarberReputationDto> = emptyList(),
)
