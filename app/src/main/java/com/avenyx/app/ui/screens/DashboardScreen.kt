package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avenyx.app.viewmodel.AuthViewModel
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.JosefinSans
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DashboardScreen(

    userRole: String,

    vm: AuthViewModel,

    onOpenThemeSettings: () -> Unit
) {

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var currentScreen by remember {
        mutableStateOf("dashboard")
    }

    var selectedSite by remember {
        mutableStateOf<Site?>(null)
    }

    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    val currentUserId =
        FirebaseAuth.getInstance()
            .currentUser?.uid ?: ""

    var unreadCount by remember {
        mutableStateOf(0)
    }

    // REALTIME NOTIFICATION COUNT
    LaunchedEffect(Unit) {

        firestore.collection("user_notifications")
            .whereEqualTo("userId", currentUserId)
            .whereEqualTo("isRead", false)

            .addSnapshotListener { snapshot, _ ->

                unreadCount =
                    snapshot?.documents?.size ?: 0
            }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        when (currentScreen) {

            // Users
            "users" -> {

                if (userRole == "super_admin") {

                    UsersScreen(
                        vm = vm,
                        onBack = {
                            currentScreen = "dashboard"
                        }
                    )

                } else {
                    currentScreen = "dashboard"
                }
            }

            // Admin
            "admin" -> {

                if (userRole == "super_admin") {

                    AdminScreen(
                        vm = vm,
                        onBack = {
                            currentScreen = "dashboard"
                        }
                    )

                } else {
                    currentScreen = "dashboard"
                }
            }

            // Inventory
            "inventory" -> {

                InventoryScreen(

                    vm = vm,

                    onBack = {
                        currentScreen = "dashboard"
                    }
                )
            }

            // Reports
            "reports" -> {

                ReportsScreen(

                    onBack = {
                        currentScreen = "dashboard"
                    }
                )
            }

            // Site Selection
            "site_selection" -> {

                SiteSelectionScreen(

                    onBack = {
                        currentScreen = "dashboard"
                    },

                    onSiteSelected = { site ->

                        selectedSite = site

                        currentScreen = "tracking"
                    }
                )
            }

            // Live Map
            "livemap" -> {

                if (vm.hasPermission("tracking_view")) {

                    LiveMapScreen(
                        vm = vm,
                        onBack = {
                            currentScreen = "dashboard"
                        }
                    )

                } else {
                    currentScreen = "dashboard"
                }
            }

            // Tracking
            "tracking" -> {

                if (
                    vm.hasPermission("checkin") ||
                    vm.hasPermission("tracking_view")
                ) {

                    TrackingScreen(
                        vm = vm,
                        site = selectedSite,
                        onBack = {
                            currentScreen = "site_selection"
                        }
                    )

                } else {
                    currentScreen = "dashboard"
                }
            }

            // Leave
            "leave" -> {

                LeaveScreen(
                    vm = vm,
                    onBack = {
                        currentScreen = "dashboard"
                    }
                )
            }

            // Notifications
            "notifications" -> {

                NotificationCenterScreen(

                    vm = vm,

                    onBack = {
                        currentScreen = "dashboard"
                    }
                )
            }

            // Dashboard
            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.background
                        )
                        .padding(padding)
                ) {

                    // HEADER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(
                                dashboardGradient()
                            )
                    ) {

                        // NOTIFICATION BUTTON
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {

                            IconButton(
                                onClick = {

                                    currentScreen =
                                        "notifications"
                                }
                            ) {

                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }

                            // BADGE
                            if (unreadCount > 0) {

                                Surface(

                                    modifier = Modifier
                                        .align(Alignment.TopEnd),

                                    shape =
                                        RoundedCornerShape(50),

                                    color = Color.Red,

                                    tonalElevation = 6.dp
                                ) {

                                    Text(

                                        text =

                                            if (unreadCount > 99)

                                                "99+"

                                            else

                                                unreadCount.toString(),

                                        color = Color.White,

                                        style =
                                            MaterialTheme.typography.labelSmall
                                                .copy(
                                                    fontFamily = JosefinSans
                                                ),

                                        modifier = Modifier.padding(
                                            horizontal = 6.dp,
                                            vertical = 2.dp
                                        )
                                    )
                                }
                            }
                        }

                        // LOGOUT BUTTON
                        IconButton(
                            onClick = {

                                vm.logout()

                            },

                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {

                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        // HEADER TEXT
                        Column(
                            modifier = Modifier
                                .padding(20.dp)
                                .align(Alignment.BottomStart)
                        ) {

                            Text(
                                text = "AvenyX",

                                style =
                                    MaterialTheme.typography.headlineMedium.copy(

                                        fontFamily = JosefinSans
                                    ),

                                color = Color.White
                            )

                            Text(
                                text = "Smart Field Management",

                                style =
                                    MaterialTheme.typography.bodyLarge.copy(

                                        fontFamily = JosefinSans
                                    ),

                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {

                        // THEME SETTINGS
                        OutlinedButton(

                            onClick = onOpenThemeSettings,

                            modifier = Modifier
                                .fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Icon(
                                Icons.Default.DarkMode,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Text("Theme Settings")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // ROW 1
                        val row1 = listOfNotNull(

                            if (
                                vm.hasPermission("inventory_request") ||
                                vm.hasPermission("inventory_manage") ||
                                vm.hasPermission("inventory_view")
                            ) {

                                DashboardItem(
                                    "Inventory",
                                    Icons.Default.Inventory
                                ) {
                                    currentScreen = "inventory"
                                }

                            } else null,

                            if (
                                vm.hasPermission("leave_request") ||
                                vm.hasPermission("leave_approve")
                            ) {

                                DashboardItem(
                                    "Leave",
                                    Icons.Default.Schedule
                                ) {
                                    currentScreen = "leave"
                                }

                            } else null
                        )

                        if (row1.isNotEmpty()) {

                            DashboardRow(items = row1)

                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // ROW 2
                        val row2 = listOfNotNull(

                            if (vm.hasPermission("checkin")) {

                                DashboardItem(
                                    "Tracking",
                                    Icons.Default.LocationOn
                                ) {
                                    currentScreen = "site_selection"
                                }

                            } else null,

                            if (vm.hasPermission("tracking_view")) {

                                DashboardItem(
                                    "Live Map",
                                    Icons.Default.Map
                                ) {
                                    currentScreen = "livemap"
                                }

                            } else null
                        )

                        if (row2.isNotEmpty()) {

                            DashboardRow(items = row2)

                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // ROW 3
                        val row3 = listOfNotNull(

                            if (vm.hasPermission("reports_view")) {

                                DashboardItem(
                                    "Reports",
                                    Icons.Default.BarChart
                                ) {
                                    currentScreen = "reports"
                                }

                            } else null,

                            if (userRole == "super_admin") {

                                DashboardItem(
                                    "Admin",
                                    Icons.Default.AdminPanelSettings
                                ) {
                                    currentScreen = "admin"
                                }

                            } else null
                        )

                        if (row3.isNotEmpty()) {

                            DashboardRow(items = row3)
                        }
                    }
                }
            }
        }
    }
}