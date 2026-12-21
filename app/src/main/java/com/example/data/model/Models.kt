package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

/** Matches com.gullygroom.user.UserRole */
enum class UserRole(val label: String) {
    CUSTOMER("Customer"),
    OWNER("Salon Owner"),
    STAFF("Staff"),
    ADMIN("Admin"),
}

/** Matches com.gullygroom.shop.ShopType */
enum class ShopType(val displayLabel: String) {
    BARBER_SHOP("BARBERSHOP"),
    GENTS("MEN'S SALON"),
    LADIES("LADIES SALON"),
    UNISEX("UNISEX SALON"),
}

/** Matches com.gullygroom.shop.ShopStatus */
enum class SalonStatus(val label: String) {
    DRAFT("Draft"),
    PENDING("Pending Review"),
    ACTIVE("Verified"),
    REJECTED("Rejected"),
    PAUSED("Paused"),
    SUSPENDED("Suspended"),
    ARCHIVED("Archived"),
}

/** Matches com.gullygroom.shop.ShopDtos.PolicyResponse */
@Immutable
data class SalonPolicy(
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
    val legacyNote: String? = null,
)

@Immutable
data class CityOption(
    val id: String,
    val name: String,
    val state: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val areas: List<String> = emptyList(),
)

/** Static filter taxonomy mirroring backend CatalogService category enum (HAIR|BEARD|FACE|KIDS|OTHER). */
@Immutable
data class ServiceCategory(
    val id: String,
    val name: String,
    val shortLabel: String,
    val iconKey: String,
)

object BackendCategories {
    val all: List<ServiceCategory> = listOf(
        ServiceCategory("HAIR", "Hair", "Hair", "scissors"),
        ServiceCategory("BEARD", "Beard", "Beard", "face"),
        ServiceCategory("FACE", "Face", "Face", "sparkle"),
        ServiceCategory("KIDS", "Kids", "Kids", "air"),
        ServiceCategory("OTHER", "Other", "Other", "grid"),
    )
}

@Immutable
data class SalonServiceItem(
    val id: String,
    val categoryId: String,
    val name: String,
    val description: String,
    val priceInr: Int?,
    val durationMinutes: Int?,
    val bufferMinutes: Int = 0,
    val featured: Boolean = false,
    val isActive: Boolean = true,
    val unavailableReason: String? = null,
    val version: Long? = null,
)

@Immutable
data class DaySchedule(
    val dayName: String,
    val hours: String,
    val isClosed: Boolean = false,
)

@Immutable
data class HolidayNotice(
    val dateRange: String,
    val reason: String,
)

@Immutable
data class Stylist(
    val id: String,
    val salonId: String,
    val name: String,
    val specialty: String,
    val experienceYears: Int,
    val bio: String = "",
    val title: String = "",
    val level: String = "SENIOR",
    val averageRating: Double? = null,
    val reviewCount: Long = 0,
    val isActive: Boolean = true,
    val version: Long? = null,
)

@Immutable
data class SalonChair(
    val id: String,
    val number: Int,
    val name: String,
    val status: String = "ACTIVE",
    val description: String = "",
    val version: Long? = null,
)

@Immutable
data class SalonReview(
    val id: String,
    val bookingId: String?,
    val salonId: String,
    val customerName: String,
    val rating: Int, // 1..5
    val comment: String,
    val dateLabel: String,
    val reply: String? = null,
    val edited: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isHidden: Boolean = false,
)

@Immutable
data class Salon(
    val id: String,
    val slug: String = id,
    val shopNumericId: Long? = null,
    val name: String,
    val shopType: ShopType = ShopType.UNISEX,
    val categoryLabel: String,
    val area: String,
    val city: String,
    val fullAddress: String,
    val phone: String,
    val email: String,
    val description: String,
    val openingHours: String?, // null renders "Hours unavailable"
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: SalonStatus,
    val isFeatured: Boolean = false,
    val ratingAverage: Double? = null,
    val reviewCount: Long = 0,
    val facilities: List<String> = emptyList(),
    val services: List<SalonServiceItem> = emptyList(),
    @DrawableRes val imageResIds: List<Int> = emptyList(),
    val coverUrl: String? = null,
    val ownerName: String = "",
    val ownerEmail: String = "",
    val isVisible: Boolean = true,
    val version: Long? = null,
    val policy: SalonPolicy = SalonPolicy(),
    val weeklyHours: List<DaySchedule> = emptyList(),
    val holidayNotice: HolidayNotice? = null,
)

/** Notification categories shown in the Notification Centre. */
enum class NotificationCategory(val label: String) {
    ALL("All"),
    BOOKINGS("Bookings"),
    PAYMENTS("Payments"),
    SALONS("Salons"),
    ACCOUNT("Account"),
}

@Immutable
data class AppNotification(
    val id: String,
    val serverId: Long? = null,
    val title: String,
    val message: String,
    val category: String,
    val timestampLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val relatedBookingId: String? = null,
    val relatedSalonId: String? = null,
)

