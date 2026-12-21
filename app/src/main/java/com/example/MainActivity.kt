package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.CityPickerSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.BookingsListScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OwnerWorkspaceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SalonDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.GgTheme
import com.example.ui.theme.GullyGroomTheme
import com.example.viewmodel.GullyGroomViewModel

private object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val BOOKINGS = "bookings"
    const val SAVED = "saved"
    const val PROFILE = "profile"
    const val SALON_DETAIL = "salon_detail/{salonId}"
    const val BOOKING = "booking/{salonId}?stylistId={stylistId}"
    const val NOTIFICATIONS = "notifications"
    const val SUPPORT = "support"
    const val AUTH = "auth"
    const val OWNER = "owner"
    const val ADMIN = "admin"

    fun salonDetail(id: String) = "salon_detail/$id"
    fun booking(id: String, stylistId: String? = null) =
        if (stylistId.isNullOrBlank()) "booking/$id" else "booking/$id?stylistId=$stylistId"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val customerTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(Routes.EXPLORE, "Explore", Icons.Rounded.Search, Icons.Outlined.Search),
    BottomTab(Routes.BOOKINGS, "Bookings", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomTab(Routes.SAVED, "Saved", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    BottomTab(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GullyGroomTheme {
                GullyGroomApp()
            }
        }
    }
}

