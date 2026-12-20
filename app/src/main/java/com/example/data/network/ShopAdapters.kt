package com.example.data.network

import com.example.R
import com.example.data.model.Salon
import com.example.data.model.SalonPolicy
import com.example.data.model.SalonStatus
import com.example.data.model.ShopType
import com.example.data.model.UserRole
import java.text.NumberFormat
import java.util.Locale

/**
 * Adapter layer mapping GullyGroom Spring Boot DTOs to clean Compose UI models.
 * Keeps UI completely decoupled from raw REST payloads.
 */
object ShopAdapters {
    private val inrFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    /** Formats paise (e.g., 25000) to INR string ("₹250"), matching brand.js in gullygroom_frontend. */
    fun formatPaise(paise: Long): String = inrFormatter.format(paise / 100.0)

    fun mapRole(raw: String?): UserRole = when (raw?.uppercase()) {
        "OWNER" -> UserRole.OWNER
        "STAFF" -> UserRole.STAFF
        "ADMIN" -> UserRole.ADMIN
        else -> UserRole.CUSTOMER
    }

    fun mapShopType(raw: String?): ShopType = when (raw?.uppercase()) {
        "BARBER_SHOP" -> ShopType.BARBER_SHOP
        "GENTS" -> ShopType.GENTS
        "LADIES" -> ShopType.LADIES
        else -> ShopType.UNISEX
    }

    fun mapShopStatus(raw: String?): SalonStatus = when (raw?.uppercase()) {
        "DRAFT" -> SalonStatus.DRAFT
        "PENDING" -> SalonStatus.PENDING
        "ACTIVE" -> SalonStatus.ACTIVE
        "REJECTED" -> SalonStatus.REJECTED
        "PAUSED" -> SalonStatus.PAUSED
        "SUSPENDED" -> SalonStatus.SUSPENDED
        "ARCHIVED" -> SalonStatus.ARCHIVED
        else -> SalonStatus.PENDING
    }

    fun formatTodayHours(hours: List<DayBusinessHoursDto>): String? {
        if (hours.isEmpty()) return null
        val cal = java.util.Calendar.getInstance()
        val javaDay = cal.get(java.util.Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        val isoDay = if (javaDay == java.util.Calendar.SUNDAY) 7 else javaDay - 1
        val today = hours.firstOrNull { it.dayOfWeek == isoDay } ?: return null
        if (today.closed || today.intervals.isEmpty()) return "Closed today"
        val first = today.intervals.first()
        return "${shortTime(first.startTime)} – ${shortTime(first.endTime)}"
    }

    private fun shortTime(raw: String): String {
        val parts = raw.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return raw
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val suffix = if (h >= 12) "PM" else "AM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return if (m == 0) "$h12 $suffix" else "$h12:${m.toString().padStart(2, '0')} $suffix"
    }

    fun mapPolicy(dto: PolicyResponseDto?): SalonPolicy = if (dto == null) {
        SalonPolicy()
    } else {
        SalonPolicy(
            minAdvanceMinutes = dto.minAdvanceMinutes,
            maxAdvanceDays = dto.maxAdvanceDays,
            freeCancellationHours = dto.freeCancellationHours,
            cleanupBufferMinutes = dto.cleanupBufferMinutes,
            lateGraceMinutes = dto.lateGraceMinutes,
            walkInsAccepted = dto.walkInsAccepted,
            onlinePaymentAccepted = dto.onlinePaymentAccepted,
            payAtSalonAccepted = dto.payAtSalonAccepted,
            groupBookingAccepted = dto.groupBookingAccepted,
        )
    }

    fun fromPublicSummary(dto: PublicShopSummaryResponseDto): Salon {
        val type = mapShopType(dto.shopType)
        val fallbackImage = if (type == ShopType.UNISEX || type == ShopType.LADIES) {
            R.drawable.img_salon_papermind_1797772104247
        } else {
            R.drawable.img_salon_classic_1797772105062
        }
        return Salon(
            id = dto.publicId,
            slug = dto.slug,
            name = dto.name,
            shopType = type,
            categoryLabel = type.displayLabel,
            area = dto.locality.orEmpty().ifBlank { dto.city.orEmpty() },
            city = dto.city.orEmpty(),
            fullAddress = listOfNotNull(dto.locality, dto.city).filter { it.isNotBlank() }.joinToString(", "),
            phone = "",
            email = "",
            description = dto.description.orEmpty(),
            openingHours = null, // Populated from GET /api/v1/shops/{slug}
            latitude = dto.latitude ?: 23.1686,
            longitude = dto.longitude ?: 79.9339,
            status = SalonStatus.ACTIVE,
            isFeatured = true,
            facilities = dto.amenities.map { it.name },
            services = emptyList(), // Populated when backend Module 04 (service catalog) ships
            imageResIds = listOf(fallbackImage),
            ownerName = "",
            ownerEmail = "",
            isVisible = true,
        )
    }

    fun enrichWithPublicDetail(base: Salon, detail: PublicShopDetailResponseDto): Salon {
        val addr = detail.address
        val formattedAddress = listOfNotNull(
            addr?.addressLine1,
            addr?.addressLine2,
            addr?.landmark,
            addr?.locality,
            addr?.city,
            addr?.state,
            addr?.postalCode,
        ).filter { it.isNotBlank() }.joinToString(", ")

        return base.copy(
            description = detail.description ?: base.description,
            phone = detail.contactMobile ?: base.phone,
            email = detail.contactEmail ?: base.email,
            fullAddress = formattedAddress.ifBlank { base.fullAddress },
            latitude = addr?.latitude ?: base.latitude,
            longitude = addr?.longitude ?: base.longitude,
            facilities = detail.amenities.map { it.name }.ifEmpty { base.facilities },
            openingHours = formatTodayHours(detail.businessHours) ?: base.openingHours,
            policy = mapPolicy(detail.policy),
        )
    }
}
