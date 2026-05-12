package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.roundToInt
import com.avenyx.app.ui.theme.dashboardGradient

data class EmployeePerformanceModel(

    val staffName: String = "",

    val siteName: String = "",

    val checkedInAt: Long = 0,

    val checkedOutAt: Long = 0
)

@Composable
fun EmployeePerformanceIntelligenceScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var records by remember {
        mutableStateOf(listOf<EmployeePerformanceModel>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("staff_locations")
            .get()

            .addOnSuccessListener { result ->

                records =
                    result.documents.map {

                        EmployeePerformanceModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site",

                            checkedInAt =
                                it.getLong("checkedInAt")
                                    ?: 0,

                            checkedOutAt =
                                it.getLong("checkedOutAt")
                                    ?: 0
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val analytics =
        records.groupBy {
            it.staffName
        }
            .mapValues { entry ->

                val totalVisits =
                    entry.value.size

                val uniqueSites =
                    entry.value.map {
                        it.siteName
                    }.distinct().size

                val totalHours =
                    entry.value.sumOf {

                        if (
                            it.checkedOutAt > it.checkedInAt &&
                            it.checkedInAt > 0
                        ) {

                            val hours =
                                ((it.checkedOutAt - it.checkedInAt)
                                        / (1000 * 60 * 60)).toInt()

                            if (hours in 0..24)
                                hours
                            else
                                0

                        } else {
                            0
                        }
                    }

                Triple(
                    totalVisits,
                    uniqueSites,
                    totalHours
                )
            }
            .toList()
            .sortedByDescending {
                it.second.third
            }

    val topPerformer =
        analytics.firstOrNull()?.first ?: "-"

    val totalWorkHours =
        analytics.sumOf {
            it.second.third
        }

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
                .height(140.dp)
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
                    .padding(20.dp)
            ) {

                Text(
                    text = "Employee Performance Intelligence",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Operational activity rankings & workforce productivity",

                    color =
                        Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (loading) {

            Box(
                modifier = Modifier.fillMaxSize(),

                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else {

            Spacer(modifier = Modifier.height(14.dp))

            // SUMMARY
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                ReportSummaryCard(
                    title = "Top Performer",

                    value = topPerformer,

                    icon = Icons.Default.Person,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Work Hours",

                    value = totalWorkHours.toString(),

                    icon = Icons.Default.Schedule,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Workforce Productivity Rankings",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(analytics) { item ->

                    val avgHours =
                        if (item.second.first > 0)
                            (item.second.third.toFloat()
                                    / item.second.first.toFloat()).roundToInt()
                        else
                            0

                    Card(
                        modifier = Modifier
                            .padding(
                                horizontal = 16.dp,
                                vertical = 5.dp
                            )
                            .fillMaxWidth(),

                        shape = RoundedCornerShape(18.dp),

                        elevation =
                            CardDefaults.cardElevation(4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF00C6A7)
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = item.first,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Site Visits",
                                value = item.second.first.toString()
                            )

                            AnalyticsRow(
                                label = "Sites Covered",
                                value = item.second.second.toString()
                            )

                            AnalyticsRow(
                                label = "Total Work Hours",
                                value = item.second.third.toString()
                            )

                            AnalyticsRow(
                                label = "Average Hours Per Visit",
                                value = "$avgHours hrs"
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {

                                    Text(
                                        when {

                                            item.second.third >= 100 ->
                                                "Elite Workforce Activity"

                                            item.second.third >= 50 ->
                                                "High Workforce Activity"

                                            else ->
                                                "Normal Workforce Activity"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}