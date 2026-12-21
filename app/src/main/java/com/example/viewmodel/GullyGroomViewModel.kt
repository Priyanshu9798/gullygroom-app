package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.local.PreferencesManager
import com.example.data.model.AppNotification
import com.example.data.model.AppointmentBooking
import com.example.data.model.BackendCategories
import com.example.data.model.BookingStatus
import com.example.data.model.CityOption
import com.example.data.model.PaymentMethod
import com.example.data.model.ReadinessSummary
import com.example.data.model.ReminderChannel
import com.example.data.model.ReputationSummary
import com.example.data.model.Salon
import com.example.data.model.SalonChair
import com.example.data.model.SalonPolicy
import com.example.data.model.SalonReview
import com.example.data.model.SalonServiceItem
import com.example.data.model.SalonStatus
import com.example.data.model.ServiceCategory
import com.example.data.model.Stylist
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.network.ChairRequestDto
import com.example.data.network.CreateShopRequestDto
import com.example.data.network.GullyGroomNetworkClient
import com.example.data.network.HoldVisitRequestDto
import com.example.data.network.PolicyRequestDto
import com.example.data.network.ServiceItemRequestDto
import com.example.data.network.SessionResponseDto
import com.example.data.network.ShopAdapters
import com.example.data.network.StaffProfileRequestDto
import com.example.data.network.UpdateShopRequestDto
import com.example.data.network.VisitDecisionDto
import com.example.data.network.VisitPickDto
import com.example.data.network.VisitQuoteDto
import com.example.data.network.VisitSlotSearchDto
import com.example.data.repository.ApiResult
import com.example.data.repository.GullyGroomRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

data class GullyGroomUiState(
    val cities: List<CityOption> = listOf(ALL_CITIES),
    val selectedCity: CityOption = ALL_CITIES,
    val categories: List<ServiceCategory> = BackendCategories.all,
    val allSalons: List<Salon> = emptyList(),
    val ownerSalons: List<Salon> = emptyList(),
    val adminSalons: List<Salon> = emptyList(),
    val ownerChairs: List<SalonChair> = emptyList(),
    val ownerReadiness: ReadinessSummary? = null,
    val ownerReputation: ReputationSummary? = null,
    val stylists: List<Stylist> = emptyList(),
    val reviews: List<SalonReview> = emptyList(),
    val savedSalonIds: Set<String> = emptySet(),
    val bookings: List<AppointmentBooking> = emptyList(),
    val ownerBookingsList: List<AppointmentBooking> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val remindersEnabled: Boolean = true,
    val reviewOptIn: Boolean = false,
    val rebookOptIn: Boolean = false,
    val activeSessions: List<SessionResponseDto> = emptyList(),
    val isLoadingInitial: Boolean = true,
    val isLoadingShops: Boolean = false,
    val shopsError: String? = null,
    val isLoadingDetail: Boolean = false,
    val isLoadingVisits: Boolean = false,
    val visitsError: String? = null,
    val notificationsError: String? = null,
    val isLoadingOwner: Boolean = false,
    val ownerError: String? = null,
    val isLoadingAdmin: Boolean = false,
    val adminError: String? = null,
    val isAuthenticating: Boolean = false,
    val searchQuery: String = "",
    val recentSearches: List<String> = emptyList(),
    val selectedCategoryId: String? = null,
    val selectedSalonTypeFilter: String? = null,
    val topRatedOnly: Boolean = false,
    val userSession: UserSession? = null,
    val serverBaseUrl: String = BuildConfig.BASE_URL,
    val isBackendConnected: Boolean = false,
    val isCheckingBackend: Boolean = false,
    val backendStatusText: String = "Checking server…",
    val backendSchemaVersion: String? = null,
    val reducedMotion: Boolean = false,
    val ownerActiveSalonId: String? = null,
    val feedbackMessage: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val citySalons: List<Salon>
        get() = allSalons.filter {
            (selectedCity.id.isEmpty() || it.city.equals(selectedCity.name, ignoreCase = true)) &&
                it.status == SalonStatus.ACTIVE &&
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

            val matchesCategory = selectedCategoryId == null ||
                salon.services.isEmpty() ||
                salon.services.any { it.categoryId.equals(selectedCategoryId, ignoreCase = true) }

            val matchesType = selectedSalonTypeFilter == null ||
                salon.categoryLabel.contains(selectedSalonTypeFilter, ignoreCase = true) ||
                salon.shopType.name.contains(selectedSalonTypeFilter, ignoreCase = true)

            val matchesTopRated = !topRatedOnly || (averageRatingForSalon(salon.id) ?: 0.0) >= 4.0

            matchesQuery && matchesCategory && matchesType && matchesTopRated
        }

    val savedSalons: List<Salon>
        get() = allSalons.filter { it.slug in savedSalonIds || it.id in savedSalonIds }

    val ownerSalon: Salon?
        get() = ownerSalons.firstOrNull { it.id == ownerActiveSalonId } ?: ownerSalons.firstOrNull()

    val upcomingBookings: List<AppointmentBooking>
        get() = bookings
            .filter { it.isActive }
            .sortedWith(compareBy({ it.dateIso }, { it.startMinutesFromMidnight }))

    val bookingHistory: List<AppointmentBooking>
        get() = bookings
            .filter { !it.isActive }
            .sortedByDescending { it.startsIso ?: it.dateIso }

    fun stylistsForSalon(salonId: String, includeInactive: Boolean = false): List<Stylist> =
        stylists.filter { it.salonId == salonId && (includeInactive || it.isActive) }

    fun reviewsForSalon(salonId: String): List<SalonReview> =
        reviews.filter { it.salonId == salonId && !it.isHidden }

    fun averageRatingForSalon(salonId: String): Double? {
        val list = reviewsForSalon(salonId)
        if (list.isNotEmpty()) return list.map { it.rating }.average()
        return allSalons.firstOrNull { it.id == salonId }?.ratingAverage
    }

    fun ownerBookings(): List<AppointmentBooking> = ownerBookingsList

    companion object {
        val ALL_CITIES = CityOption(id = "", name = "All cities")
    }
}

