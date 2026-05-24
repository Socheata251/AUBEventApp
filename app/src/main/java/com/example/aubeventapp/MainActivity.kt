package com.example.aubeventapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.aubeventapp.ui.screens.*
import com.example.aubeventapp.ui.theme.*
import com.example.aubeventapp.viewmodel.EventViewModel
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.PaddingValues

/* ── Routes ── */
object Route {
    const val LOGIN        = "login"
    const val REGISTER     = "register"
    const val HOME         = "home"
    const val EVENT_DETAIL = "event_detail"
    const val ADD_EVENT    = "add_event"
    const val EDIT_EVENT   = "edit_event"
    const val DASHBOARD    = "dashboard"
    const val CALENDAR     = "calendar"
    const val MY_BOOKINGS  = "my_bookings"
}

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AUBEventAppTheme { EventAppNavigation() } }
    }
}

@Composable
fun EventAppNavigation() {
    val navController             = rememberNavController()
    val viewModel: EventViewModel = viewModel()
    val snackbarHostState         = remember { SnackbarHostState() }

    val snackMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    LaunchedEffect(snackMsg) {
        snackMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDest  = navBackStack?.destination
    val isAdmin      by viewModel.isAdminFlow.collectAsStateWithLifecycle()

    var showUserPanel     by remember { mutableStateOf(false) }
    var adminBookingAlert by remember { mutableStateOf<EventViewModel.BookingNotification?>(null) }

    LaunchedEffect(Unit) {
        viewModel.adminNotification.collect { notification ->
            adminBookingAlert = notification
        }
    }

    val bottomNavItems = remember(isAdmin) {
        if (isAdmin) listOf(
            BottomNavItem(Route.HOME,      "Events",    Icons.Default.Event),
            BottomNavItem(Route.CALENDAR,  "Calendar",  Icons.Default.CalendarMonth),
            BottomNavItem(Route.DASHBOARD, "Analytics", Icons.Default.BarChart),
        ) else listOf(
            BottomNavItem(Route.HOME,        "Events",   Icons.Default.Event),
            BottomNavItem(Route.CALENDAR,    "Calendar", Icons.Default.CalendarMonth),
            BottomNavItem(Route.MY_BOOKINGS, "Bookings", Icons.Default.BookmarkAdded),
        )
    }

    val showBottomBar = bottomNavItems.any { it.route == currentDest?.route }
    val showTopBar    = showBottomBar

    Scaffold(
        containerColor = BgBase,                          // ← was Navy900 (same value, explicit now)
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData   = data,
                    containerColor = BgSurface2,          // ← was Navy800 (white) — now pink-tinted
                    contentColor   = TextPrimary,         // ← was White on white bg — invisible
                    actionColor    = Pink500,             // ← was Gold300 (=Pink400)
                    shape          = RoundedCornerShape(14.dp)
                )
            }
        },
        topBar = {
            if (showTopBar) {
                AppTopBar(
                    userName     = viewModel.currentUserName,
                    isAdmin      = isAdmin,
                    onSignOut    = {
                        viewModel.logout()
                        navController.navigate(Route.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onSwitchRole = { showUserPanel = true }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    color    = BgSurface,                 // ← was Navy800 (=BgSurface, same — explicit)
                    modifier = Modifier.border(
                        0.5.dp, BorderLight,
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                ) {
                    NavigationBar(containerColor = BgSurface) {
                        bottomNavItems.forEach { item ->
                            val selected = currentDest
                                ?.hierarchy
                                ?.any { it.route == item.route } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick  = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState    = true
                                    }
                                },
                                icon  = {
                                    Icon(
                                        item.icon,
                                        contentDescription = item.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                // ↓ font size bumped 10→12sp so labels are legible
                                label  = { Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor    = Pink500,         // ← was Gold400 (=Pink500, same)
                                    selectedTextColor    = Pink500,         // ← was Gold400
                                    indicatorColor       = Pink100,         // ← was Gold400.copy(0.12f)
                                    unselectedIconColor  = TextPrimary,     // ← was Grey700 (~0x2E) → full black
                                    unselectedTextColor  = TextPrimary      // ← was Grey700 → full black
                                )
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentDest?.route == Route.HOME && isAdmin) {
                FloatingActionButton(
                    onClick        = { navController.navigate(Route.ADD_EVENT) },
                    containerColor = Pink500,              // ← was Gold400 (=Pink500, same)
                    contentColor   = Color.White,
                    shape          = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Event", modifier = Modifier.size(24.dp))
                }
            }
        }
    ) { padding ->
        NavHost(
            navController    = navController,
            startDestination = Route.LOGIN,
            modifier         = Modifier.padding(padding)
        ) {
            /* ── Auth ── */
            composable(Route.LOGIN) {
                LoginScreen(
                    viewModel            = viewModel,
                    onLoginSuccess       = {
                        navController.navigate(Route.HOME) {
                            popUpTo(Route.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Route.REGISTER) }
                )
            }
            composable(Route.REGISTER) {
                RegisterScreen(
                    viewModel         = viewModel,
                    onRegisterSuccess = {
                        navController.navigate(Route.HOME) {
                            popUpTo(Route.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            /* ── Main tabs ── */
            composable(Route.HOME) {
                HomeScreen(
                    viewModel      = viewModel,
                    onEventClick   = { event ->
                        viewModel.selectEvent(event)
                        navController.navigate(Route.EVENT_DETAIL)
                    },
                    onProfileClick = { showUserPanel = true }
                )
            }
            composable(Route.CALENDAR) {
                CalendarScreen(
                    viewModel    = viewModel,
                    onEventClick = { event ->
                        viewModel.selectEvent(event)
                        navController.navigate(Route.EVENT_DETAIL)
                    }
                )
            }
            composable(Route.MY_BOOKINGS) {
                if (isAdmin) {
                    navController.navigate(Route.HOME) { launchSingleTop = true }
                } else {
                    MyBookingsScreen(viewModel = viewModel)
                }
            }
            composable(Route.DASHBOARD) {
                if (!isAdmin) {
                    navController.navigate(Route.HOME) { launchSingleTop = true }
                } else {
                    DashboardScreen(viewModel = viewModel)
                }
            }

            /* ── Detail / Add / Edit ── */
            composable(Route.EVENT_DETAIL) {
                val event by viewModel.selectedEvent.collectAsStateWithLifecycle()
                event?.let { ev ->
                    EventDetailScreen(
                        event       = ev,
                        viewModel   = viewModel,
                        onBack      = {
                            viewModel.clearSelectedEvent()
                            navController.popBackStack()
                        },
                        onEditClick = { navController.navigate(Route.EDIT_EVENT) }
                    )
                }
            }
            composable(Route.ADD_EVENT) {
                if (!isAdmin) navController.popBackStack()
                else AddEventScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Route.EDIT_EVENT) {
                if (!isAdmin) {
                    navController.popBackStack()
                } else {
                    val event by viewModel.selectedEvent.collectAsStateWithLifecycle()
                    event?.let { ev ->
                        EditEventScreen(
                            event     = ev,
                            viewModel = viewModel,
                            onBack    = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    /* ── User profile / logout panel ── */
    if (showUserPanel) {
        UserProfileDialog(
            userName  = viewModel.currentUserName,
            userEmail = viewModel.currentUserEmail,
            isAdmin   = isAdmin,
            onDismiss = { showUserPanel = false },
            onLogout  = {
                showUserPanel = false
                viewModel.logout()
                navController.navigate(Route.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    /* ── Admin booking alert dialog ── */
    adminBookingAlert?.let { notif ->
        AdminBookingAlertDialog(
            notification = notif,
            onDismiss    = { adminBookingAlert = null }
        )
    }
}

/* ─────────────────────────────────────────────────────────────
   Top Navigation Bar
   FIX: was Navy800 background (=white) with White text → invisible.
   Now BgSurface bg with TextPrimary text throughout.
───────────────────────────────────────────────────────────── */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    userName: String,
    isAdmin: Boolean,
    onSignOut: () -> Unit,
    onSwitchRole: () -> Unit
) {
    Surface(
        color    = BgSurface,                             // same as before (Navy800=BgSurface), explicit
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = BorderLight) // ← was Navy600 (=BorderLight)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // AUB badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Pink500                           // ← was Gold400 (=Pink500, same)
            ) {
                Text(
                    "AUB",
                    modifier   = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Black,
                    fontSize   = 13.sp,
                    color      = Color.White              // white on Pink500 — good contrast
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "Events",
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = TextPrimary                 // ← was White on white bg → invisible
            )

            Spacer(Modifier.weight(1f))

            // Avatar circle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Pink500.copy(0.15f))     // ← was Gold400.copy (same pink)
                    .border(1.5.dp, Pink500.copy(0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    userName.take(1).uppercase().ifBlank { "?" },
                    fontWeight = FontWeight.Bold,
                    fontSize   = 14.sp,
                    color      = Pink500                 // ← was Gold400 (=Pink500)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                userName.ifBlank { "User" },
                fontSize   = 14.sp,
                color      = TextPrimary,               // ← was White → invisible
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.width(12.dp))

            // Switch Role button
            OutlinedButton(
                onClick        = onSwitchRole,
                shape          = RoundedCornerShape(8.dp),
                modifier       = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border         = androidx.compose.foundation.BorderStroke(1.dp, BorderMid)
            ) {
                Text("Switch Role", fontSize = 12.sp, color = TextPrimary) // ← was White → invisible
            }
            Spacer(Modifier.width(8.dp))

            // Sign Out button
            OutlinedButton(
                onClick        = onSignOut,
                shape          = RoundedCornerShape(8.dp),
                modifier       = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border         = androidx.compose.foundation.BorderStroke(1.dp, BorderMid)
            ) {
                Text("Sign out", fontSize = 12.sp, color = TextPrimary)  // ← was White → invisible
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────────
   Admin Booking Alert Dialog
   FIX: containerColor was Navy800 (white) with White text → invisible.
───────────────────────────────────────────────────────────── */
@Composable
fun AdminBookingAlertDialog(
    notification: EventViewModel.BookingNotification,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BgSurface,                    // ← was Navy800 (white); same value, explicit
        icon = {
            Icon(
                Icons.Default.NotificationsActive,
                contentDescription = null,
                tint     = Pink500,                      // ← was Gold400 (=Pink500)
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                "New Booking!",
                color      = TextPrimary,               // ← was White on white → invisible
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "🎓 ${notification.studentName}",
                    color      = Pink500,               // ← was Gold400 (=Pink500)
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 15.sp
                )
                Text(
                    "booked ${notification.seatLabels.size} seat${if (notification.seatLabels.size > 1) "s" else ""} for:",
                    color    = TextMuted,               // ← was Grey700 (now darker alias)
                    fontSize = 13.sp
                )
                Text(
                    "📅 ${notification.eventTitle}",
                    color      = TextPrimary,           // ← was White → invisible
                    fontWeight = FontWeight.Medium,
                    fontSize   = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "🪑 Seats: ${notification.seatLabels.joinToString(", ")}",
                    color    = TextMuted,
                    fontSize = 13.sp
                )
                if (notification.isPaid && notification.totalAmount > 0) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GreenSuccess.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier              = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.AttachMoney,
                                null,
                                tint     = GreenSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "Payment: ${"%.2f".format(notification.totalAmount)} USD",
                                color      = GreenSuccess,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 13.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick  = onDismiss,
                shape    = RoundedCornerShape(10.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = Pink500,            // ← was Gold400 (=Pink500)
                    contentColor   = Color.White
                )
            ) {
                Text("Got it", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/* ─────────────────────────────────────────────────────────────
   User Profile / Logout Dialog
   FIX: containerColor was Navy800 (white) with White text → invisible.
───────────────────────────────────────────────────────────── */
@Composable
fun UserProfileDialog(
    userName: String,
    userEmail: String,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape    = RoundedCornerShape(24.dp),
            colors   = CardDefaults.cardColors(containerColor = BgSurface),  // ← was Navy800 (white)
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, BorderLight, RoundedCornerShape(24.dp))      // ← was Navy600 (=BorderLight)
        ) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                /* Avatar */
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Pink500.copy(0.15f))                     // ← was Gold400 (=Pink500)
                        .border(2.dp, Pink500.copy(0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userName.take(1).uppercase().ifBlank { "?" },
                        fontSize   = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Pink500                                 // ← was Gold400
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    userName.ifBlank { "User" },
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary                                 // ← was White → invisible
                )
                Spacer(Modifier.height(4.dp))
                Text(userEmail, fontSize = 13.sp, color = TextMuted)        // ← was Grey700
                Spacer(Modifier.height(10.dp))

                /* Role badge */
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isAdmin) Pink500.copy(0.12f) else BgSurface2
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.School,
                            null,
                            tint     = if (isAdmin) Pink500 else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            if (isAdmin) "Administrator" else "Student",
                            fontSize   = 12.sp,
                            color      = if (isAdmin) Pink500 else TextMuted, // ← was Gold400/Grey700
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = BorderLight, thickness = 0.5.dp)  // ← was Navy600 (=BorderLight)
                Spacer(Modifier.height(16.dp))

                /* Logout */
                Button(
                    onClick  = onLogout,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(0.12f),
                        contentColor   = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = TextMuted)                        // ← was Grey700
                }
            }
        }
    }
}