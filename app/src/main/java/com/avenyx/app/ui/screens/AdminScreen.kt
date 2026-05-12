package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AdminScreen(
    vm: com.avenyx.app.viewmodel.AuthViewModel,
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    var currentTab by remember {
        mutableStateOf("home")
    }

    var pendingCount by remember {
        mutableStateOf(0)
    }

    var activeCount by remember {
        mutableStateOf(0)
    }

    LaunchedEffect(Unit) {

        firestore.collection("users")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener {

                pendingCount = it.size()
            }

        firestore.collection("users")
            .whereEqualTo("status", "approved")
            .get()
            .addOnSuccessListener {

                activeCount = it.size()
            }
    }

    when (currentTab) {

        "users" -> {

            UsersScreen(
                vm = vm,
                onBack = {
                    currentTab = "home"
                }
            )
        }

        "approvals" -> {

            UsersScreen(
                vm = vm,

                onBack = {
                    currentTab = "home"
                },

                startOnPending = true
            )
        }

        "roles" -> {

            RolesPermissionsScreen(
                onBack = {
                    currentTab = "home"
                }
            )
        }

        "broadcast_notifications" -> {

            BroadcastNotificationScreen(

                onBack = {
                    currentTab = "home"
                }
            )
        }

        else -> {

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
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Icon(
                            imageVector =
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
                            text = "Admin Dashboard",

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
                                "Control everything at a glance",

                            color =
                                Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ANALYTICS
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        AnalyticsCard(
                            title = "Pending",
                            value = pendingCount,
                            color = Color(0xFFFFB300),
                            isDark = isDark
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        AnalyticsCard(
                            title = "Active",
                            value = activeCount,
                            color = Color(0xFF00C853),
                            isDark = isDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // MODULES
                AdminDashboardCard(
                    title = "Users",

                    description =
                        "Manage employee accounts & staff profiles",

                    icon = Icons.Default.People,

                    isDark = isDark
                ) {

                    currentTab = "users"
                }

                Spacer(modifier = Modifier.height(14.dp))

                AdminDashboardCard(
                    title = "Approvals",

                    description =
                        "Review pending registrations & approvals",

                    icon = Icons.Default.VerifiedUser,

                    badge = pendingCount,

                    isDark = isDark
                ) {

                    currentTab = "approvals"
                }

                Spacer(modifier = Modifier.height(14.dp))

                AdminDashboardCard(
                    title = "Roles & Permissions",

                    description =
                        "Control access levels & system permissions",

                    icon = Icons.Default.Security,

                    isDark = isDark
                ) {

                    currentTab = "roles"
                }

                Spacer(modifier = Modifier.height(14.dp))

                AdminDashboardCard(
                    title = "Broadcast Notifications",

                    description =
                        "Send company-wide announcements & alerts",

                    icon = Icons.Default.Notifications,

                    isDark = isDark
                ) {

                    currentTab = "broadcast_notifications"
                }
            }
        }
    }
}

@Composable
fun AnalyticsCard(
    title: String,
    value: Int,
    color: Color,
    isDark: Boolean
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(

            containerColor =

                if (isDark)

                    Color.White.copy(alpha = 0.07f)

                else

                    MaterialTheme.colorScheme.surfaceVariant
        ),

        elevation =
            CardDefaults.cardElevation(

                defaultElevation =
                    if (isDark) 0.dp
                    else 4.dp
            )
    ) {

        Column(
            modifier = Modifier.padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = value.toString(),

                style =
                    MaterialTheme.typography.headlineMedium,

                fontFamily = JosefinSans,

                color = color
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = title,

                fontFamily = JosefinSans,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AdminDashboardCard(
    title: String,
    description: String,
    icon: ImageVector,
    isDark: Boolean,
    badge: Int? = null,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(28.dp),

        colors = CardDefaults.cardColors(

            containerColor =

                if (isDark)

                    Color.White.copy(alpha = 0.07f)

                else

                    MaterialTheme.colorScheme.surfaceVariant
        ),

        elevation =
            CardDefaults.cardElevation(

                defaultElevation =
                    if (isDark) 0.dp
                    else 4.dp
            )
    ) {

        Row(
            modifier = Modifier.padding(20.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                shape = RoundedCornerShape(18.dp),

                color =
                    Color(0xFF00C6A7).copy(alpha = 0.12f)
            ) {

                Box(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Color(0xFF00C6A7)
                    )
                }
            }

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = description,

                    style =
                        MaterialTheme.typography.bodySmall,

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                            .copy(alpha = 0.85f)
                )
            }

            if (badge != null && badge > 0) {

                Box(
                    modifier = Modifier
                        .background(
                            Color.Red,
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        )
                ) {

                    Text(
                        text = badge.toString(),

                        color = Color.White,

                        style =
                            MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}