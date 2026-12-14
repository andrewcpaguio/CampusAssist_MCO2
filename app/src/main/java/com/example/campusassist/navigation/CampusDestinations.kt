package com.example.campusassist.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector

/** All navigation routes in one place (avoids typos in string routes). */
object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val MAP = "map"
    const val OFFICES = "offices"
    const val SERVICES = "services"
    const val EMERGENCY = "emergency"
    const val OFFICE_DETAIL = "office"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val STAFF_LOGIN = "staff_login"
    const val STAFF_DASHBOARD = "staff_dashboard"
    const val STAFF_EDIT = "staff_edit"
    const val AUDIT_LOG = "audit_log"

    const val ARG_OFFICE_ID = "officeId"
    const val ARG_SERVICE_ID = "serviceId"
    const val ARG_QUERY = "q"
    const val ARG_EDIT_TYPE = "editType"
    const val ARG_TARGET_ID = "targetId"

    const val SERVICES_PATTERN = "$SERVICES?$ARG_SERVICE_ID={$ARG_SERVICE_ID}"
    const val OFFICE_DETAIL_PATTERN = "$OFFICE_DETAIL/{$ARG_OFFICE_ID}"
    const val SEARCH_PATTERN = "$SEARCH?$ARG_QUERY={$ARG_QUERY}"
    const val STAFF_EDIT_PATTERN = "$STAFF_EDIT/{$ARG_EDIT_TYPE}/{$ARG_TARGET_ID}"

    fun services(serviceId: String) = "$SERVICES?$ARG_SERVICE_ID=$serviceId"
    fun officeDetail(officeId: String) = "$OFFICE_DETAIL/$officeId"
    fun search(query: String) = "$SEARCH?$ARG_QUERY=${android.net.Uri.encode(query)}"
    fun staffEdit(type: String, id: String) = "$STAFF_EDIT/$type/$id"

    /** "services?serviceId={serviceId}" -> "services", "office/{officeId}" -> "office". */
    fun base(route: String?): String? = route?.substringBefore('?')?.substringBefore('/')
}

/** The top-level bottom navigation destinations. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val title: String,
    /** Other routes that keep this tab highlighted. */
    val childRoutes: Set<String> = emptySet()
) {
    HOME(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "Dashboard", setOf(Routes.SEARCH)),
    MAP(Routes.MAP, "University Map", Icons.Filled.Map, Icons.Outlined.Map, "University Map"),
    OFFICES(Routes.OFFICES, "Offices", Icons.Filled.Domain, Icons.Outlined.Domain, "Offices Directory", setOf(Routes.OFFICE_DETAIL)),
    SERVICES(Routes.SERVICES, "Services", Icons.AutoMirrored.Filled.Assignment, Icons.AutoMirrored.Outlined.Assignment, "Services Procedures"),
    EMERGENCY(Routes.EMERGENCY, "Emergency", Icons.Filled.Emergency, Icons.Outlined.Emergency, "Emergency Safety");

    fun matches(baseRoute: String?): Boolean = baseRoute == route || baseRoute in childRoutes
}

/** Subtitle shown under "CampusAssist" in the top app bar. */
fun screenTitleFor(baseRoute: String?): String = when (baseRoute) {
    Routes.OFFICE_DETAIL -> "Office Details"
    Routes.SEARCH -> "Search Results"
    Routes.SETTINGS -> "Settings & Privacy"
    Routes.STAFF_LOGIN -> "Staff Authentication"
    Routes.STAFF_DASHBOARD -> "Staff Dashboard"
    Routes.STAFF_EDIT -> "Staff Edit"
    Routes.AUDIT_LOG -> "Audit Log"
    else -> TopLevelDestination.entries.firstOrNull { it.route == baseRoute }?.title ?: "Dashboard"
}
