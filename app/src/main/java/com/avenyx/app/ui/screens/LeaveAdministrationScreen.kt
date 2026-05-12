package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.viewmodel.AuthViewModel

@Composable
fun LeaveAdministrationScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    when (currentScreen) {

        "leave_approvals" -> {

            LeaveApprovalScreen(
                vm = vm,
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "holiday_management" -> {

            HolidayManagementScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "recovery_management" -> {

            RecoveryLeaveManagementScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "leave_balances" -> {

            LeaveBalanceManagementScreen(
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
                        modifier = Modifier.padding(12.dp)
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
                            text = "Leave Administration",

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
                                "HR & leave management tools",

                            fontFamily = JosefinSans,

                            color =
                                Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {

                    LeaveAdminCard(
                        title = "Leave Approvals",

                        description =
                            "Approve or reject leave requests",

                        icon = Icons.Default.Approval,

                        isDark = isDark
                    ) {

                        currentScreen = "leave_approvals"
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LeaveAdminCard(
                        title = "Leave Balance Management",

                        description =
                            "Manage employee leave balances",

                        icon = Icons.Default.EditCalendar,

                        isDark = isDark
                    ) {

                        currentScreen = "leave_balances"
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LeaveAdminCard(
                        title = "Recovery Leave Management",

                        description =
                            "Approve or reject recovery leave requests",

                        icon = Icons.Default.EventAvailable,

                        isDark = isDark
                    ) {

                        currentScreen = "recovery_management"
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LeaveAdminCard(
                        title = "Holiday Management",

                        description =
                            "Manage company holidays",

                        icon = Icons.Default.CalendarMonth,

                        isDark = isDark
                    ) {

                        currentScreen = "holiday_management"
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveAdminCard(
    title: String,
    description: String,
    icon: ImageVector,
    isDark: Boolean,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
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

        Row(
            modifier = Modifier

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

                .padding(20.dp),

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

            Spacer(modifier = Modifier.width(16.dp))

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

                Spacer(modifier = Modifier.height(5.dp))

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
        }
    }
}