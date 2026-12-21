package com.example

import com.example.data.model.BookingStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.SalonStatus
import com.example.data.network.BusinessIntervalDto
import com.example.data.network.DayBusinessHoursDto
import com.example.data.network.GullyGroomNetworkClient
import com.example.data.network.PublicServiceDto
import com.example.data.network.PublicShopDetailResponseDto
import com.example.data.network.PublicShopSummaryResponseDto
import com.example.data.network.PublicStaffDto
import com.example.data.network.ShopAdapters
import com.example.data.network.ShopReputationSummaryDto
import com.example.data.network.VisitSummaryDto
import com.example.viewmodel.GullyGroomViewModel
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GullyGroomProductionUnitTest {

    @Test
    fun validateBaseUrl_acceptsHttpsAndLocalDevHttp_rejectsInsecureLiveHost() {
        assertNull(GullyGroomNetworkClient.validateBaseUrl("https://api.gullygroom.in/api/v1/", allowLocalHttp = true))
        assertNull(GullyGroomNetworkClient.validateBaseUrl("https://api.gullygroom.in", allowLocalHttp = false))
        assertNull(GullyGroomNetworkClient.validateBaseUrl("http://10.0.2.2:8080/api/v1/", allowLocalHttp = true))
        assertNull(GullyGroomNetworkClient.validateBaseUrl("http://localhost:8080/api/v1/", allowLocalHttp = true))
        assertNull(GullyGroomNetworkClient.validateBaseUrl("http://127.0.0.1:8080/api/v1/", allowLocalHttp = true))

        // Release builds reject HTTP even on localhost/emulator
        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("http://10.0.2.2:8080/api/v1/", allowLocalHttp = false))
        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("http://localhost:8080/api/v1/", allowLocalHttp = false))

        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("http://api.gullygroom.in/api/v1/", allowLocalHttp = true))
        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("   ", allowLocalHttp = true))
        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("not-a-url", allowLocalHttp = true))
        assertNotNull(GullyGroomNetworkClient.validateBaseUrl("ftp://api.gullygroom.in/api/v1/", allowLocalHttp = true))
    }

    @Test
    fun parseError_classifiesTimeoutOfflineAndTlsFailures() {
        val client = GullyGroomNetworkClient("https://api.gullygroom.in/api/v1/")
        assertTrue(client.parseError(SocketTimeoutException("timeout")).contains("too long", ignoreCase = true))
        assertTrue(client.parseError(UnknownHostException("offline")).contains("offline", ignoreCase = true))
        assertTrue(client.parseError(SSLHandshakeException("bad cert")).contains("HTTPS", ignoreCase = true))
    }

    @Test
    fun normalizeBaseUrl_appendsApiPrefixAndTrailingSlash() {
        assertEquals(
            "https://api.gullygroom.in/api/v1/",
            GullyGroomNetworkClient.normalizeBaseUrl("https://api.gullygroom.in"),
        )
        assertEquals(
            "https://api.gullygroom.in/api/v1/",
            GullyGroomNetworkClient.normalizeBaseUrl("https://api.gullygroom.in/api/v1"),
        )
    }

    @Test
    fun shopAdapters_mapsPublicSummaryDetailServicesAndStaff() {
        val summary = PublicShopSummaryResponseDto(
            publicId = "uuid-1",
            slug = "studio-one",
            name = "Studio One",
            shopType = "UNISEX",
            locality = "Civil Lines",
            city = "Jabalpur",
            reputation = ShopReputationSummaryDto(votes = 12, mean = 4.6),
        )
        val base = ShopAdapters.fromPublicSummary(summary)
        assertEquals("Studio One", base.name)
        assertEquals(4.6, base.ratingAverage!!, 0.001)
        assertEquals(12L, base.reviewCount)
        assertTrue(base.isFeatured)

        val detail = PublicShopDetailResponseDto(
            publicId = "uuid-1",
            slug = "studio-one",
            name = "Studio One",
            shopType = "UNISEX",
            contactMobile = "+919999999999",
        )
        val services = listOf(
            PublicServiceDto(
                id = 7L,
                name = "Haircut",
                category = "HAIR",
                price = 300.0,
                duration = 35,
                buffer = 10,
                featured = true,
                has_image = false,
            ),
        )
        val enriched = ShopAdapters.enrichWithPublicDetail(base, detail, services)
        assertEquals(1, enriched.services.size)
        assertEquals(300, enriched.services[0].priceInr)
        assertEquals(35, enriched.services[0].durationMinutes)
        assertEquals(10, enriched.services[0].bufferMinutes)
        assertEquals("HAIR", enriched.services[0].categoryId)

        val staff = ShopAdapters.mapPublicStaff(
            salonId = base.id,
            staff = listOf(
                PublicStaffDto(
                    id = 3L,
                    display_name = "Kabir",
                    title = "Lead Barber",
                    experience = 6,
                    level = "SENIOR",
                    specialization = "Fades",
                    average = 4.8,
                    votes = 9,
                ),
            ),
        )
        assertEquals(1, staff.size)
        assertEquals("Kabir", staff[0].name)
        assertEquals("Fades", staff[0].specialty)
        assertEquals(6, staff[0].experienceYears)
        assertEquals(4.8, staff[0].averageRating!!, 0.001)
    }

    @Test
    fun shopAdapters_mapsVisitSummaryAndStatuses() {
        assertEquals(BookingStatus.AWAITING_PAYMENT, ShopAdapters.mapBookingStatus("PAY"))
        assertEquals(BookingStatus.AWAITING_APPROVAL, ShopAdapters.mapBookingStatus("REQUESTED"))
        assertEquals(BookingStatus.COMPLETED, ShopAdapters.mapBookingStatus("DONE"))
        assertEquals(BookingStatus.EXPIRED, ShopAdapters.mapBookingStatus("EXPIRED"))
        assertEquals(SalonStatus.ACTIVE, ShopAdapters.mapShopStatus("active"))

        val booking = ShopAdapters.fromVisitSummary(
            VisitSummaryDto(
                id = "visit-123",
                slug = "studio-one",
                shop = 10L,
                salon = "Studio One",
                barber = "Kabir",
                treatment = "Haircut, Beard",
                seat = 2,
                price = 500.0,
                token = 500,
                starts = "2026-12-21T05:30:00Z",
                state = "DONE",
                paid = true,
                timeline = "10:00 REQUESTED → 11:00 DONE",
            ),
        )
        assertEquals(BookingStatus.COMPLETED, booking.status)
        assertEquals(PaymentStatus.PAID_ONLINE, booking.paymentStatus)
        assertEquals(2, booking.seatNumber)
        assertEquals(listOf("Haircut", "Beard"), booking.serviceNames)
        assertEquals(2, booking.history.size)
        assertEquals("11:00 AM", booking.timeSlot)
    }

    @Test
    fun shopAdapters_mapsWeeklyHours() {
        val hours = listOf(
            DayBusinessHoursDto(dayOfWeek = 2, closed = true, intervals = emptyList()),
            DayBusinessHoursDto(dayOfWeek = 1, closed = false, intervals = listOf(BusinessIntervalDto("09:30", "20:00"))),
        )
        val mapped = ShopAdapters.mapWeeklyHours(hours)
        assertEquals(2, mapped.size)
        assertEquals("Monday", mapped[0].dayName)
        assertEquals("9:30 AM – 8 PM", mapped[0].hours)
        assertTrue(mapped[1].isClosed)
    }

    @Test
    fun parseTimeSlotMinutes_handlesAmPmAndNoonMidnight() {
        assertEquals(0, GullyGroomViewModel.parseTimeSlotMinutes("12:00 AM"))
        assertEquals(9 * 60 + 30, GullyGroomViewModel.parseTimeSlotMinutes("09:30 AM"))
        assertEquals(12 * 60, GullyGroomViewModel.parseTimeSlotMinutes("12:00 PM"))
        assertEquals(18 * 60 + 45, GullyGroomViewModel.parseTimeSlotMinutes("6:45 PM"))
    }
}
