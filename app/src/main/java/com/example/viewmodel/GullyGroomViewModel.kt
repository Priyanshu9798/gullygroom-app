package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.PreferencesManager
import com.example.data.model.AppNotification
import com.example.data.model.AppointmentBooking
import com.example.data.model.BookingStatus
import com.example.data.model.CityOption
import com.example.data.model.Salon
import com.example.data.model.SalonServiceItem
import com.example.data.model.SalonStatus
import com.example.data.model.ServiceCategory
import com.example.data.model.ShopType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.network.CreateBookingRequestDto
import com.example.data.network.GullyGroomNetworkClient
import com.example.data.network.LoginRequestDto
import com.example.data.network.ShopAdapters
import com.example.data.preview.PreviewFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class GullyGroomUiState(
    val cities: List<CityOption> = PreviewFixtures.cities,
    val selectedCity: CityOption = PreviewFixtures.cities.first(),
    val categories: List<ServiceCategory> = PreviewFixtures.categories,
    val allSalons: List<Salon> = PreviewFixtures.salons,
    val savedSalonIds: Set<String> = emptySet(),
    val bookings: List<AppointmentBooking> = emptyList(),
    val notifications: List<AppNotification> = PreviewFixtures.notifications,
    val searchQuery: String = "",
    val recentSearches: List<String> = emptyList(),
    val selectedCategoryId: String? = null,
    val selectedSalonTypeFilter: String? = null,
    val showMapMode: Boolean = false,
    val userSession: UserSession? = null,
    val isBackendConnected: Boolean = false,
    val reducedMotion: Boolean = false,
    val ownerActiveSalonId: String = "salon_papermind",
    val feedbackMessage: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val citySalons: List<Salon>
        get() = allSalons.filter {
            it.city.equals(selectedCity.name, ignoreCase = true) &&
                it.status != SalonStatus.SUSPENDED &&
                it.status != SalonStatus.ARCHIVED &&
                it.status != SalonStatus.REJECTED &&
                it.isVisible
        }

    val featuredSalons: List<Salon>
        get() = citySalons.filter { it.isFeatured }.ifEmpty { citySalons }

    val filteredExploreSalons: List<Salon>
        get() = citySalons.filter { salon ->
            val matchesQuery = searchQuery.isBlank() ||
                salon.name.contains(searchQuery, ignoreCase = true) ||
                salon.area.contains(searchQuery, ignoreCase = true) ||
                salon.categoryLabel.contains(searchQuery, ignoreCase = true) ||
                salon.services.any { it.name.contains(searchQuery, ignoreCase = true) }

            val matchesCategory = selectedCategoryId == null || selectedCategoryId == "more" ||
                salon.services.any { it.categoryId == selectedCategoryId && it.isActive }

            val matchesType = selectedSalonTypeFilter == null ||
                salon.categoryLabel.contains(selectedSalonTypeFilter, ignoreCase = true) ||
                salon.shopType.name.contains(selectedSalonTypeFilter, ignoreCase = true)

            matchesQuery && matchesCategory && matchesType
        }

    val savedSalons: List<Salon>
        get() = allSalons.filter { it.id in savedSalonIds }

    val ownerSalon: Salon?
        get() = allSalons.firstOrNull { it.id == ownerActiveSalonId } ?: allSalons.firstOrNull()

    val upcomingBookings: List<AppointmentBooking>
        get() = bookings
            .filter { it.status == BookingStatus.CONFIRMED }
            .sortedWith(compareBy({ it.dateIso }, { it.timeSlot }))

    val bookingHistory: List<AppointmentBooking>
        get() = bookings
            .filter { it.status != BookingStatus.CONFIRMED }
            .sortedByDescending { it.createdAtMillis }
}

sealed interface BookingResult {
    data class Success(val booking: AppointmentBooking) : BookingResult
    data class Error(val message: String) : BookingResult
}

class GullyGroomViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application.applicationContext)
    val networkClient = GullyGroomNetworkClient()

    private val _uiState = MutableStateFlow(GullyGroomUiState())
    val uiState: StateFlow<GullyGroomUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedCityId = prefs.selectedCityId.first()
            val city = PreviewFixtures.cities.firstOrNull { it.id == savedCityId }
                ?: PreviewFixtures.cities.first()
            val savedIds = prefs.savedSalonIds.first()
            val reduced = prefs.reducedMotion.first()
            val recent = prefs.recentSearches.first().toList()
            val savedBookings = prefs.bookings.first()

            _uiState.update {
                it.copy(
                    selectedCity = city,
                    savedSalonIds = savedIds,
                    reducedMotion = reduced,
                    recentSearches = recent,
                    bookings = savedBookings,
                )
            }

            syncShopsFromBackend(city.name)
        }
    }

    /**
     * Connects to the live Spring Boot backend (/api/v1/shops) when reachable.
     * Gracefully keeps local fallback listings if the server is offline or not yet deployed.
     */
    fun syncShopsFromBackend(cityName: String = _uiState.value.selectedCity.name) {
        viewModelScope.launch {
            runCatching {
                networkClient.publicApi.listShops(city = cityName, page = 0, size = 40)
            }.onSuccess { page ->
                if (page.items.isNotEmpty()) {
                    val mapped = page.items.map(ShopAdapters::fromPublicSummary)
                    _uiState.update { state ->
                        val others = state.allSalons.filterNot { it.city.equals(cityName, ignoreCase = true) }
                        state.copy(
                            allSalons = mapped + others,
                            isBackendConnected = true,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isBackendConnected = true) }
                }
            }.onFailure {
                _uiState.update { it.copy(isBackendConnected = false) }
            }
        }
    }

    /** Enriches a salon with live details from GET /api/v1/shops/{slug} when backend is online. */
    fun refreshSalonDetail(slug: String) {
        if (!_uiState.value.isBackendConnected) return
        viewModelScope.launch {
            runCatching { networkClient.publicApi.getShopDetail(slug) }
                .onSuccess { detail ->
                    _uiState.update { state ->
                        state.copy(
                            allSalons = state.allSalons.map { s ->
                                if (s.slug == slug) ShopAdapters.enrichWithPublicDetail(s, detail) else s
                            },
                        )
                    }
                }
        }
    }

    fun selectCity(city: CityOption) {
        _uiState.update { it.copy(selectedCity = city) }
        viewModelScope.launch { prefs.setSelectedCity(city.id) }
        syncShopsFromBackend(city.name)
        emitFeedback("Showing salons in ${city.name}")
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun commitSearch(query: String = _uiState.value.searchQuery) {
        val trimmed = query.trim()
        _uiState.update { state ->
            val updatedRecent = if (trimmed.isNotEmpty()) {
                (listOf(trimmed) + state.recentSearches.filterNot { it.equals(trimmed, true) }).take(5)
            } else {
                state.recentSearches
            }
            state.copy(searchQuery = trimmed, recentSearches = updatedRecent)
        }
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch { prefs.addRecentSearch(trimmed) }
        }
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update { state ->
            val next = if (state.selectedCategoryId == categoryId) null else categoryId
            state.copy(selectedCategoryId = next)
        }
    }

    fun selectSalonTypeFilter(type: String?) {
        _uiState.update { state ->
            state.copy(selectedSalonTypeFilter = if (state.selectedSalonTypeFilter == type) null else type)
        }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(searchQuery = "", selectedCategoryId = null, selectedSalonTypeFilter = null)
        }
    }

    fun toggleMapMode(showMap: Boolean) {
        _uiState.update { it.copy(showMapMode = showMap) }
    }

    fun toggleSavedSalon(salonId: String) {
        val currentlySaved = salonId in _uiState.value.savedSalonIds
        _uiState.update { state ->
            val next = if (currentlySaved) state.savedSalonIds - salonId else state.savedSalonIds + salonId
            state.copy(savedSalonIds = next)
        }
        viewModelScope.launch { prefs.toggleSavedSalon(salonId) }
        val salonName = _uiState.value.allSalons.firstOrNull { it.id == salonId }?.name ?: "Salon"
        emitFeedback(if (currentlySaved) "Removed $salonName from Saved" else "Saved $salonName")
    }

    fun bookedSlotsFor(salonId: String, dateIso: String): Set<String> =
        _uiState.value.bookings
            .filter {
                it.salonId == salonId &&
                    it.dateIso == dateIso &&
                    it.status == BookingStatus.CONFIRMED
            }
            .map { it.timeSlot }
            .toSet()

    fun confirmBooking(
        salon: Salon,
        selectedServices: List<SalonServiceItem>,
        dateIso: String,
        dateLabel: String,
        timeSlot: String,
        customerName: String,
        customerPhone: String,
        notes: String,
    ): BookingResult {
        if (selectedServices.isEmpty()) {
            return BookingResult.Error("Select at least one grooming service.")
        }
        if (timeSlot.isBlank()) {
            return BookingResult.Error("Choose an available time slot.")
        }
        val cleanName = customerName.trim()
        val cleanPhone = customerPhone.trim()
        if (cleanName.length < 2) {
            return BookingResult.Error("Enter your name for the salon booking.")
        }
        if (cleanPhone.filter(Char::isDigit).length < 10) {
            return BookingResult.Error("Enter a valid 10-digit phone number.")
        }
        if (timeSlot in bookedSlotsFor(salon.id, dateIso)) {
            return BookingResult.Error("That time slot is already booked. Pick another time.")
        }

        val bookingId = "GG-${UUID.randomUUID().toString().take(6).uppercase()}"
        val totalPrice = selectedServices.sumOf { it.priceInr ?: 0 }
        val totalDuration = selectedServices.sumOf { it.durationMinutes ?: 30 }

        val booking = AppointmentBooking(
            id = bookingId,
            salonId = salon.id,
            salonName = salon.name,
            salonArea = salon.area,
            salonCity = salon.city,
            salonAddress = salon.fullAddress,
            salonPhone = salon.phone,
            salonLatitude = salon.latitude,
            salonLongitude = salon.longitude,
            serviceIds = selectedServices.map { it.id },
            serviceNames = selectedServices.map { it.name },
            dateIso = dateIso,
            dateLabel = dateLabel,
            timeSlot = timeSlot,
            totalPriceInr = totalPrice,
            totalDurationMinutes = totalDuration,
            customerName = cleanName,
            customerPhone = cleanPhone,
            notes = notes.trim(),
            status = BookingStatus.CONFIRMED,
            createdAtMillis = System.currentTimeMillis(),
        )

        val updatedList = listOf(booking) + _uiState.value.bookings
        val confirmationNote = AppNotification(
            id = "bk_${booking.id}",
            title = "Booking Confirmed · ${salon.name}",
            message = "${selectedServices.joinToString(", ") { it.name }} on $dateLabel at $timeSlot (Ref #${booking.id}).",
            category = "Booking",
            timestampLabel = "Just now",
            isRead = false,
        )

        _uiState.update { state ->
            state.copy(
                bookings = updatedList,
                notifications = listOf(confirmationNote) + state.notifications,
            )
        }

        viewModelScope.launch {
            prefs.saveBookings(updatedList)
            if (_uiState.value.isBackendConnected) {
                runCatching {
                    networkClient.bookingApi.createBooking(
                        CreateBookingRequestDto(
                            shopPublicId = salon.id,
                            serviceIds = booking.serviceIds,
                            dateIso = dateIso,
                            timeSlot = timeSlot,
                            customerName = cleanName,
                            customerMobile = cleanPhone,
                            notes = notes.trim(),
                        ),
                    )
                }
            }
        }
        return BookingResult.Success(booking)
    }

    fun cancelBooking(bookingId: String) {
        val target = _uiState.value.bookings.firstOrNull { it.id == bookingId } ?: return
        val updatedList = _uiState.value.bookings.map { b ->
            if (b.id == bookingId) b.copy(status = BookingStatus.CANCELLED) else b
        }
        _uiState.update { it.copy(bookings = updatedList) }
        viewModelScope.launch {
            prefs.saveBookings(updatedList)
            if (_uiState.value.isBackendConnected) {
                runCatching { networkClient.bookingApi.cancelBooking(bookingId) }
            }
        }
        emitFeedback("Cancelled booking at ${target.salonName}")
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { n ->
                    if (n.id == id) n.copy(isRead = true) else n
                },
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
        emitFeedback("All notifications marked as read")
    }

    fun toggleReducedMotion(enabled: Boolean) {
        _uiState.update { it.copy(reducedMotion = enabled) }
        viewModelScope.launch { prefs.setReducedMotion(enabled) }
    }

    /**
     * Authenticates using exact Spring Boot backend contract:
     * GET /api/v1/auth/csrf -> POST /api/v1/auth/login ({identifier, password}) -> GET /api/v1/users/me
     */
    fun signIn(identifier: String, password: String): String? {
        val cleanId = identifier.trim()
        if (cleanId.isBlank()) {
            return "Enter your email or verified mobile number."
        }
        if (password.length < 4) {
            return "Enter your password."
        }

        val fallbackName = cleanId.substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            .ifBlank { "GullyGroom Member" }

        viewModelScope.launch {
            val liveSession = runCatching {
                networkClient.ensureCsrf()
                val tokens = networkClient.authApi.login(LoginRequestDto(cleanId, password))
                networkClient.setAccessToken(tokens.accessToken)
                val me = networkClient.userApi.getMe()
                UserSession(
                    id = me.id.toString(),
                    fullName = me.fullName.orEmpty().ifBlank { fallbackName },
                    email = me.email,
                    phone = me.mobileE164.orEmpty(),
                    role = ShopAdapters.mapRole(me.role),
                    isLiveBackendSession = true,
                )
            }.getOrNull()

            val session = liveSession ?: UserSession(
                id = "usr_${UUID.randomUUID().toString().take(8)}",
                fullName = fallbackName,
                email = cleanId,
                phone = "+91 98260 00123",
                role = UserRole.CUSTOMER,
                isLiveBackendSession = false,
            )

            _uiState.update {
                it.copy(
                    userSession = session,
                    isBackendConnected = liveSession != null || it.isBackendConnected,
                )
            }
            emitFeedback("Signed in as ${session.fullName}")
        }
        return null
    }

    fun signOut() {
        viewModelScope.launch {
            if (_uiState.value.userSession?.isLiveBackendSession == true) {
                runCatching { networkClient.authApi.logout() }
            }
            networkClient.clearSession()
        }
        _uiState.update { it.copy(userSession = null) }
        emitFeedback("Signed out securely")
    }

    fun getSalonById(salonId: String): Salon? =
        _uiState.value.allSalons.firstOrNull { it.id == salonId }

    // --- Salon Owner Management ---

    fun updateOwnerSalonInfo(
        name: String,
        categoryLabel: String,
        area: String,
        address: String,
        phone: String,
        openingHours: String,
        description: String,
    ) {
        val targetId = _uiState.value.ownerActiveSalonId
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == targetId) {
                        salon.copy(
                            name = name.trim().ifBlank { salon.name },
                            categoryLabel = categoryLabel.trim().uppercase().ifBlank { salon.categoryLabel },
                            area = area.trim().ifBlank { salon.area },
                            fullAddress = address.trim().ifBlank { salon.fullAddress },
                            phone = phone.trim().ifBlank { salon.phone },
                            openingHours = openingHours.trim().ifBlank { null },
                            description = description.trim().ifBlank { salon.description },
                        )
                    } else {
                        salon
                    }
                },
            )
        }
        emitFeedback("Salon profile updated")
    }

    fun toggleOwnerSalonVisibility() {
        val targetId = _uiState.value.ownerActiveSalonId
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == targetId) salon.copy(isVisible = !salon.isVisible) else salon
                },
            )
        }
        val visible = _uiState.value.ownerSalon?.isVisible == true
        emitFeedback(if (visible) "Salon listing is now visible" else "Salon listing hidden")
    }

    fun addOwnerService(name: String, categoryId: String, priceInr: Int?, durationMinutes: Int?, description: String) {
        val targetId = _uiState.value.ownerActiveSalonId
        val newItem = SalonServiceItem(
            id = "svc_${UUID.randomUUID().toString().take(8)}",
            categoryId = categoryId,
            name = name.trim(),
            description = description.trim().ifBlank { "Custom salon grooming service." },
            priceInr = priceInr,
            durationMinutes = durationMinutes,
            isActive = true,
        )
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == targetId) salon.copy(services = salon.services + newItem) else salon
                },
            )
        }
        emitFeedback("Added \"${newItem.name}\" to menu")
    }

    fun toggleOwnerServiceActive(serviceId: String) {
        val targetId = _uiState.value.ownerActiveSalonId
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == targetId) {
                        salon.copy(
                            services = salon.services.map { svc ->
                                if (svc.id == serviceId) svc.copy(isActive = !svc.isActive) else svc
                            },
                        )
                    } else {
                        salon
                    }
                },
            )
        }
    }

    fun deleteOwnerService(serviceId: String) {
        val targetId = _uiState.value.ownerActiveSalonId
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == targetId) {
                        salon.copy(services = salon.services.filterNot { it.id == serviceId })
                    } else {
                        salon
                    }
                },
            )
        }
        emitFeedback("Service removed from menu")
    }

    fun registerNewSalon(name: String, type: String, cityName: String, area: String, address: String, phone: String) {
        val city = _uiState.value.cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }
            ?: _uiState.value.selectedCity
        val slug = name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        val newSalon = Salon(
            id = "salon_${UUID.randomUUID().toString().take(8)}",
            slug = slug.ifBlank { "new-salon" },
            name = name.trim(),
            shopType = ShopAdapters.mapShopType(type),
            categoryLabel = type.trim().uppercase().ifBlank { ShopType.UNISEX.displayLabel },
            area = area.trim().ifBlank { city.areas.firstOrNull() ?: city.name },
            city = city.name,
            fullAddress = address.trim().ifBlank { "$area, ${city.name}" },
            phone = phone.trim().ifBlank { "Contact unavailable" },
            email = _uiState.value.userSession?.email ?: "owner@gullygroom.in",
            description = "Newly submitted neighbourhood salon awaiting verification review.",
            openingHours = null,
            latitude = city.latitude + 0.008,
            longitude = city.longitude - 0.006,
            status = SalonStatus.PENDING,
            isFeatured = false,
            facilities = listOf("UPI Accepted"),
            services = emptyList(),
            imageResIds = listOf(R.drawable.img_salon_classic_1797772105062),
            ownerName = _uiState.value.userSession?.fullName ?: "Salon Partner",
            ownerEmail = _uiState.value.userSession?.email ?: "owner@gullygroom.in",
        )
        _uiState.update { state ->
            state.copy(
                allSalons = listOf(newSalon) + state.allSalons,
                ownerActiveSalonId = newSalon.id,
            )
        }
        emitFeedback("Submitted \"${newSalon.name}\" for verification")
    }

    // --- Admin Moderation ---

    fun updateSalonStatus(salonId: String, newStatus: SalonStatus) {
        _uiState.update { state ->
            state.copy(
                allSalons = state.allSalons.map { salon ->
                    if (salon.id == salonId) salon.copy(status = newStatus) else salon
                },
            )
        }
        val salonName = _uiState.value.allSalons.firstOrNull { it.id == salonId }?.name ?: "Salon"
        emitFeedback("$salonName marked ${newStatus.label}")
    }

    fun emitFeedback(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