@Composable
private fun GullyGroomApp(viewModel: GullyGroomViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCitySheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in customerTabs.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val animDuration = if (uiState.reducedMotion) 0 else 240

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                ) {
                    customerTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = GgTheme.extras.orangeSoft,
                                unselectedIconColor = GgTheme.extras.mutedText,
                                unselectedTextColor = GgTheme.extras.mutedText,
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = {
                    fadeIn(tween(animDuration)) + slideInHorizontally(tween(animDuration)) { it / 16 }
                },
                exitTransition = {
                    fadeOut(tween(animDuration)) + slideOutHorizontally(tween(animDuration)) { -it / 16 }
                },
                popEnterTransition = {
                    fadeIn(tween(animDuration)) + slideInHorizontally(tween(animDuration)) { -it / 16 }
                },
                popExitTransition = {
                    fadeOut(tween(animDuration)) + slideOutHorizontally(tween(animDuration)) { it / 16 }
                },
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onCityClick = { showCitySheet = true },
                        onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                        onProfileClick = { navigateToTab(Routes.PROFILE) },
                        onBookingsClick = { navigateToTab(Routes.BOOKINGS) },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSubmitSearch = {
                            viewModel.commitSearch()
                            navigateToTab(Routes.EXPLORE)
                        },
                        onCategoryClick = { categoryId ->
                            viewModel.selectCategory(categoryId)
                            navigateToTab(Routes.EXPLORE)
                        },
                        onAreaQuickClick = { area ->
                            viewModel.updateSearchQuery(area)
                            viewModel.commitSearch(area)
                            navigateToTab(Routes.EXPLORE)
                        },
                        onViewAllSalons = {
                            viewModel.clearFilters()
                            navigateToTab(Routes.EXPLORE)
                        },
                        onOpenSalon = { salon -> navController.navigate(Routes.salonDetail(salon.id)) },
                        onBookSalon = { salon -> navController.navigate(Routes.booking(salon.id)) },
                        onToggleSave = viewModel::toggleSavedSalon,
                        onListYourSalonClick = { navController.navigate(Routes.OWNER) },
                        onRetry = viewModel::retryBackendConnection,
                    )
                }

                composable(Routes.EXPLORE) {
                    ExploreScreen(
                        uiState = uiState,
                        onCityClick = { showCitySheet = true },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onCommitSearch = { viewModel.commitSearch() },
                        onSelectCategory = viewModel::selectCategory,
                        onSelectTypeFilter = viewModel::selectSalonTypeFilter,
                        onToggleTopRated = viewModel::toggleTopRated,
                        onClearFilters = viewModel::clearFilters,
                        onOpenSalon = { salon -> navController.navigate(Routes.salonDetail(salon.id)) },
                        onBookSalon = { salon -> navController.navigate(Routes.booking(salon.id)) },
                        onToggleSave = viewModel::toggleSavedSalon,
                        onRetry = viewModel::retryBackendConnection,
                    )
                }

                composable(Routes.BOOKINGS) {
                    BookingsListScreen(
                        uiState = uiState,
                        onRefresh = viewModel::refreshVisits,
                        onVisitAction = { id, action, reason -> viewModel.performVisitAction(id, action, reason) },
                        onSubmitReview = viewModel::submitBookingReview,
                        onBookAgain = { slug -> navController.navigate(Routes.booking(slug)) },
                        onExploreClick = { navigateToTab(Routes.EXPLORE) },
                        onSignInClick = { navController.navigate(Routes.AUTH) },
                    )
                }

                composable(Routes.SAVED) {
                    SavedScreen(
                        uiState = uiState,
                        onOpenSalon = { salon -> navController.navigate(Routes.salonDetail(salon.id)) },
                        onBookSalon = { salon -> navController.navigate(Routes.booking(salon.id)) },
                        onToggleSave = viewModel::toggleSavedSalon,
                        onExploreClick = { navigateToTab(Routes.EXPLORE) },
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onSignInClick = { navController.navigate(Routes.AUTH) },
                        onSignOutClick = viewModel::signOut,
                        onUpdateProfile = viewModel::updateUserProfile,
                        onOpenBookings = { navigateToTab(Routes.BOOKINGS) },
                        onOpenOwnerWorkspace = { navController.navigate(Routes.OWNER) },
                        onOpenAdminConsole = { navController.navigate(Routes.ADMIN) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                        onChangeCity = { showCitySheet = true },
                        onToggleReducedMotion = viewModel::toggleReducedMotion,
                        onRetryBackend = viewModel::retryBackendConnection,
                        onUpdateServerUrl = viewModel::updateServerBaseUrl,
                    )
                }

                composable(
                    route = Routes.SALON_DETAIL,
                    arguments = listOf(navArgument("salonId") { type = NavType.StringType }),
                ) { entry ->
                    val salonId = entry.arguments?.getString("salonId").orEmpty()
                    val salon = viewModel.getSalonById(salonId)
                    if (salon != null) {
                        LaunchedEffect(salon.slug) { viewModel.refreshSalonDetail(salon.slug) }
                        val salonReviews = uiState.reviewsForSalon(salon.id)
                        SalonDetailScreen(
                            salon = salon,
                            stylists = uiState.stylistsForSalon(salon.id),
                            reviews = salonReviews,
                            averageRating = uiState.averageRatingForSalon(salon.id),
                            city = uiState.selectedCity,
                            isSaved = salon.slug in uiState.savedSalonIds || salon.id in uiState.savedSalonIds,
                            onBack = { navController.popBackStack() },
                            onToggleSave = { viewModel.toggleSavedSalon(salon.slug) },
                            onBookClick = { stylistId -> navController.navigate(Routes.booking(salon.slug, stylistId)) },
                            onCopyAddress = viewModel::emitFeedback,
                        )
                    } else {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    }
                }

                composable(
                    route = Routes.BOOKING,
                    arguments = listOf(
                        navArgument("salonId") { type = NavType.StringType },
                        navArgument("stylistId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) { entry ->
                    val salonId = entry.arguments?.getString("salonId").orEmpty()
                    val stylistId = entry.arguments?.getString("stylistId")
                    val salon = viewModel.getSalonById(salonId)
                    if (salon != null) {
                        BookingScreen(
                            salon = salon,
                            stylists = uiState.stylistsForSalon(salon.id),
                            preselectedStylistId = stylistId,
                            userSession = uiState.userSession,
                            onFetchShopMeta = viewModel::fetchBookingShopId,
                            onSearchSlots = viewModel::searchLiveSlots,
                            onConfirmBooking = viewModel::confirmLiveBooking,
                            onBack = { navController.popBackStack() },
                            onSignInClick = { navController.navigate(Routes.AUTH) },
                            onViewBookings = {
                                navController.popBackStack()
                                navigateToTab(Routes.BOOKINGS)
                            },
                        )
                    } else {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    }
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onRefresh = viewModel::refreshNotifications,
                        onMarkRead = viewModel::markNotificationRead,
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onToggleReminders = viewModel::setRemindersEnabled,
                        onOpenBooking = {
                            navController.popBackStack()
                            navigateToTab(Routes.BOOKINGS)
                        },
                        onOpenSignIn = { navController.navigate(Routes.AUTH) },
                    )
                }

                composable(Routes.SUPPORT) {
                    SupportScreen(
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Routes.AUTH) {
                    AuthScreen(
                        isLoading = uiState.isAuthenticating,
                        isBackendConnected = uiState.isBackendConnected,
                        onBack = { navController.popBackStack() },
                        onSignIn = viewModel::signIn,
                        onRegister = viewModel::registerAccount,
                        onVerifyOtp = viewModel::verifyEmailOtp,
                        onResendOtp = viewModel::resendEmailOtp,
                        onAuthSuccess = {
                            navController.popBackStack()
                            navigateToTab(Routes.HOME)
                        },
                    )
                }

                composable(Routes.OWNER) {
                    OwnerWorkspaceScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onRefresh = viewModel::refreshOwnerWorkspace,
                        onVisitAction = { id, action, reason -> viewModel.performVisitAction(id, action, reason) },
                        onRegisterSalon = viewModel::registerNewSalon,
                        onSubmitForReview = viewModel::submitOwnerShopForReview,
                        onTogglePause = viewModel::toggleOwnerSalonVisibility,
                        onAddService = viewModel::addOwnerService,
                        onArchiveService = viewModel::deleteOwnerService,
                        onAddStylist = viewModel::addOwnerStylist,
                        onToggleStylistStatus = viewModel::updateOwnerStylistStatus,
                        onAddChair = viewModel::addOwnerChair,
                        onUpdatePolicy = viewModel::updateOwnerSalonPolicy,
                    )
                }

                composable(Routes.ADMIN) {
                    AdminDashboardScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onRefresh = viewModel::refreshAdminShops,
                        onDecision = viewModel::adminShopDecision,
                    )
                }
            }
        }
    }

    if (showCitySheet) {
        CityPickerSheet(
            cities = uiState.cities,
            selectedCity = uiState.selectedCity,
            onSelectCity = viewModel::selectCity,
            onDismiss = { showCitySheet = false },
        )
    }
}
