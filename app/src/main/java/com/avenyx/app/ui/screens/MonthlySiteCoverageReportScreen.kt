package com.avenyx.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.MonthlySiteCoveragePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class SiteCoverageModel(

    val siteName: String = "",

    val staffName: String = "",

    val timestamp: Long = 0
)

data class MonthlyCoverageItem(

    val siteName: String = "",

    val totalVisits: Int = 0,

    val technicians: Int = 0
)

@Composable
fun MonthlySiteCoverageReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var records by remember {
        mutableStateOf(listOf<SiteCoverageModel>())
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

                        SiteCoverageModel(

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site",

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            timestamp =
                                it.getLong("timestamp")
                                    ?: 0
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val uniqueSites =
        records.map {
            it.siteName
        }.distinct().size

    val totalVisits =
        records.size

    val technicians =
        records.map {
            it.staffName
        }.distinct().size

    val lowCoverageSites =
        records.groupBy {
            it.siteName
        }
            .count {
                it.value.size <= 2
            }

    val analytics =
        records.groupBy {
            it.siteName
        }
            .mapValues { entry ->

                Triple(

                    entry.value.size,

                    entry.value.map {
                        it.staffName
                    }.distinct().size,

                    entry.value.maxOfOrNull {
                        it.timestamp
                    } ?: 0
                )
            }
            .toList()
            .sortedByDescending {
                it.second.first
            }

    val pdfItems =
        analytics.map {

            MonthlyCoverageItem(

                siteName = it.first,

                totalVisits = it.second.first,

                technicians = it.second.second
            )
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
                    text = "Monthly Site Coverage",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Site visit frequency & SLA coverage intelligence",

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

            // PDF BUTTON
            Button(
                onClick = {

                    try {

                        MonthlySiteCoveragePdfGenerator.generate(
                            context = context,
                            items = pdfItems
                        )

                        Toast.makeText(
                            context,
                            "Executive PDF Report Generated",
                            Toast.LENGTH_LONG
                        ).show()

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "Failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00C6A7)
                    ),

                shape = RoundedCornerShape(14.dp)
            ) {

                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Generate Executive PDF Report"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SUMMARY
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                ReportSummaryCard(
                    title = "Sites",

                    value = uniqueSites.toString(),

                    icon = Icons.Default.LocationOn,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Visits",

                    value = totalVisits.toString(),

                    icon = Icons.Default.Assessment,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                ReportSummaryCard(
                    title = "Techs",

                    value = technicians.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Low Coverage",

                    value = lowCoverageSites.toString(),

                    icon = Icons.Default.Warning,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Site Coverage Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(analytics) { site ->

                    val visits =
                        site.second.first

                    val staff =
                        site.second.second

                    val lowCoverage =
                        visits <= 2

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
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF00C6A7)
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = site.first,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Total Visits",
                                value = visits.toString()
                            )

                            AnalyticsRow(
                                label = "Technicians Assigned",
                                value = staff.toString()
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {

                                    Text(

                                        if (lowCoverage)
                                            "Low Coverage Site"
                                        else
                                            "Operationally Active"
                                    )
                                },

                                colors =
                                    AssistChipDefaults.assistChipColors(

                                        containerColor =

                                            if (lowCoverage)
                                                Color.Red.copy(alpha = 0.12f)
                                            else
                                                Color(0xFF00C6A7)
                                                    .copy(alpha = 0.12f),

                                        labelColor =

                                            if (lowCoverage)
                                                Color.Red
                                            else
                                                Color(0xFF00C6A7)
                                    )
                            )

                            val topTechs =
                                records.filter {
                                    it.siteName == site.first
                                }
                                    .groupBy {
                                        it.staffName
                                    }
                                    .mapValues {
                                        it.value.size
                                    }
                                    .toList()
                                    .sortedByDescending {
                                        it.second
                                    }
                                    .take(3)

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = "Top Technicians",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            topTechs.forEach {

                                AnalyticsRow(
                                    label = it.first,
                                    value = "${it.second} visits"
                                )
                            }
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