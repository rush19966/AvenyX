package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkHistory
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
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun StaffReportsScreen(
    onBack: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    when (currentScreen) {

        "attendance_summary" -> {

            AttendanceSummaryReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "department_workforce" -> {

            DepartmentTrackingAnalyticsScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "staff_leave" -> {

            StaffLeaveHistoryAnalyticsScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "technician_activity" -> {

            TechnicianActivityReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "employee_performance" -> {

            EmployeePerformanceIntelligenceScreen(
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
                            text = "Staff Reports",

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
                                "Workforce intelligence & staff analytics",

                            color =
                                Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                ) {

                    StaffReportCard(
                        title = "Attendance Summary",

                        description =
                            "Employee attendance & workforce compliance analytics",

                        icon = Icons.Default.Assessment,

                        isDark = isDark
                    ) {

                        currentScreen = "attendance_summary"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StaffReportCard(
                        title = "Department Workforce Analytics",

                        description =
                            "Department manpower & workforce intelligence",

                        icon = Icons.Default.Groups,

                        isDark = isDark
                    ) {

                        currentScreen = "department_workforce"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StaffReportCard(
                        title = "Staff Leave Intelligence",

                        description =
                            "Employee leave behavior & attendance reliability",

                        icon = Icons.Default.Schedule,

                        isDark = isDark
                    ) {

                        currentScreen = "staff_leave"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StaffReportCard(
                        title = "Technician Activity",

                        description =
                            "Technician operational activity & site engagement",

                        icon = Icons.Default.WorkHistory,

                        isDark = isDark
                    ) {

                        currentScreen = "technician_activity"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StaffReportCard(
                        title = "Employee Performance Intelligence",

                        description =
                            "Operational activity rankings & workforce productivity",

                        icon = Icons.Default.Person,

                        isDark = isDark
                    ) {

                        currentScreen = "employee_performance"
                    }
                }
            }
        }
    }
}

@Composable
fun StaffReportCard(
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

        elevation =
            CardDefaults.cardElevation(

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
                modifier = Modifier.padding(22.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Surface(
                    shape = RoundedCornerShape(20.dp),

                    color =

                        if (isDark)

                            Color.White.copy(alpha = 0.08f)

                        else

                            MaterialTheme.colorScheme.primary
                                .copy(alpha = 0.10f)
                ) {

                    Box(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Icon(
                            icon,
                            contentDescription = null,

                            tint =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(18.dp))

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

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = description,

                        style =
                            MaterialTheme.typography.bodySmall,

                        fontFamily = JosefinSans,

                        color =
                            if (isDark)

                                Color(0xFF94A3B8)

                            else

                                Color.Gray
                    )
                }
            }
        }
    }
}