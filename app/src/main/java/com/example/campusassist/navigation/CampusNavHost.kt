package com.example.campusassist.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.campusassist.data.Persona
import com.example.campusassist.ui.screens.AuditLogScreen
import com.example.campusassist.ui.screens.EmergencyScreen
import com.example.campusassist.ui.screens.HomeScreen
import com.example.campusassist.ui.screens.OfficeDetailScreen
import com.example.campusassist.ui.screens.OfficesScreen
import com.example.campusassist.ui.screens.OnboardingScreen
import com.example.campusassist.ui.screens.SearchScreen
import com.example.campusassist.ui.screens.ServicesScreen
import com.example.campusassist.ui.screens.SettingsScreen
import com.example.campusassist.ui.screens.StaffDashboardScreen
import com.example.campusassist.ui.screens.StaffEditScreen
import com.example.campusassist.ui.screens.StaffLoginScreen
import com.example.campusassist.ui.screens.UniversityMapScreen

/**
 * Screen: Navigation host managing all screen transitions, argument passing, and staff route guards.
 * States: Displays active composable screen based on NavController back stack.
 * Connects to: All app screens (Home, Map, Offices, Services, Emergency, Office Detail, Search, Settings, Staff Login, Staff Dashboard, Staff Edit, Audit Log).
 * UI track: Stateless navigation container driven by NavHostController.
 * Logic track: Jetpack Navigation Compose, route guards checking isStaffSessionActive.
 */
/**
 * Switches bottom-nav tabs while preserving back stack state using saveState and restoreState,
 * and preventing duplicate stack copies using launchSingleTop.
 */
fun NavHostController.navigateToTab(route: String) {
    // [DEMO] Tap bottom nav icon -> navigateToTab() -> saveState and restoreState -> tab backstack preserved.
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun CampusNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    bookmarks: Set<String>,
    onToggleBookmark: (String) -> Unit,
    checkedRequirements: Set<String>,
    onToggleRequirement: (String) -> Unit,
    startDestination: String = Routes.HOME,
    onCompleteOnboarding: (Persona?) -> Unit = {},
    onShowSnackbar: ((String) -> Unit)? = null,
    isStaffSessionActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val openOffice: (String) -> Unit = {
        navController.navigate(Routes.officeDetail(it)) {
            launchSingleTop = true
        }
    }
    val openService: (String) -> Unit = { id ->
        navController.navigate(Routes.services(id)) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onCompleteOnboarding = { persona ->
                    onCompleteOnboarding(persona)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onSearch = { navController.navigate(Routes.search(it)) { launchSingleTop = true } },
                onOpenMap = { navController.navigateToTab(Routes.MAP) },
                onOpenOffices = { navController.navigateToTab(Routes.OFFICES) },
                onOpenServices = { id -> if (id == null) navController.navigateToTab(Routes.SERVICES) else openService(id) },
                onOpenEmergency = { navController.navigateToTab(Routes.EMERGENCY) },
                onOpenOffice = openOffice,
                contentPadding = contentPadding,
                bookmarks = bookmarks,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.MAP) {
            UniversityMapScreen(
                onOpenOffice = openOffice,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.OFFICES) {
            OfficesScreen(
                bookmarks = bookmarks,
                onToggleBookmark = onToggleBookmark,
                onOpenOffice = openOffice,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = Routes.SERVICES_PATTERN,
            arguments = listOf(navArgument(Routes.ARG_SERVICE_ID) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            ServicesScreen(
                initialServiceId = entry.arguments?.getString(Routes.ARG_SERVICE_ID),
                checkedRequirements = checkedRequirements,
                onToggleRequirement = onToggleRequirement,
                onOpenOffice = openOffice,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.EMERGENCY) {
            EmergencyScreen(
                contentPadding = contentPadding,
                onShowSnackbar = onShowSnackbar,
                isStaffSessionActive = isStaffSessionActive,
                onEditHotline = { hotlineId ->
                    navController.navigate(Routes.staffEdit("hotline", hotlineId)) { launchSingleTop = true }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = Routes.OFFICE_DETAIL_PATTERN,
            arguments = listOf(navArgument(Routes.ARG_OFFICE_ID) { type = NavType.StringType })
        ) { entry ->
            val officeId = entry.arguments?.getString(Routes.ARG_OFFICE_ID).orEmpty()
            OfficeDetailScreen(
                officeId = officeId,
                isBookmarked = officeId in bookmarks,
                onToggleBookmark = { onToggleBookmark(officeId) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding,
                isStaffSessionActive = isStaffSessionActive,
                onEditHours = {
                    navController.navigate(Routes.staffEdit("hours", officeId)) { launchSingleTop = true }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(
            route = Routes.SEARCH_PATTERN,
            arguments = listOf(navArgument(Routes.ARG_QUERY) {
                type = NavType.StringType
                defaultValue = ""
            })
        ) {
            SearchScreen(
                onOpenOffice = openOffice,
                onOpenService = openService,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                contentPadding = contentPadding,
                onShowSnackbar = onShowSnackbar,
                onOpenStaffMode = {
                    val target = if (isStaffSessionActive) Routes.STAFF_DASHBOARD else Routes.STAFF_LOGIN
                    navController.navigate(target) { launchSingleTop = true }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.STAFF_LOGIN) {
            StaffLoginScreen(
                onAuthenticated = {
                    navController.navigate(Routes.STAFF_DASHBOARD) {
                        popUpTo(Routes.STAFF_LOGIN) { inclusive = true }
                    }
                },
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Routes.STAFF_DASHBOARD) {
            // [LOGIC] Route Guard: redirects to staff login if no active staff session exists.
            if (!isStaffSessionActive) {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.STAFF_LOGIN) {
                        popUpTo(Routes.STAFF_DASHBOARD) { inclusive = true }
                    }
                }
            } else {
                StaffDashboardScreen(
                    onOpenAuditLog = {
                        navController.navigate(Routes.AUDIT_LOG) { launchSingleTop = true }
                    },
                    onLogout = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        composable(
            route = Routes.STAFF_EDIT_PATTERN,
            arguments = listOf(
                navArgument(Routes.ARG_EDIT_TYPE) { type = NavType.StringType },
                navArgument(Routes.ARG_TARGET_ID) { type = NavType.StringType }
            )
        ) { entry ->
            // [LOGIC] Route Guard: redirects to staff login if no active staff session exists.
            if (!isStaffSessionActive) {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.STAFF_LOGIN) {
                        popUpTo(Routes.STAFF_EDIT) { inclusive = true }
                    }
                }
            } else {
                StaffEditScreen(
                    editType = entry.arguments?.getString(Routes.ARG_EDIT_TYPE).orEmpty(),
                    targetId = entry.arguments?.getString(Routes.ARG_TARGET_ID).orEmpty(),
                    onSaved = { navController.popBackStack() },
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        composable(Routes.AUDIT_LOG) {
            // [LOGIC] Route Guard: redirects to staff login if no active staff session exists.
            if (!isStaffSessionActive) {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.STAFF_LOGIN) {
                        popUpTo(Routes.AUDIT_LOG) { inclusive = true }
                    }
                }
            } else {
                AuditLogScreen(
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