@Immutable
data class UserSession(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val reminderChannel: ReminderChannel = ReminderChannel.PUSH,
    val reminderLeadMinutes: Int = 60,
    val emailVerified: Boolean = false,
    val mobileVerified: Boolean = false,
    val isLiveBackendSession: Boolean = true,
)

/** Payment modes supported by backend Visits & Policy. */
enum class PaymentMethod(val label: String, val subtitle: String) {
    PAY_AT_SALON("Pay at Salon", "Pay directly at the counter after your grooming session"),
    UPI("UPI (Online)", "Verified via Razorpay order callback when online gateway is enabled"),
    CARD("Card (Online)", "Verified via Razorpay order callback when online gateway is enabled"),
}

/** Honest payment lifecycle states mirrored from backend VisitPayments. */
enum class PaymentStatus(val label: String) {
    PAY_AT_SALON("Due at Salon"),
    PENDING_VERIFICATION("Awaiting Payment"),
    PAID_ONLINE("Paid Online"),
    PAID_AT_SALON("Paid at Salon"),
    REFUND_PENDING("Refund Pending"),
    CANCELLED("Not Charged"),
}

/** Matches backend reminder_channel enum in UserMeResponseDto. */
enum class ReminderChannel(val label: String) {
    PUSH("Push"),
    SMS("SMS"),
    BOTH("Both"),
    OFF("Off"),
}

/** Explicit booking lifecycle state matching backend gg_visits.state. */
enum class BookingStatus(val label: String) {
    AWAITING_APPROVAL("Awaiting Approval"),
    AWAITING_PAYMENT("Awaiting Payment"),
    CONFIRMED("Confirmed"),
    CHECKED_IN("Checked In"),
    IN_PROGRESS("In Progress"),
    RESCHEDULED("Rescheduled"),
    COMPLETED("Completed"),
    NO_SHOW("No Show"),
    EXPIRED("Expired"),
    CANCELLED("Cancelled"),
}

@Immutable
data class AppointmentBooking(
    val id: String,
    val idempotencyKey: String = id,
    val checkInCode: String = id.takeLast(6).uppercase(),
    val salonId: String,
    val salonSlug: String = "",
    val shopNumericId: Long? = null,
    val salonName: String,
    val salonArea: String = "",
    val salonCity: String = "",
    val salonAddress: String = "",
    val salonPhone: String = "",
    val serviceIds: List<String> = emptyList(),
    val serviceNames: List<String> = emptyList(),
    val stylistId: String? = null,
    val stylistName: String = "Any available barber",
    val seatNumber: Int? = null,
    val dateIso: String,
    val dateLabel: String,
    val timeSlot: String,
    val startMinutesFromMidnight: Int = 600,
    val startsIso: String? = null,
    val finishesIso: String? = null,
    val deadlineIso: String? = null,
    val subtotalInr: Int = 0,
    val tokenPaise: Int = 0,
    val totalPriceInr: Int,
    val totalPricePaise: Long = totalPriceInr * 100L,
    val totalDurationMinutes: Int = 0,
    val cleanupBufferMinutes: Int = 0,
    val customerName: String = "",
    val customerPhone: String = "",
    val notes: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.PAY_AT_SALON,
    val paymentStatus: PaymentStatus = PaymentStatus.PAY_AT_SALON,
    val paid: Boolean = false,
    val ordered: Boolean = false,
    val refundStatus: String? = null,
    val rescheduleCount: Int = 0,
    val cancellationReason: String? = null,
    val reviewed: Boolean = false,
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val history: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val canReschedule: Boolean
        get() = (status == BookingStatus.CONFIRMED || status == BookingStatus.RESCHEDULED || status == BookingStatus.AWAITING_APPROVAL) && rescheduleCount < 1

    val isActive: Boolean
        get() = status == BookingStatus.AWAITING_APPROVAL ||
            status == BookingStatus.AWAITING_PAYMENT ||
            status == BookingStatus.CONFIRMED ||
            status == BookingStatus.CHECKED_IN ||
            status == BookingStatus.IN_PROGRESS ||
            status == BookingStatus.RESCHEDULED
}

@Immutable
data class ReadinessCheckItem(
    val code: String,
    val ready: Boolean,
    val message: String,
    val target: String,
)

@Immutable
data class ReadinessSummary(
    val published: Boolean,
    val ready: Boolean,
    val instant: Boolean,
    val checks: List<ReadinessCheckItem>,
)

@Immutable
data class ReputationSummary(
    val lifetimeVotes: Long = 0,
    val lifetimeAverage: Double? = null,
    val periodVotes: Long = 0,
    val periodAverage: Double? = null,
    val awaitingReplies: Long = 0,
    val distribution: Map<Int, Long> = emptyMap(),
    val trend: List<Pair<String, Long>> = emptyList(),
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
