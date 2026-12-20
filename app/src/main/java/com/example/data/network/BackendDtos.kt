package com.example.data.network

import com.squareup.moshi.JsonClass

/**
 * Exact Moshi DTO mirrors of the Spring Boot backend at:
 * https://github.com/Priyanshu9798/gullygroom (gullygroom_backend)
 *
 * Modules covered by the live backend right now:
 *  - Module 01: Foundation (/api/v1/status)
 *  - Module 02: Authentication & Users (/api/v1/auth, /api/v1/users)
 *  - Module 03: Salon Management (/api/v1/shops, /api/v1/owner/shops, /api/v1/admin)
 */

// --- Common Envelopes ---

@JsonClass(generateAdapter = true)
data class PageResponseDto<T>(
    val items: List<T> = emptyList(),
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
data class VerifyEmailRequestDto(
    val email: String,
    val otp: String,
)

@JsonClass(generateAdapter = true)
data class ResendEmailOtpRequestDto(
    val email: String,
)

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    val identifier: String, // email or verified mobile number
    val password: String,
)

@JsonClass(generateAdapter = true)
data class TokenResponseDto(
    val accessToken: String,
    val tokenType: String? = "Bearer",
    val expiresInSeconds: Long = 900,
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequestDto(
    val email: String,
)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequestDto(
    val token: String,
    val newPassword: String,
)

@JsonClass(generateAdapter = true)
data class SendMobileOtpRequestDto(
    val mobile: String,
    val currentPassword: String? = null,
)

@JsonClass(generateAdapter = true)
data class VerifyMobileOtpRequestDto(
    val mobile: String,
    val otp: String,
)

@JsonClass(generateAdapter = true)
data class AcceptStaffInvitationRequestDto(
    val token: String,
    val fullName: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class MessageResponseDto(
    val message: String,
)

// --- User DTOs (/api/v1/users) ---

@JsonClass(generateAdapter = true)
data class UserMeResponseDto(
    val id: Long,
    val email: String,
    val mobileE164: String? = null,
    val role: String, // CUSTOMER | OWNER | STAFF | ADMIN
    val accountStatus: String, // PENDING_VERIFICATION | ACTIVE | SUSPENDED | BANNED | DELETED
    val emailVerified: Boolean = false,
    val mobileVerified: Boolean = false,
    val fullName: String? = null,
    val reminderChannel: String? = null, // PUSH | SMS | BOTH | OFF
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
data class ChangePasswordRequestDto(
    val currentPassword: String,
    val newPassword: String,
)

@JsonClass(generateAdapter = true)
data class SessionResponseDto(
    val id: String,
    val deviceLabel: String? = null,
    val ipAddress: String? = null,
    val createdAt: String? = null,
    val lastUsedAt: String? = null,
    val expiresAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class AdminUpdateUserStatusRequestDto(
    val status: String,
    val reason: String,
)

// --- Shop DTOs (/api/v1/shops, /api/v1/owner/shops, /api/v1/admin/shops) ---

@JsonClass(generateAdapter = true)
data class CreateShopRequestDto(
    val name: String,
    val description: String? = null,
    val shopType: String, // BARBER_SHOP | GENTS | LADIES | UNISEX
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
    val postalCode: String, // 6-digit Indian PIN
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
data class BusinessIntervalDto(
    val startTime: String, // HH:mm:ss or HH:mm
    val endTime: String,
)

@JsonClass(generateAdapter = true)
data class DayBusinessHoursDto(
    val dayOfWeek: Int, // 1..7 (ISO Mon=1..Sun=7)
    val closed: Boolean,
    val intervals: List<BusinessIntervalDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PutBusinessHoursRequestDto(
    val days: List<DayBusinessHoursDto>,
)

@JsonClass(generateAdapter = true)
data class HolidayRequestDto(
    val startDate: String, // yyyy-MM-dd
    val endDate: String,
    val closed: Boolean,
    val specialOpenTime: String? = null,
    val specialCloseTime: String? = null,
    val reason: String,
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
)

@JsonClass(generateAdapter = true)
data class AmenityResponseDto(
    val id: Long,
    val code: String,
    val name: String,
    val active: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class PutAmenitiesRequestDto(
    val amenityIds: List<Long>,
)

@JsonClass(generateAdapter = true)
data class CreateAmenityRequestDto(
    val code: String,
    val name: String,
)

@JsonClass(generateAdapter = true)
data class UpdateAmenityRequestDto(
    val name: String? = null,
    val active: Boolean? = null,
)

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
)

@JsonClass(generateAdapter = true)
data class PolicyResponseDto(
    val minAdvanceMinutes: Int = 60,
    val maxAdvanceDays: Int = 14,
    val freeCancellationHours: Int = 2,
    val cleanupBufferMinutes: Int = 10,
    val lateGraceMinutes: Int = 15,
    val walkInsAccepted: Boolean = true,
    val onlinePaymentAccepted: Boolean = false,
    val payAtSalonAccepted: Boolean = true,
    val groupBookingAccepted: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class AdminDecisionRequestDto(
    val reason: String,
    val restoreToStatus: String? = null,
)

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
)

// --- Future Booking Module Contract (Pending Backend Module 04) ---
// Amounts in GullyGroom backend/frontend use paise (1 INR = 100 paise).

@JsonClass(generateAdapter = true)
data class CreateBookingRequestDto(
    val shopPublicId: String,
    val serviceIds: List<String>,
    val dateIso: String,
    val timeSlot: String,
    val customerName: String,
    val customerMobile: String,
    val notes: String = "",
)

@JsonClass(generateAdapter = true)
data class BookingResponseDto(
    val id: String,
    val shopPublicId: String,
    val shopName: String,
    val dateIso: String,
    val timeSlot: String,
    val totalPricePaise: Long,
    val totalDurationMinutes: Int,
    val status: String,
)
