package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.viewmodel.AuthViewModel

@Composable
fun InventoryScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    when (currentScreen) {

        "request" -> {

            RequestInventoryScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "my_requests" -> {

            MyInventoryRequestsScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "inventory_list" -> {

            InventoryListScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "pending_requests" -> {

            InventoryApprovalScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "manage_inventory" -> {

            InventoryManagementScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        else -> {

            val isDark =
                MaterialTheme.colorScheme.background ==
                        DarkBackground

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.background
                    )
            ) {

                // HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(
                            dashboardGradient()
                        )
                ) {

                    IconButton(
                        onClick = onBack,

                        modifier = Modifier
                            .padding(12.dp)
                    ) {

                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp)
                    ) {

                        Text(
                            text = "Inventory",

                            style =
                                MaterialTheme.typography.headlineMedium,

                            fontFamily = JosefinSans,

                            color = Color.White
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                "Inventory & stock management",

                            color =
                                Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                ) {

                    // REQUESTS
                    if (vm.hasPermission("inventory_request")) {

                        InventoryMenuCard(
                            title = "Request Inventory",
                            icon = Icons.Default.AddBox
                        ) {
                            currentScreen = "request"
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        InventoryMenuCard(
                            title = "My Requests",
                            icon = Icons.Default.History
                        ) {
                            currentScreen = "my_requests"
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )
                    }

                    // INVENTORY LIST
                    if (
                        vm.hasPermission("inventory_view") ||
                        vm.hasPermission("inventory_manage")
                    ) {

                        InventoryMenuCard(
                            title = "Inventory List",
                            icon = Icons.Default.Inventory2
                        ) {
                            currentScreen = "inventory_list"
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )
                    }

                    // APPROVALS
                    if (vm.hasPermission("inventory_approve")) {

                        InventoryMenuCard(
                            title = "Pending Requests",
                            icon = Icons.Default.Approval
                        ) {
                            currentScreen = "pending_requests"
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )
                    }

                    // MANAGEMENT
                    if (vm.hasPermission("inventory_manage")) {

                        InventoryMenuCard(
                            title = "Inventory Management",
                            icon = Icons.Default.Settings
                        ) {
                            currentScreen = "manage_inventory"
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryMenuCard(

    title: String,

    icon: androidx.compose.ui.graphics.vector.ImageVector,

    onClick: () -> Unit
) {

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Card(

        onClick = onClick,

        modifier = Modifier
            .fillMaxWidth(),

        shape = RoundedCornerShape(30.dp),

        colors = CardDefaults.cardColors(

            containerColor =

                if (isDark)

                    Color.White.copy(alpha = 0.07f)

                else

                    MaterialTheme.colorScheme.surfaceVariant
        ),

        border =

            if (isDark)

                BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.06f)
                )

            else null,

        elevation = CardDefaults.cardElevation(

            defaultElevation =

                if (isDark) 0.dp
                else 4.dp
        )
    ) {

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .background(

                    if (isDark)

                        Brush.verticalGradient(

                            colors = listOf(

                                Color.White.copy(alpha = 0.10f),

                                Color.White.copy(alpha = 0.025f)
                            )
                        )

                    else

                        Brush.verticalGradient(

                            colors = listOf(

                                MaterialTheme.colorScheme.surfaceVariant,

                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                )
        ) {

            Row(

                modifier = Modifier
                    .padding(
                        horizontal = 22.dp,
                        vertical = 24.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Surface(

                    shape = RoundedCornerShape(18.dp),

                    color =

                        if (isDark)

                            Color.White.copy(alpha = 0.08f)

                        else

                            MaterialTheme.colorScheme.primary
                                .copy(alpha = 0.08f)
                ) {

                    Box(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        Icon(

                            icon,

                            contentDescription = null,

                            tint =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.width(18.dp)
                )

                Text(

                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontFamily = JosefinSans,

                    letterSpacing = 0.3.sp,

                    color =
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}