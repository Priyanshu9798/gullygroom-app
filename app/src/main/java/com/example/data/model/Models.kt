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
    val freeCancellationHours: Int = 2,
    val cleanupBufferMinutes: Int = 10,
    val lateGraceMinutes: Int = 15,
    val walkInsAccepted: Boolean = true,
    val onlinePaymentAccepted: Boolean = false,
    val payAtSalonAccepted: Boolean = true,
    val groupBookingAccepted: Boolean = false,
)

@Immutable
data class CityOption(
    val id: String,
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double,
    val areas: List<String>,
)

@Immutable
data class ServiceCategory(
    val id: String,
    val name: String,
    val shortLabel: String,
    val iconKey: String,
)

@Immutable
data class SalonServiceItem(
    val id: String,
    val categoryId: String,
    val name: String,
    val description: String,
    val priceInr: Int?,
    val durationMinutes: Int?,
    val isActive: Boolean = true,
)

@Immutable
data class Salon(
    val id: String,
    val slug: String = id,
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
    val latitude: Double,
    val longitude: Double,
    val status: SalonStatus,
    val isFeatured: Boolean,
    val facilities: List<String>,
    val services: List<SalonServiceItem>,
    @DrawableRes val imageResIds: List<Int>,
    val ownerName: String,
    val ownerEmail: String,
    val isVisible: Boolean = true,
    val version: Long? = null,
    val policy: SalonPolicy = SalonPolicy(),
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val category: String,
    val timestampLabel: String,
    val isRead: Boolean = false,
)

@Immutable
data class UserSession(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val isLiveBackendSession: Boolean = false,
)

enum class BookingStatus(val label: String) {
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled"),
}

@Immutable
data class AppointmentBooking(
    val id: String,
    val salonId: String,
    val salonName: String,
    val salonArea: String,
    val salonCity: String,
    val salonAddress: String,
    val salonPhone: String,
    val salonLatitude: Double,
    val salonLongitude: Double,
    val serviceIds: List<String>,
    val serviceNames: List<String>,
    val dateIso: String,
    val dateLabel: String,
    val timeSlot: String,
    val totalPriceInr: Int,
    val totalDurationMinutes: Int,
    val customerName: String,
    val customerPhone: String,
    val notes: String = "",
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
