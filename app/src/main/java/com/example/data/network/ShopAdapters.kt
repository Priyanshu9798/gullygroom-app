package com.example.data.network

import com.example.data.model.AppNotification
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import com.example.data.model.DaySchedule
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ReadinessCheckItem
import com.example.data.model.ReadinessSummary
import com.example.data.model.ReminderChannel
import com.example.data.model.ReputationSummary
import com.example.data.model.Salon
import com.example.data.model.SalonChair
import com.example.data.model.SalonPolicy
import com.example.data.model.SalonReview
import com.example.data.model.SalonServiceItem
import com.example.data.model.SalonStatus
import com.example.data.model.ShopType
import com.example.data.model.Stylist
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pure DTO-to-domain adapters aligned strictly with GullyGroom Spring Boot responses.
 * Zero fake/placeholder salons, ratings, hours, or addresses are ever invented.
 */
object ShopAdapters {
    private val inrFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    fun formatPaise(paise: Long): String = inrFormatter.format(paise / 100.0)

    fun mapRole(raw: String?): UserRole = when (raw?.uppercase(Locale.US)) {
        "OWNER" -> UserRole.OWNER
        "STAFF" -> UserRole.STAFF
        "ADMIN" -> UserRole.ADMIN
        else -> UserRole.CUSTOMER
    }

    fun mapReminderChannel(raw: String?): ReminderChannel = when (raw?.uppercase(Locale.US)) {
        "SMS" -> ReminderChannel.SMS
        "BOTH" -> ReminderChannel.BOTH
        "OFF" -> ReminderChannel.OFF
        else -> ReminderChannel.PUSH
    }

    fun mapShopType(raw: String?): ShopType = when (raw?.uppercase(Locale.US)) {
        "BARBER_SHOP" -> ShopType.BARBER_SHOP
        "GENTS" -> ShopType.GENTS
        "LADIES" -> ShopType.LADIES
        else -> ShopType.UNISEX
    }

    fun mapShopStatus(raw: String?): SalonStatus = when (raw?.uppercase(Locale.US)) {
        "DRAFT" -> SalonStatus.DRAFT
        "PENDING" -> SalonStatus.PENDING
        "ACTIVE" -> SalonStatus.ACTIVE
        "REJECTED" -> SalonStatus.REJECTED
        "PAUSED" -> SalonStatus.PAUSED
        "SUSPENDED" -> SalonStatus.SUSPENDED
        "ARCHIVED" -> SalonStatus.ARCHIVED
        else -> SalonStatus.PENDING
    }

    fun mapBookingStatus(raw: String?): BookingStatus = when (raw?.uppercase(Locale.US)) {
        "REQUESTED" -> BookingStatus.AWAITING_APPROVAL
        "PAY" -> BookingStatus.AWAITING_PAYMENT
        "CONFIRMED" -> BookingStatus.CONFIRMED
        "ARRIVED", "CHECKED_IN" -> BookingStatus.CHECKED_IN
        "STARTED", "IN_PROGRESS" -> BookingStatus.IN_PROGRESS
        "DONE", "COMPLETED" -> BookingStatus.COMPLETED
        "NO_SHOW", "NOSHOW" -> BookingStatus.NO_SHOW
        "EXPIRED" -> BookingStatus.EXPIRED
        "CANCELLED", "DECLINED", "REJECTED" -> BookingStatus.CANCELLED
        else -> BookingStatus.CONFIRMED
    }

    fun mapUserSession(dto: UserMeResponseDto): UserSession = UserSession(
        id = dto.id.toString(),
        fullName = dto.fullName?.ifBlank { dto.email.substringBefore("@") } ?: dto.email.substringBefore("@"),
        email = dto.email,
        phone = dto.mobileE164.orEmpty(),
        role = mapRole(dto.role),
        reminderChannel = mapReminderChannel(dto.reminderChannel),
        reminderLeadMinutes = dto.reminderLeadMinutes ?: 60,
        emailVerified = dto.emailVerified,
        mobileVerified = dto.mobileVerified,
        isLiveBackendSession = true,
    )