sealed interface BookingResult {
    data class Success(val bookingId: String, val instant: Boolean) : BookingResult
    data class Error(val message: String) : BookingResult
}

sealed interface AuthResult {
    data class Success(val session: UserSession) : AuthResult
    data class VerificationRequired(val email: String, val message: String) : AuthResult
    data class Error(val message: String) : AuthResult
}

class GullyGroomViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application.applicationContext)

    private fun buildClient(baseUrl: String): GullyGroomNetworkClient = GullyGroomNetworkClient(
        rawBaseUrl = baseUrl,
        onAccessTokenChanged = { token -> viewModelScope.launch { prefs.saveAccessToken(token) } },
        onRefreshCookieChanged = { cookie -> viewModelScope.launch { prefs.saveRefreshCookie(cookie) } },
        onSessionCleared = { viewModelScope.launch { prefs.clearAuthTokens() } },
    )

    @Volatile
    var networkClient = buildClient(BuildConfig.BASE_URL)
        private set

    private val repository = GullyGroomRepository(networkClient).also { repo ->
        repo.onSessionExpired = { handleSessionExpired() }
    }

    private val _uiState = MutableStateFlow(GullyGroomUiState())
    val uiState: StateFlow<GullyGroomUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedCity = prefs.selectedCity.first()
            val reduced = prefs.reducedMotion.first()
            val recent = prefs.recentSearches.first().toList()
            val storedUrl = prefs.apiBaseUrl.first()?.takeIf { GullyGroomNetworkClient.validateBaseUrl(it) == null }
            val activeUrl = GullyGroomNetworkClient.normalizeBaseUrl(storedUrl ?: BuildConfig.BASE_URL)
            networkClient = buildClient(activeUrl)
            repository.client = networkClient

            val savedAccess = prefs.readAccessToken()
            val savedRefresh = prefs.readRefreshCookie()
            if (!savedAccess.isNullOrBlank() || !savedRefresh.isNullOrBlank()) {
                networkClient.restorePersistedSession(savedAccess, savedRefresh)
            }

            val initialCity = if (savedCity.isBlank()) GullyGroomUiState.ALL_CITIES else CityOption(savedCity, savedCity)

            _uiState.update {
                it.copy(
                    selectedCity = initialCity,
                    reducedMotion = reduced,
                    recentSearches = recent,
                    serverBaseUrl = activeUrl,
                    isLoadingInitial = false,
                )
            }

            checkBackendHealthAndSync(hasStoredAuth = !savedAccess.isNullOrBlank() || !savedRefresh.isNullOrBlank())
        }
    }

    private fun handleSessionExpired() {
        viewModelScope.launch { prefs.clearAuthTokens() }
        _uiState.update {
            it.copy(
                userSession = null,
                bookings = emptyList(),
                ownerBookingsList = emptyList(),
                ownerSalons = emptyList(),
                adminSalons = emptyList(),
                savedSalonIds = emptySet(),
                notifications = emptyList(),
                activeSessions = emptyList(),
                ownerChairs = emptyList(),
                ownerReadiness = null,
                ownerReputation = null,
                feedbackMessage = "Your session expired. Please sign in again.",
            )
        }
    }

    // --- Backend Connection & Health ---

    fun updateServerBaseUrl(rawUrl: String): String? {
        val error = GullyGroomNetworkClient.validateBaseUrl(rawUrl)
        if (error != null) return error
        val normalized = GullyGroomNetworkClient.normalizeBaseUrl(rawUrl)
        networkClient.clearSession()
        networkClient = buildClient(normalized)
        repository.client = networkClient
        _uiState.update {
            it.copy(
                serverBaseUrl = normalized,
                isBackendConnected = false,
                userSession = null,
                allSalons = emptyList(),
                ownerSalons = emptyList(),
                adminSalons = emptyList(),
                bookings = emptyList(),
                ownerBookingsList = emptyList(),
                notifications = emptyList(),
                savedSalonIds = emptySet(),
                stylists = emptyList(),
                reviews = emptyList(),
                activeSessions = emptyList(),
                backendSchemaVersion = null,
                backendStatusText = "Connecting to server…",
                shopsError = null,
                visitsError = null,
                notificationsError = null,
                ownerError = null,
                adminError = null,
            )
        }
        viewModelScope.launch {
            prefs.clearAuthTokens()
            prefs.setApiBaseUrl(normalized)
        }
        checkBackendHealthAndSync()
        return null
    }

    fun retryBackendConnection() {
        checkBackendHealthAndSync()
    }

    private fun checkBackendHealthAndSync(hasStoredAuth: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingBackend = true, shopsError = null) }
            when (val res = repository.getStatus()) {
                is ApiResult.Success -> {
                    val s = res.data
                    val schema = s.schemaVersion?.let { "Schema v$it" }
                    _uiState.update {
                        it.copy(
                            isBackendConnected = true,
                            isCheckingBackend = false,
                            backendSchemaVersion = s.schemaVersion,
                            backendStatusText = listOfNotNull("Connected", s.apiVersion, schema).joinToString(" · "),
                        )
                    }
                    refreshPublicShops()
                    if (hasStoredAuth && _uiState.value.userSession == null) {
                        val meRes = repository.getMe()
                        if (meRes is ApiResult.Success) {
                            _uiState.update { it.copy(userSession = ShopAdapters.mapUserSession(meRes.data)) }
                            syncAuthenticatedData()
                        }
                    } else if (_uiState.value.userSession != null) {
                        syncAuthenticatedData()
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isBackendConnected = false,
                            isCheckingBackend = false,
                            backendStatusText = "Backend unreachable · check Server URL",
                            shopsError = res.message,
                        )
                    }
                }
            }
        }
    }

    // --- Public Discovery (/api/v1/shops) ---

    fun refreshPublicShops() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingShops = true, shopsError = null) }
            val state = _uiState.value
            val cityParam = state.selectedCity.name.takeIf { state.selectedCity.id.isNotEmpty() }
            when (
                val res = repository.listShops(
                    city = cityParam,
                    query = state.searchQuery,
                    topRated = state.topRatedOnly,
                    size = 50,
                )
            ) {
                is ApiResult.Success -> {
                    val salons = res.data.map(ShopAdapters::fromPublicSummary)
                    val discoveredCities = buildList {
                        add(GullyGroomUiState.ALL_CITIES)
                        val unique = (salons.map { it.city } + listOfNotNull(cityParam))
                            .filter { it.isNotBlank() }
                            .distinctBy { it.lowercase(Locale.US) }
                            .sorted()
                        unique.forEach { name ->
                            val areas = salons.filter { it.city.equals(name, true) }
                                .map { it.area }.filter { it.isNotBlank() }.distinct().sorted()
                            add(CityOption(id = name.lowercase(Locale.US), name = name, areas = areas))
                        }
                    }
                    _uiState.update {
                        it.copy(
                            allSalons = salons,
                            cities = discoveredCities,
                            isLoadingShops = false,
                            shopsError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingShops = false, shopsError = res.message)
                    }
                }
            }
        }
    }

    fun refreshSalonDetail(slug: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true) }
            val detailDeferred = async { repository.getShopDetail(slug) }
            val servicesDeferred = async { repository.listShopServices(slug) }
            val staffDeferred = async { repository.listShopStaff(slug) }
            val reviewsDeferred = async { repository.listShopReviews(slug) }

            val detailRes = detailDeferred.await()
            val servicesRes = servicesDeferred.await()
            val staffRes = staffDeferred.await()
            val reviewsRes = reviewsDeferred.await()

            val detail = (detailRes as? ApiResult.Success)?.data
            val services = (servicesRes as? ApiResult.Success)?.data.orEmpty()
            val staff = (staffRes as? ApiResult.Success)?.data.orEmpty()
            val reviews = (reviewsRes as? ApiResult.Success)?.data?.rows.orEmpty()

            _uiState.update { state ->
                val targetSalon = state.allSalons.firstOrNull { it.slug == slug }
                val updatedSalons = if (detail != null && targetSalon != null) {
                    val enriched = ShopAdapters.enrichWithPublicDetail(targetSalon, detail, services)
                    state.allSalons.map { if (it.slug == slug) enriched else it }
                } else state.allSalons

                val salonId = targetSalon?.id ?: slug
                val mappedStaff = ShopAdapters.mapPublicStaff(salonId, staff)
                val mappedReviews = ShopAdapters.mapPublicReviews(salonId, reviews)

                state.copy(
                    allSalons = updatedSalons,
                    stylists = state.stylists.filterNot { it.salonId == salonId } + mappedStaff,
                    reviews = state.reviews.filterNot { it.salonId == salonId } + mappedReviews,
                    isLoadingDetail = false,
                )
            }
        }
    }

    // --- Discovery Filters & Preferences ---

    fun selectCity(city: CityOption) {
        _uiState.update { it.copy(selectedCity = city) }
        viewModelScope.launch { prefs.setSelectedCity(city.name) }
        refreshPublicShops()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun commitSearch(query: String = _uiState.value.searchQuery) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            refreshPublicShops()
            return
        }
        viewModelScope.launch { prefs.addRecentSearch(clean) }
        _uiState.update {
            it.copy(
                searchQuery = clean,
                recentSearches = (listOf(clean) + it.recentSearches.filterNot { s -> s.equals(clean, true) }).take(5),
            )
        }
        refreshPublicShops()
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = if (it.selectedCategoryId == categoryId) null else categoryId) }
    }

    fun selectSalonTypeFilter(type: String?) {
        _uiState.update { it.copy(selectedSalonTypeFilter = if (it.selectedSalonTypeFilter == type) null else type) }
    }

    fun toggleTopRated(enabled: Boolean) {
        _uiState.update { it.copy(topRatedOnly = enabled) }
        refreshPublicShops()
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(searchQuery = "", selectedCategoryId = null, selectedSalonTypeFilter = null, topRatedOnly = false)
        }
        refreshPublicShops()
    }

    fun toggleReducedMotion(enabled: Boolean) {
        _uiState.update { it.copy(reducedMotion = enabled) }
        viewModelScope.launch { prefs.setReducedMotion(enabled) }
    }

    fun getSalonById(idOrSlug: String): Salon? =
        _uiState.value.allSalons.firstOrNull { it.id == idOrSlug || it.slug == idOrSlug }

    // --- Authentication (/api/v1/auth, /api/v1/users) ---

    fun signIn(identifier: String, password: String, onResult: (AuthResult) -> Unit) {
        if (identifier.isBlank() || password.isBlank()) {
            onResult(AuthResult.Error("Enter your email/mobile and password."))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true) }
            when (val res = repository.login(identifier, password)) {
                is ApiResult.Success -> {
                    val session = ShopAdapters.mapUserSession(res.data)
                    _uiState.update { it.copy(userSession = session, isAuthenticating = false) }
                    syncAuthenticatedData()
                    emitFeedback("Signed in as ${session.fullName}")
                    onResult(AuthResult.Success(session))
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false) }
                    onResult(AuthResult.Error(res.message))
                }
            }
        }
    }

    fun registerAccount(
        fullName: String,
        email: String,
        password: String,
        mobile: String,
        role: UserRole,
        onResult: (AuthResult) -> Unit,
    ) {
        if (fullName.isBlank() || email.isBlank() || password.length < 12) {
            onResult(AuthResult.Error("Enter name, email, and a password of at least 12 characters."))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true) }
            val apiRole = if (role == UserRole.OWNER) "OWNER" else "CUSTOMER"
            when (val res = repository.register(fullName, email, password, mobile, apiRole)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isAuthenticating = false) }
                    onResult(AuthResult.VerificationRequired(res.data.email, res.data.message))
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false) }
                    onResult(AuthResult.Error(res.message))
                }
            }
        }
    }

    fun verifyEmailOtp(email: String, otp: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.verifyEmail(email, otp)) {
                is ApiResult.Success -> {
                    emitFeedback(res.data)
                    onResult(null)
                }
                is ApiResult.Error -> onResult(res.message)
            }
        }
    }

    fun resendEmailOtp(email: String) {
        viewModelScope.launch {
            when (val res = repository.resendEmailOtp(email)) {
                is ApiResult.Success -> emitFeedback(res.data)
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    userSession = null,
                    bookings = emptyList(),
                    ownerBookingsList = emptyList(),
                    ownerSalons = emptyList(),
                    adminSalons = emptyList(),
                    savedSalonIds = emptySet(),
                    notifications = emptyList(),
                    activeSessions = emptyList(),
                    ownerChairs = emptyList(),
                    ownerReadiness = null,
                    ownerReputation = null,
                )
            }
            emitFeedback("Signed out")
        }
    }

    fun updateUserProfile(fullName: String, channel: ReminderChannel, leadMinutes: Int) {
        if (_uiState.value.userSession == null) return
        viewModelScope.launch {
            when (val res = repository.updateMe(fullName, channel.name, leadMinutes)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(userSession = ShopAdapters.mapUserSession(res.data)) }
                    emitFeedback("Account preferences saved")
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun refreshSessions() {
        viewModelScope.launch {
            when (val res = repository.getSessions()) {
                is ApiResult.Success -> _uiState.update { it.copy(activeSessions = res.data) }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun revokeSession(sessionId: String) {
        viewModelScope.launch {
            when (val res = repository.revokeSession(sessionId)) {
                is ApiResult.Success -> refreshSessions()
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    // --- Authenticated Sync ---

    private fun syncAuthenticatedData() {
        refreshVisits()
        refreshNotifications()
        refreshFavourites()
        val role = _uiState.value.userSession?.role
        if (role == UserRole.OWNER) refreshOwnerWorkspace()
        if (role == UserRole.ADMIN) refreshAdminShops()
    }

    fun refreshVisits() {
        if (_uiState.value.userSession == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingVisits = true, visitsError = null) }
            when (val res = repository.listVisits(owner = false)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            bookings = res.data.rows.map(ShopAdapters::fromVisitSummary),
                            isLoadingVisits = false,
                            visitsError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingVisits = false, visitsError = res.message) }
                    emitFeedback(res.message)
                }
            }
        }
    }

    fun refreshFavourites() {
        if (_uiState.value.userSession == null) return
        viewModelScope.launch {
            val res = repository.listFavourites()
            if (res is ApiResult.Success) {
                val slugs = res.data.rows.filter { it.staff == null }.map { it.slug }.toSet()
                _uiState.update { it.copy(savedSalonIds = slugs) }
            }
        }
    }

    fun toggleSavedSalon(salonIdOrSlug: String) {
        val session = _uiState.value.userSession
        if (session == null) {
            emitFeedback("Sign in to save favourite salons")
            return
        }
        val salon = getSalonById(salonIdOrSlug)
        val slug = salon?.slug ?: salonIdOrSlug
        val currentlySaved = slug in _uiState.value.savedSalonIds
        viewModelScope.launch {
            val res = if (currentlySaved) repository.removeFavourite(slug) else repository.saveFavourite(slug)
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        val updated = if (res.data.saved) it.savedSalonIds + slug else it.savedSalonIds - slug
                        it.copy(savedSalonIds = updated)
                    }
                    emitFeedback(if (res.data.saved) "Saved to favourites" else "Removed from favourites")
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    // --- Notifications ---

    fun refreshNotifications() {
        if (_uiState.value.userSession == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(notificationsError = null) }
            when (val res = repository.listNotifications()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            notifications = res.data.rows.map(ShopAdapters::mapNotification),
                            remindersEnabled = res.data.reminders,
                            reviewOptIn = res.data.optional?.review ?: false,
                            rebookOptIn = res.data.optional?.rebook ?: false,
                            notificationsError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(notificationsError = res.message) }
                }
            }
        }
    }

    fun markNotificationRead(id: String) {
        val serverId = id.removePrefix("srv_").toLongOrNull() ?: return
        viewModelScope.launch {
            if (repository.markNotificationRead(serverId) is ApiResult.Success) {
                _uiState.update { state ->
                    state.copy(notifications = state.notifications.map { if (it.id == id) it.copy(isRead = true) else it })
                }
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            when (val res = repository.markAllNotificationsRead()) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
                    }
                    emitFeedback("All notifications marked as read")
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            when (val res = repository.setRemindersEnabled(enabled)) {
                is ApiResult.Success -> _uiState.update { it.copy(remindersEnabled = enabled) }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    // --- Booking Flow (Real /api/v1/visits/options, /slots, /quote, POST /visits) ---

    suspend fun fetchBookingShopId(slug: String): Pair<Long?, Boolean> {
        val opts = repository.getBookingOptions(slug)
        if (opts is ApiResult.Success) {
            val first = opts.data.offers.firstOrNull()
            val shopId = first?.shop
            val instant = first?.instant ?: false
            return shopId to instant
        }
        return null to false
    }

    suspend fun searchLiveSlots(
        shopId: Long,
        serviceIds: List<Long>,
        staffId: Long?,
        dateIso: String,
    ): ApiResult<List<VisitQuoteDto>> {
        val mode = if (staffId != null) "SPECIFIC" else "AUTO"
        val pick = VisitPickDto(
            shop = shopId,
            staff = staffId ?: 0L,
            chair = 0L,
            services = serviceIds,
            mode = mode,
        )
        return repository.searchSlots(VisitSlotSearchDto(pick = pick, date = dateIso))
    }

    suspend fun confirmLiveBooking(
        quote: VisitQuoteDto,
        instant: Boolean,
        notes: String,
    ): BookingResult {
        if (_uiState.value.userSession == null) {
            return BookingResult.Error("Please sign in to confirm your booking.")
        }
        val req = HoldVisitRequestDto(
            id = UUID.randomUUID().toString(),
            pick = quote.pick,
            price = quote.price,
            release = quote.release,
            instant = instant,
            notes = notes.trim().take(300),
            token = quote.token,
            additional = quote.additional,
        )
        return when (val res = repository.holdVisit(req)) {
            is ApiResult.Success -> {
                refreshVisits()
                refreshNotifications()
                BookingResult.Success(bookingId = res.data, instant = instant)
            }
            is ApiResult.Error -> BookingResult.Error(res.message)
        }
    }

    fun performVisitAction(visitId: String, action: String, reason: String? = null, timeIso: String? = null) {
        viewModelScope.launch {
            val decision = if (reason != null || timeIso != null) VisitDecisionDto(reason, timeIso) else null
            when (val res = repository.performVisitAction(visitId, action, decision)) {
                is ApiResult.Success -> {
                    emitFeedback("Booking updated (${action.replaceFirstChar { it.uppercase() }})")
                    refreshVisits()
                    if (_uiState.value.userSession?.role == UserRole.OWNER) refreshOwnerBookings()
                    refreshNotifications()
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun submitBookingReview(visitId: String, rating: Int, comment: String, onResult: (String?) -> Unit) {
        val clean = comment.trim()
        if (rating !in 1..5 || clean.length < 4) {
            onResult("Choose a star rating and write a short review.")
            return
        }
        viewModelScope.launch {
            repository.confirmVisit(visitId, "RECEIVED")
            when (val res = repository.createReview(visitId, "SALON", rating, clean)) {
                is ApiResult.Success -> {
                    emitFeedback("Verified review submitted")
                    refreshVisits()
                    onResult(null)
                }
                is ApiResult.Error -> onResult(res.message)
            }
        }
    }

    // --- Owner Operations ---

    fun refreshOwnerWorkspace() {
        if (_uiState.value.userSession == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOwner = true, ownerError = null) }
            when (val res = repository.listOwnerShops()) {
                is ApiResult.Success -> {
                    val shops = res.data.map(ShopAdapters::fromOwnerShop)
                    val activeId = _uiState.value.ownerActiveSalonId?.takeIf { id -> shops.any { it.id == id } }
                        ?: shops.firstOrNull()?.id
                    _uiState.update {
                        it.copy(
                            ownerSalons = shops,
                            ownerActiveSalonId = activeId,
                            isLoadingOwner = false,
                            ownerError = null,
                        )
                    }
                    val activeShop = shops.firstOrNull { it.id == activeId }
                    if (activeShop?.shopNumericId != null) {
                        loadOwnerShopDetails(activeShop.id, activeShop.shopNumericId)
                    }
                    refreshOwnerBookings()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingOwner = false, ownerError = res.message) }
                    emitFeedback(res.message)
                }
            }
        }
    }

    private fun loadOwnerShopDetails(salonId: String, shopNumericId: Long) {
        viewModelScope.launch {
            val svcDef = async { repository.listOwnerServices(shopNumericId) }
            val staffDef = async { repository.listOwnerStaff(shopNumericId) }
            val chairsDef = async { repository.listOwnerChairs(shopNumericId) }
            val readyDef = async { repository.getReadinessDetails(shopNumericId) }
            val repDef = async { repository.getReputation(shopId = shopNumericId, days = 30) }

            val services = (svcDef.await() as? ApiResult.Success)?.data?.map(ShopAdapters::mapOwnerService).orEmpty()
            val staff = (staffDef.await() as? ApiResult.Success)?.data?.map { ShopAdapters.mapOwnerStaff(salonId, it) }.orEmpty()
            val chairs = (chairsDef.await() as? ApiResult.Success)?.data?.map(ShopAdapters::mapChair).orEmpty()
            val readiness = (readyDef.await() as? ApiResult.Success)?.data?.let(ShopAdapters::mapReadiness)
            val reputation = (repDef.await() as? ApiResult.Success)?.data?.let(ShopAdapters::mapReputation)

            _uiState.update { state ->
                state.copy(
                    ownerSalons = state.ownerSalons.map { if (it.id == salonId) it.copy(services = services) else it },
                    stylists = state.stylists.filterNot { it.salonId == salonId } + staff,
                    ownerChairs = chairs,
                    ownerReadiness = readiness,
                    ownerReputation = reputation,
                )
            }
        }
    }

    fun refreshOwnerBookings() {
        viewModelScope.launch {
            val res = repository.listVisits(owner = true)
            if (res is ApiResult.Success) {
                _uiState.update { it.copy(ownerBookingsList = res.data.rows.map(ShopAdapters::fromVisitSummary)) }
            }
        }
    }

    fun registerNewSalon(
        name: String,
        shopType: String,
        email: String,
        phone: String,
        description: String,
        onResult: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            when (
                val res = repository.createOwnerShop(
                    CreateShopRequestDto(
                        name = name.trim(),
                        description = description.trim().ifBlank { null },
                        shopType = shopType,
                        contactEmail = email.trim().ifBlank { null },
                        contactMobile = phone.trim().ifBlank { null },
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    emitFeedback("Created draft salon \"${res.data.name}\"")
                    refreshOwnerWorkspace()
                    onResult(null)
                }
                is ApiResult.Error -> onResult(res.message)
            }
        }
    }

    fun updateOwnerSalonInfo(name: String, description: String, phone: String) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        viewModelScope.launch {
            when (
                val res = repository.updateOwnerShop(
                    shopId,
                    UpdateShopRequestDto(
                        name = name.trim().ifBlank { null },
                        description = description.trim().ifBlank { null },
                        contactMobile = phone.trim().ifBlank { null },
                        version = salon.version,
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    emitFeedback("Salon profile saved")
                    refreshOwnerWorkspace()
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun updateOwnerSalonPolicy(policy: SalonPolicy, onResult: (String?) -> Unit) {
        val shopId = _uiState.value.ownerSalon?.shopNumericId ?: return onResult("No active salon selected.")
        viewModelScope.launch {
            val req = PolicyRequestDto(
                minAdvanceMinutes = policy.minAdvanceMinutes,
                maxAdvanceDays = policy.maxAdvanceDays,
                freeCancellationHours = policy.freeCancellationHours,
                cleanupBufferMinutes = policy.cleanupBufferMinutes,
                lateGraceMinutes = policy.lateGraceMinutes,
                walkInsAccepted = policy.walkInsAccepted,
                onlinePaymentAccepted = policy.onlinePaymentAccepted,
                payAtSalonAccepted = policy.payAtSalonAccepted,
                groupBookingAccepted = policy.groupBookingAccepted,
                revision = policy.revision,
                slotMinutes = policy.slotMinutes,
                reconcile = false,
            )
            when (val res = repository.putOwnerPolicy(shopId, req)) {
                is ApiResult.Success -> {
                    emitFeedback("Policies updated")
                    refreshOwnerWorkspace()
                    onResult(null)
                }
                is ApiResult.Error -> onResult(res.message)
            }
        }
    }

    fun submitOwnerShopForReview() {
        val shopId = _uiState.value.ownerSalon?.shopNumericId ?: return
        viewModelScope.launch {
            when (val res = repository.submitOwnerShop(shopId)) {
                is ApiResult.Success -> {
                    emitFeedback("Submitted for admin review")
                    refreshOwnerWorkspace()
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun toggleOwnerSalonVisibility(pause: Boolean) {
        val shopId = _uiState.value.ownerSalon?.shopNumericId ?: return
        viewModelScope.launch {
            val res = if (pause) repository.pauseOwnerShop(shopId) else repository.resumeOwnerShop(shopId)
            when (res) {
                is ApiResult.Success -> {
                    emitFeedback(if (pause) "Salon paused" else "Salon resumed")
                    refreshOwnerWorkspace()
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun addOwnerService(name: String, category: String, priceInr: Int, durationMinutes: Int, description: String) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        viewModelScope.launch {
            val req = ServiceItemRequestDto(
                name = name.trim(),
                description = description.trim(),
                category = category.uppercase(Locale.US),
                price = priceInr.toDouble(),
                duration = durationMinutes,
            )
            when (val res = repository.addOwnerService(shopId, req)) {
                is ApiResult.Success -> {
                    emitFeedback("Service added")
                    loadOwnerShopDetails(salon.id, shopId)
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun deleteOwnerService(service: SalonServiceItem) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        val serviceId = service.id.toLongOrNull() ?: return
        val version = service.version ?: return
        viewModelScope.launch {
            when (val res = repository.archiveOwnerService(shopId, serviceId, version)) {
                is ApiResult.Success -> {
                    emitFeedback("Service archived")
                    loadOwnerShopDetails(salon.id, shopId)
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun addOwnerStylist(name: String, specialty: String, experienceYears: Int, bio: String) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        viewModelScope.launch {
            val req = StaffProfileRequestDto(
                displayName = name.trim(),
                specialization = specialty.trim(),
                bio = bio.trim(),
                experience = experienceYears.coerceIn(0, 90),
            )
            when (val res = repository.addOwnerStaff(shopId, req)) {
                is ApiResult.Success -> {
                    emitFeedback("Staff member added")
                    loadOwnerShopDetails(salon.id, shopId)
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun updateOwnerStylistStatus(stylist: Stylist, newStatus: String) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        val staffId = stylist.id.toLongOrNull() ?: return
        val version = stylist.version ?: return
        viewModelScope.launch {
            when (val res = repository.updateOwnerStaffStatus(shopId, staffId, newStatus, version)) {
                is ApiResult.Success -> loadOwnerShopDetails(salon.id, shopId)
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun addOwnerChair(number: Int, name: String) {
        val salon = _uiState.value.ownerSalon ?: return
        val shopId = salon.shopNumericId ?: return
        viewModelScope.launch {
            when (val res = repository.addOwnerChair(shopId, ChairRequestDto(number = number, name = name.trim()))) {
                is ApiResult.Success -> {
                    emitFeedback("Chair added")
                    loadOwnerShopDetails(salon.id, shopId)
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    // --- Admin Console ---

    fun refreshAdminShops() {
        if (_uiState.value.userSession?.role != UserRole.ADMIN) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAdmin = true, adminError = null) }
            when (val res = repository.listAdminShops()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            adminSalons = res.data.map(ShopAdapters::fromOwnerShop),
                            isLoadingAdmin = false,
                            adminError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingAdmin = false, adminError = res.message) }
                    emitFeedback(res.message)
                }
            }
        }
    }

    fun adminShopDecision(salon: Salon, newStatus: SalonStatus, reason: String) {
        val shopId = salon.shopNumericId ?: return
        viewModelScope.launch {
            val res = when (newStatus) {
                SalonStatus.ACTIVE -> if (salon.status == SalonStatus.SUSPENDED) {
                    repository.restoreAdminShop(shopId, reason)
                } else {
                    repository.approveAdminShop(shopId, reason)
                }
                SalonStatus.REJECTED -> repository.rejectAdminShop(shopId, reason)
                SalonStatus.SUSPENDED -> repository.suspendAdminShop(shopId, reason)
                else -> return@launch
            }
            when (res) {
                is ApiResult.Success -> {
                    emitFeedback("${salon.name} updated to ${newStatus.label}")
                    refreshAdminShops()
                    refreshPublicShops()
                }
                is ApiResult.Error -> emitFeedback(res.message)
            }
        }
    }

    fun emitFeedback(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        fun parseTimeSlotMinutes(slot: String): Int {
            val cleaned = slot.trim().uppercase(Locale.US)
            val isPm = cleaned.endsWith("PM")
            val timePart = cleaned.removeSuffix("AM").removeSuffix("PM").trim()
            val parts = timePart.split(":")
            var hour = parts.getOrNull(0)?.toIntOrNull() ?: 10
            val min = parts.getOrNull(1)?.toIntOrNull() ?: 0
            if (isPm && hour < 12) hour += 12
            if (!isPm && hour == 12) hour = 0
            return hour * 60 + min
        }
    }
}
