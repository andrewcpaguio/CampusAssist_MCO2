package com.example.campusassist.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.campusassist.R
import com.example.campusassist.data.CampusData
import com.example.campusassist.navigation.CampusNavHost
import com.example.campusassist.navigation.Routes
import com.example.campusassist.navigation.TopLevelDestination
import com.example.campusassist.navigation.navigateToTab
import com.example.campusassist.navigation.screenTitleFor
import com.example.campusassist.security.StaffSessionManager
import kotlinx.coroutines.launch

/**
 * Screen: App shell containing Navigation Drawer, Scaffold, Top App Bar with offline status & bookmark dropdown, Bottom Navigation Bar, and NavHost.
 * States: Reactive UI state collected from CampusViewModel and StaffSessionManager.
 * Connects to: All app screens via CampusNavHost.
 * UI track: Stateful root container hoisting app-wide navigation and snackbars.
 * Logic track: CampusViewModel StateFlow, LifecycleEventObserver tracking background inactivity timeout (>2 minutes).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusAssistApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentBase = Routes.base(backStackEntry?.destination?.route)
    val isTopLevel = TopLevelDestination.entries.any { it.route == currentBase }

    // [STATE] App-wide user data from Room & DataStore hoisted in CampusViewModel.
    val viewModel: CampusViewModel = viewModel(factory = CampusViewModel.Factory)
    val userData by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarks = userData.pinnedOfficeIds

    // [STATE] Collects active staff session state from StaffSessionManager.
    val isStaffSessionActive by StaffSessionManager.isStaffSessionActive.collectAsStateWithLifecycle()

    // [LOGIC] DisposableEffect with LifecycleEventObserver tracking app background/resume to auto-expire staff session after 2 minutes of inactivity.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> StaffSessionManager.onAppBackgrounded()
                Lifecycle.Event.ON_START -> StaffSessionManager.onAppForegrounded()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // [LOGIC] Collects one-time user messages from ViewModel and displays snackbars.
    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // [UI] Close navigation drawer on system back press instead of exiting app.
    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    val showBars = currentBase != Routes.ONBOARDING

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBars,
        drawerContent = {
            CampusDrawer(
                currentBase = currentBase,
                bookmarks = bookmarks,
                onSearch = {
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(Routes.search("")) { launchSingleTop = true }
                },
                onOpenOffice = { id ->
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(Routes.officeDetail(id)) { launchSingleTop = true }
                },
                onOpenSettings = {
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (showBars) {
                    Column {
                        // [UI] Displays active "Staff Mode Active" banner at top of screen when staff session is active.
                        if (isStaffSessionActive) {
                            StaffModeActiveBanner(onLogout = { StaffSessionManager.endSession() })
                        }
                        CampusTopBar(
                            subtitle = screenTitleFor(currentBase),
                            showBack = !isTopLevel && navController.previousBackStackEntry != null,
                            onBack = { navController.popBackStack() },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            bookmarks = bookmarks,
                            onOpenOffice = { navController.navigate(Routes.officeDetail(it)) { launchSingleTop = true } },
                            scrollBehavior = scrollBehavior
                        )
                    }
                }
            },
            bottomBar = {
                if (showBars) {
                    CampusBottomBar(
                        currentBase = currentBase,
                        onSelect = { navController.navigateToTab(it.route) }
                    )
                }
            }
        ) { innerPadding ->
            CampusNavHost(
                navController = navController,
                contentPadding = innerPadding,
                bookmarks = bookmarks,
                onToggleBookmark = viewModel::toggleBookmark,
                checkedRequirements = userData.checkedRequirements,
                onToggleRequirement = viewModel::toggleRequirement,
                startDestination = if (userData.isOnboardingCompleted) Routes.HOME else Routes.ONBOARDING,
                onCompleteOnboarding = viewModel::completeOnboarding,
                onShowSnackbar = { msg -> coroutineScope.launch { snackbarHostState.showSnackbar(msg) } },
                isStaffSessionActive = isStaffSessionActive
            )
        }
    }
}

/**
 * Navigation drawer content displaying app branding, search shortcut, and pinned offices list.
 */
@Composable
private fun CampusDrawer(
    currentBase: String?,
    bookmarks: Set<String>,
    onSearch: () -> Unit,
    onOpenOffice: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    ModalDrawerSheet {
        Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_campus_logo), contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CampusAssist", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Offline guide ${CampusData.CACHE_VERSION} • AY 2026-2027",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            label = { Text("Search Campus") },
            icon = { Icon(Icons.Filled.Search, contentDescription = "Search Campus") },
            selected = currentBase == Routes.SEARCH,
            onClick = onSearch,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.settings_title)) },
            icon = { Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title)) },
            selected = currentBase == Routes.SETTINGS,
            onClick = onOpenSettings,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Text(
            "Pinned Offices",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
        )
        val pinned = bookmarks.mapNotNull { CampusData.office(it) }
        if (pinned.isEmpty()) {
            Text(
                "Tap the bookmark on any office to pin it here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 28.dp)
            )
        }
        pinned.forEach { office ->
            NavigationDrawerItem(
                label = { Text(office.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                selected = false,
                onClick = { onOpenOffice(office.id) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}

/**
 * Top App Bar displaying screen title, navigation icon (back or menu), offline status indicator, and profile/bookmark dropdown menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampusTopBar(
    subtitle: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit,
    bookmarks: Set<String>,
    onOpenOffice: (String) -> Unit,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior
) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        navigationIcon = {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                }
            } else {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "Open navigation drawer")
                }
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_campus_logo),
                    contentDescription = "CampusAssist logo",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("CampusAssist", style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Offline Ready", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = "Profile and pinned offices", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    Text(
                        "Pinned Offices",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    val pinned = bookmarks.mapNotNull { CampusData.office(it) }
                    if (pinned.isEmpty()) {
                        DropdownMenuItem(text = { Text("No pinned offices yet") }, onClick = { menuOpen = false }, enabled = false)
                    }
                    pinned.forEach { office ->
                        DropdownMenuItem(
                            text = { Text(office.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Filled.Bookmark, null, tint = MaterialTheme.colorScheme.secondary) },
                            onClick = {
                                menuOpen = false
                                onOpenOffice(office.id)
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Offline data ${CampusData.CACHE_VERSION} • AY 2026-2027") },
                        onClick = { menuOpen = false },
                        enabled = false
                    )
                }
            }
        }
    )
}

/**
 * Bottom Navigation Bar rendering top-level destinations with active tab highlighting.
 */
@Composable
private fun CampusBottomBar(currentBase: String?, onSelect: (TopLevelDestination) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = destination.matches(currentBase)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Banner displayed at top of screen while staff session is active.
 */
@Composable
private fun StaffModeActiveBanner(onLogout: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.staff_mode_active),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onLogout,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = stringResource(R.string.staff_logout),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
