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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.TechnicianActivityPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class TechnicianActivityModel(

    val staffName: String = "",

    val siteName: String = "",

    val checkedOutAt: Long = 0,

    val timestamp: Long = 0
)

data class TechnicianActivityItem(

    val staffName: String = "",

    val totalVisits: Int = 0,

    val sitesCovered: Int = 0
)

@Composable
fun TechnicianActivityReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var records by remember {
        mutableStateOf(listOf<TechnicianActivityModel>())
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

                        TechnicianActivityModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site",

                            checkedOutAt =
                                it.getLong("checkedOutAt")
                                    ?: 0,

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

    val technicians =
        records.map {
            it.staffName
        }.distinct()

    val activeSites =
        records.map {
            it.siteName
        }.distinct().size

    val completedSessions =
        records.count {
            it.checkedOutAt > 0
        }

    val totalVisits =
        records.size

    val technicianAnalytics =
        technicians.map { technician ->

            val technicianRecords =
                records.filter {
                    it.staffName == technician
                }

            val visits =
                technicianRecords.size

            val sitesVisited =
                technicianRecords.map {
                    it.siteName
                }.distinct().size

            val completed =
                technicianRecords.count {
                    it.checkedOutAt > 0
                }

            Triple(
                technician,
                visits,
                Pair(
                    sitesVisited,
                    completed
                )
            )
        }
            .sortedByDescending {
                it.second
            }

    val pdfItems =
        technicianAnalytics.map {

            TechnicianActivityItem(

                staffName = it.first,

                totalVisits = it.second,

                sitesCovered = it.third.first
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
                    text = "Technician Activity",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Technician movement & workforce activity analytics",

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

                        TechnicianActivityPdfGenerator.generate(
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
                    title = "Techs",

                    value = technicians.size.toString(),

                    icon = Icons.Default.Person,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Sites",

                    value = activeSites.toString(),

                    icon = Icons.Default.LocationOn,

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
                    title = "Visits",

                    value = totalVisits.toString(),

                    icon = Icons.Default.Assessment,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Completed",

                    value = completedSessions.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Technician Workforce Analytics",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(technicianAnalytics) { technician ->

                    val name =
                        technician.first

                    val visits =
                        technician.second

                    val sitesVisited =
                        technician.third.first

                    val completed =
                        technician.third.second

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
                                    text = name,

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
                                label = "Sites Visited",
                                value = sitesVisited.toString()
                            )

                            AnalyticsRow(
                                label = "Completed Sessions",
                                value = completed.toString()
                            )

                            val topSites =
                                records.filter {
                                    it.staffName == name
                                }
                                    .groupBy {
                                        it.siteName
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
                                text = "Top Sites",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            topSites.forEach {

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