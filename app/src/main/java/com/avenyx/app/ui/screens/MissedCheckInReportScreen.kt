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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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
import com.avenyx.app.ui.reports.MissedCheckInReportPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.avenyx.app.ui.theme.dashboardGradient

data class MissedCheckInModel(

    val staffName: String = "",

    val siteName: String = "",

    val checkedIn: Boolean = false,

    val checkedOutAt: Long = 0,

    val timestamp: Long = 0
)

data class MissedCheckInItem(

    val staffName: String = "",

    val department: String = "General",

    val siteName: String = ""
)

@Composable
fun MissedCheckInReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var records by remember {
        mutableStateOf(listOf<MissedCheckInModel>())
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

                        MissedCheckInModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site",

                            checkedIn =
                                it.getBoolean("checkedIn")
                                    ?: false,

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

    val incompleteSessions =
        records.filter {
            it.checkedOutAt == 0L
        }

    val uniqueStaff =
        incompleteSessions.map {
            it.staffName
        }.distinct().size

    val affectedSites =
        incompleteSessions.map {
            it.siteName
        }.distinct().size

    val analytics =
        incompleteSessions.groupBy {
            it.staffName
        }
            .mapValues { entry ->

                Pair(

                    entry.value.size,

                    entry.value.map {
                        it.siteName
                    }.distinct().size
                )
            }
            .toList()
            .sortedByDescending {
                it.second.first
            }

    val pdfItems =
        incompleteSessions.map {

            MissedCheckInItem(

                staffName = it.staffName,

                department = "General",

                siteName = it.siteName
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
                    text = "Missed Check-In Report",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Attendance compliance & incomplete session analytics",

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

                        MissedCheckInReportPdfGenerator.generate(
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
                    title = "Incomplete",

                    value = incompleteSessions.size.toString(),

                    icon = Icons.Default.Warning,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Staff",

                    value = uniqueStaff.toString(),

                    icon = Icons.Default.Person,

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
                    title = "Sites",

                    value = affectedSites.toString(),

                    icon = Icons.Default.LocationOn,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Compliance",

                    value =
                        if (records.isNotEmpty())
                            "${(((records.size - incompleteSessions.size).toFloat() / records.size.toFloat()) * 100).toInt()}%"
                        else
                            "0%",

                    icon = Icons.Default.Assessment,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Attendance Compliance Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(incompleteSessions) { item ->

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
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.Red
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = item.staffName,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Site",
                                value = item.siteName
                            )

                            AnalyticsRow(
                                label = "Check-In Time",
                                value =
                                    SimpleDateFormat(
                                        "dd MMM yyyy hh:mm a",
                                        Locale.getDefault()
                                    ).format(
                                        Date(item.timestamp)
                                    )
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {
                                    Text("Incomplete Session")
                                },

                                colors =
                                    AssistChipDefaults.assistChipColors(

                                        containerColor =
                                            Color.Red.copy(alpha = 0.12f),

                                        labelColor =
                                            Color.Red
                                    )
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