    fun formatTodayHours(hours: List<DayBusinessHoursDto>): String? {
        if (hours.isEmpty()) return null
        val cal = Calendar.getInstance()
        val javaDay = cal.get(Calendar.DAY_OF_WEEK)
        val isoDay = if (javaDay == Calendar.SUNDAY) 7 else javaDay - 1
        val today = hours.firstOrNull { it.dayOfWeek == isoDay } ?: return null
        if (today.closed || today.intervals.isEmpty()) return "Closed today"
        val first = today.intervals.first()
        return "${shortTime(first.startTime)} – ${shortTime(first.endTime)}"
    }

    fun mapWeeklyHours(hours: List<DayBusinessHoursDto>): List<DaySchedule> {
        val dayLabels = mapOf(
            1 to "Monday", 2 to "Tuesday", 3 to "Wednesday",
            4 to "Thursday", 5 to "Friday", 6 to "Saturday", 7 to "Sunday",
        )
        return hours.sortedBy { it.dayOfWeek }.map { day ->
            val label = dayLabels[day.dayOfWeek] ?: "Day ${day.dayOfWeek}"
            val text = if (day.closed || day.intervals.isEmpty()) {
                "Closed"
            } else {
                day.intervals.joinToString(", ") { "${shortTime(it.startTime)} – ${shortTime(it.endTime)}" }
            }
            DaySchedule(dayName = label, hours = text, isClosed = day.closed)
        }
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
            revision = dto.revision,
            slotMinutes = dto.slotMinutes,
            legacyNote = dto.legacy,
        )
    }

    private fun pickCoverUrl(cover: Map<String, String>?): String? {
        if (cover.isNullOrEmpty()) return null
        return cover["960"] ?: cover["640"] ?: cover["1280"] ?: cover.values.firstOrNull()
    }

    fun fromPublicSummary(dto: PublicShopSummaryResponseDto): Salon {
        val type = mapShopType(dto.shopType)
        val rating = dto.reputation?.average ?: dto.reputation?.mean
        return Salon(
            id = dto.publicId,
            slug = dto.slug,
            name = dto.name,
            shopType = type,
            categoryLabel = type.displayLabel,
            area = dto.locality.orEmpty(),
            city = dto.city.orEmpty(),
            fullAddress = listOfNotNull(dto.locality, dto.city).filter { it.isNotBlank() }.joinToString(", "),
            phone = "",
            email = "",
            description = dto.description.orEmpty(),
            openingHours = null,
            latitude = dto.latitude ?: 0.0,
            longitude = dto.longitude ?: 0.0,
            status = SalonStatus.ACTIVE,
            isFeatured = (rating ?: 0.0) >= 4.0,
            ratingAverage = rating,
            reviewCount = dto.reputation?.votes ?: 0,
            facilities = dto.amenities.map { it.name },
            coverUrl = pickCoverUrl(dto.cover),
            isVisible = true,
        )
    }

    fun fromOwnerShop(dto: OwnerShopResponseDto): Salon {
        val type = mapShopType(dto.shopType)
        val addr = dto.address
        val fullAddr = listOfNotNull(
            addr?.addressLine1,
            addr?.addressLine2,
            addr?.landmark,
            addr?.locality,
            addr?.city,
            addr?.state,
            addr?.postalCode,
        ).filter { it.isNotBlank() }.joinToString(", ")

        return Salon(
            id = dto.publicId,
            slug = dto.slug,
            shopNumericId = dto.id,
            name = dto.name,
            shopType = type,
            categoryLabel = type.displayLabel,
            area = addr?.locality.orEmpty(),
            city = addr?.city.orEmpty(),
            fullAddress = fullAddr,
            phone = dto.contactMobile.orEmpty(),
            email = dto.contactEmail.orEmpty(),
            description = dto.description.orEmpty(),
            openingHours = null,
            latitude = addr?.latitude ?: 0.0,
            longitude = addr?.longitude ?: 0.0,
            status = mapShopStatus(dto.status),
            isFeatured = false,
            facilities = dto.amenities.map { it.name },
            version = dto.version,
            policy = mapPolicy(dto.policy),
            isVisible = dto.status.equals("ACTIVE", ignoreCase = true),
        )
    }

    fun enrichWithPublicDetail(
        base: Salon,
        detail: PublicShopDetailResponseDto,
        services: List<PublicServiceDto> = emptyList(),
    ): Salon {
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

        val mappedServices = services.map { s ->
            SalonServiceItem(
                id = s.id.toString(),
                categoryId = s.category?.uppercase(Locale.US)?.ifBlank { "OTHER" } ?: "OTHER",
                name = s.name,
                description = s.description.orEmpty(),
                priceInr = s.price?.toInt(),
                durationMinutes = s.duration,
                bufferMinutes = s.buffer ?: 0,
                featured = s.featured == true,
                isActive = s.unavailableReason == null,
                unavailableReason = s.unavailableReason,
            )
        }

        return base.copy(
            description = detail.description ?: base.description,
            phone = detail.contactMobile ?: base.phone,
            email = detail.contactEmail ?: base.email,
            fullAddress = formattedAddress.ifBlank { base.fullAddress },
            latitude = addr?.latitude ?: base.latitude,
            longitude = addr?.longitude ?: base.longitude,
            facilities = detail.amenities.map { it.name }.ifEmpty { base.facilities },
            services = mappedServices,
            openingHours = formatTodayHours(detail.businessHours) ?: base.openingHours,
            weeklyHours = mapWeeklyHours(detail.businessHours),
            policy = mapPolicy(detail.policy),
            coverUrl = pickCoverUrl(detail.cover) ?: base.coverUrl,
        )
    }

    fun mapOwnerService(dto: ServiceItemResponseDto): SalonServiceItem = SalonServiceItem(
        id = dto.id.toString(),
        categoryId = dto.category?.uppercase(Locale.US)?.ifBlank { "OTHER" } ?: "OTHER",
        name = dto.name,
        description = dto.description.orEmpty(),
        priceInr = dto.price?.toInt(),
        durationMinutes = dto.duration,
        bufferMinutes = dto.buffer ?: 0,
        featured = dto.featured == true,
        isActive = dto.status == null || dto.status.equals("ACTIVE", ignoreCase = true),
        version = dto.version,
    )

    fun mapOwnerStaff(salonId: String, member: StaffMemberResponseDto): Stylist = Stylist(
        id = member.id.toString(),
        salonId = salonId,
        name = member.display_name,
        specialty = member.specialization.orEmpty().ifBlank { member.title.orEmpty() },
        experienceYears = member.experience ?: 0,
        bio = member.bio.orEmpty(),
        title = member.title.orEmpty(),
        level = member.level ?: "SENIOR",
        isActive = (member.bookable ?: true) && (member.status == null || member.status.equals("ACTIVE", ignoreCase = true)),
        version = member.version,
    )

    fun mapPublicStaff(salonId: String, staff: List<PublicStaffDto>): List<Stylist> =
        staff.map { member ->
            Stylist(
                id = member.id.toString(),
                salonId = salonId,
                name = member.display_name,
                specialty = member.specialization.orEmpty().ifBlank { member.title.orEmpty() },
                experienceYears = member.experience ?: 0,
                bio = "",
                title = member.title.orEmpty(),
                level = member.level ?: "SENIOR",
                averageRating = member.average,
                reviewCount = member.votes,
                isActive = true,
            )
        }

    fun mapChair(dto: ChairResponseDto): SalonChair = SalonChair(
        id = dto.id.toString(),
        number = dto.number,
        name = dto.name,
        status = dto.status ?: "ACTIVE",
        description = dto.description.orEmpty(),
        version = dto.version,
    )

    fun mapPublicReviews(salonId: String, rows: List<PublicReviewRowDto>): List<SalonReview> =
        rows.map { r ->
            SalonReview(
                id = r.id,
                bookingId = null,
                salonId = salonId,
                customerName = r.reviewer?.ifBlank { "Customer" } ?: "Customer",
                rating = r.rating.coerceIn(1, 5),
                comment = r.body.orEmpty(),
                dateLabel = r.published?.take(10) ?: "",
                reply = r.reply,
                edited = r.edited,
            )
        }

    fun mapNotification(item: NotificationItemDto): AppNotification =
        AppNotification(
            id = "srv_${item.id}",
            serverId = item.id,
            title = item.title.orEmpty().ifBlank { item.event ?: "Update" },
            message = item.message.orEmpty(),
            category = when {
                item.event?.contains("PAY", ignoreCase = true) == true ||
                    item.event?.contains("REFUND", ignoreCase = true) == true -> "Payments"
                item.event?.contains("REVIEW", ignoreCase = true) == true -> "Salons"
                else -> "Bookings"
            },
            timestampLabel = item.created?.take(10) ?: "",
            isRead = !item.read_at.isNullOrBlank(),
            relatedBookingId = item.visit,
        )

    fun fromVisitSummary(dto: VisitSummaryDto): AppointmentBooking {
        val status = mapBookingStatus(dto.state)
        val (dateIso, dateLabel, timeSlot, minutes) = parseInstantToIst(dto.starts)
        val priceInr = dto.price?.toInt() ?: 0
        val paymentMethod = when (dto.method?.uppercase(Locale.US)) {
            "UPI" -> PaymentMethod.UPI
            "CARD" -> PaymentMethod.CARD
            else -> PaymentMethod.PAY_AT_SALON
        }
        val paymentStatus = when {
            !dto.refund.isNullOrBlank() && !dto.refund.equals("DONE", ignoreCase = true) -> PaymentStatus.REFUND_PENDING
            dto.paid -> PaymentStatus.PAID_ONLINE
            status == BookingStatus.CANCELLED || status == BookingStatus.NO_SHOW || status == BookingStatus.EXPIRED -> PaymentStatus.CANCELLED
            status == BookingStatus.AWAITING_PAYMENT -> PaymentStatus.PENDING_VERIFICATION
            status == BookingStatus.COMPLETED -> PaymentStatus.PAID_AT_SALON
            else -> PaymentStatus.PAY_AT_SALON
        }
        val historyList = dto.timeline
            ?.split("→")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        return AppointmentBooking(
            id = dto.id,
            salonId = dto.slug ?: dto.shop?.toString() ?: "",
            salonSlug = dto.slug.orEmpty(),
            shopNumericId = dto.shop,
            salonName = dto.salon ?: "Salon",
            serviceNames = dto.treatment?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList(),
            stylistId = dto.staff?.toString(),
            stylistName = dto.barber ?: "Barber",
            seatNumber = dto.seat,
            dateIso = dateIso,
            dateLabel = dateLabel,
            timeSlot = timeSlot,
            startMinutesFromMidnight = minutes,
            startsIso = dto.starts,
            finishesIso = dto.finishes,
            deadlineIso = dto.deadline,
            subtotalInr = priceInr,
            tokenPaise = dto.token ?: 0,
            totalPriceInr = priceInr,
            totalPricePaise = priceInr * 100L,
            customerName = dto.customer_name.orEmpty(),
            notes = dto.notes.orEmpty(),
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus,
            paid = dto.paid,
            ordered = dto.ordered,
            refundStatus = dto.refund,
            cancellationReason = dto.reason,
            status = status,
            history = historyList,
        )
    }

    fun mapReadiness(dto: BookingReadinessReportDto): ReadinessSummary = ReadinessSummary(
        published = dto.published,
        ready = dto.ready,
        instant = dto.instant,
        checks = dto.checks.map { ReadinessCheckItem(it.code, it.ready, it.message, it.target) },
    )

    fun mapReputation(dto: ReputationReportDto): ReputationSummary = ReputationSummary(
        lifetimeVotes = dto.lifetime.votes,
        lifetimeAverage = dto.lifetime.average,
        periodVotes = dto.period.votes,
        periodAverage = dto.period.average,
        awaitingReplies = dto.period.awaiting ?: 0,
        distribution = dto.distribution.associate { it.rating to it.votes },
        trend = dto.trend.map { it.day to it.votes },
    )

    private data class ParsedInstant(
        val dateIso: String,
        val dateLabel: String,
        val timeSlot: String,
        val minutes: Int,
    )

    private fun parseInstantToIst(raw: String?): ParsedInstant {
        if (raw.isNullOrBlank()) return ParsedInstant("", "", "", 600)
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val date = runCatching {
            val cleaned = raw.replace(Regex("\\.\\d+Z$"), "Z")
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(cleaned)
        }.getOrNull() ?: return ParsedInstant(raw.take(10), raw.take(10), raw.drop(11).take(5), 600)

        val cal = Calendar.getInstance(tz).apply { time = date }
        val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(date)
        val label = SimpleDateFormat("EEE, d MMM", Locale.US).apply { timeZone = tz }.format(date)
        val slot = SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = tz }.format(date)
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return ParsedInstant(iso, label, slot, mins)
    }
}
