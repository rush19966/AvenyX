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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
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
import com.avenyx.app.ui.reports.AttendanceSummaryPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class AttendanceSummaryModel(

    val staffName: String = "",

    val checkedOutAt: Long = 0,

    val timestamp: Long = 0,

    val siteName: String = ""
)

data class AttendanceSummaryItem(

    val staffName: String = "",

    val totalSessions: Int = 0,

    val completedSessions: Int = 0
)

@Composable
fun AttendanceSummaryReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var records by remember {
        mutableStateOf(listOf<AttendanceSummaryModel>())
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

                        AttendanceSummaryModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            checkedOutAt =
                                it.getLong("checkedOutAt")
                                    ?: 0,

                            timestamp =
                                it.getLong("timestamp")
                                    ?: 0,

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site"
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val totalAttendance =
        records.size

    val uniqueStaff =
        records.map {
            it.staffName
        }.distinct().size

    val completedSessions =
        records.count {
            it.checkedOutAt > 0
        }

    val activeSites =
        records.map {
            it.siteName
        }.distinct().size

    val attendanceAnalytics =
        records.groupBy {
            it.staffName
        }
            .mapValues { entry ->

                Triple(

                    entry.value.size,

                    entry.value.count {
                        it.checkedOutAt > 0
                    },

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
        attendanceAnalytics.map {

            AttendanceSummaryItem(

                staffName = it.first,

                totalSessions = it.second.first,

                completedSessions = it.second.second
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
                    text = "Attendance Summary",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Attendance compliance & workforce overview",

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

                        AttendanceSummaryPdfGenerator.generate(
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

            // SUMMARY CARDS
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                ReportSummaryCard(
                    title = "Attendance",

                    value = totalAttendance.toString(),

                    icon = Icons.Default.Assessment,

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
                    title = "Completed",

                    value = completedSessions.toString(),

                    icon = Icons.Default.CheckCircle,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Sites",

                    value = activeSites.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Attendance Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(attendanceAnalytics) { staff ->

                    val attendance =
                        staff.second.first

                    val completed =
                        staff.second.second

                    val sites =
                        staff.second.third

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
                                    text = staff.first,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Attendance Records",
                                value = attendance.toString()
                            )

                            AnalyticsRow(
                                label = "Completed Sessions",
                                value = completed.toString()
                            )

                            AnalyticsRow(
                                label = "Sites Covered",
                                value = sites.toString()
                            )

                            val completionRate =
                                if (attendance > 0)
                                    ((completed.toFloat() / attendance.toFloat()) * 100).toInt()
                                else
                                    0

                            AnalyticsRow(
                                label = "Completion Rate",
                                value = "$completionRate%"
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