package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Warning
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
fun InventoryReportsScreen(
    onBack: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    when (currentScreen) {

        "low_stock" -> {

            LowStockReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "usage" -> {

            InventoryUsageReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "critical" -> {

            CriticalRequestsReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "site_usage" -> {

            SiteInventoryUsageReportScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "department" -> {

            DepartmentInventoryAnalyticsScreen(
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
                            null,
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp)
                    ) {

                        Text(
                            text = "Inventory Reports",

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
                                "Inventory intelligence & stock analytics",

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

                    InventoryReportCard(
                        title = "Low Stock Report",

                        description =
                            "Items below minimum stock levels",

                        icon = Icons.Default.Warning,

                        isDark = isDark
                    ) {

                        currentScreen = "low_stock"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InventoryReportCard(
                        title = "Inventory Usage Report",

                        description =
                            "Most requested and consumed inventory",

                        icon = Icons.Default.Inventory,

                        isDark = isDark
                    ) {

                        currentScreen = "usage"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InventoryReportCard(
                        title = "Site Inventory Usage",

                        description =
                            "Inventory usage by sites/projects",

                        icon = Icons.Default.Business,

                        isDark = isDark
                    ) {

                        currentScreen = "site_usage"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InventoryReportCard(
                        title = "Critical Requests Report",

                        description =
                            "High priority & critical inventory requests",

                        icon = Icons.Default.PriorityHigh,

                        isDark = isDark
                    ) {

                        currentScreen = "critical"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InventoryReportCard(
                        title = "Department Inventory Analytics",

                        description =
                            "Inventory usage by departments",

                        icon = Icons.Default.Assessment,

                        isDark = isDark
                    ) {

                        currentScreen = "department"
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryReportCard(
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