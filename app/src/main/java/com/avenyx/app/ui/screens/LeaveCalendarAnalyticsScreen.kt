package com.avenyx.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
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
import com.avenyx.app.ui.reports.LeaveCalendarIntelligencePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.avenyx.app.ui.theme.dashboardGradient

data class LeaveCalendarModel(

    val staffName: String = "",

    val leaveDate: Long = 0,

    val leaveType: String = "",

    val status: String = ""
)

data class LeaveCalendarItem(

    val staffName: String = "",

    val leaveType: String = "",

    val startDate: String = "",

    val endDate: String = "",

    val status: String = ""
)

@Composable
fun LeaveCalendarAnalyticsScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    var records by remember {
        mutableStateOf(listOf<LeaveCalendarModel>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("leave_requests")
            .get()

            .addOnSuccessListener { result ->

                records =
                    result.documents.map {

                        LeaveCalendarModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            leaveDate =
                                it.getLong("startDate")
                                    ?: 0,

                            leaveType =
                                it.getString("leaveType")
                                    ?: "General",

                            status =
                                it.getString("status")
                                    ?: "pending"
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val approvedLeaves =
        records.filter {
            it.status.equals("approved", true)
        }

    val groupedDates =
        approvedLeaves.groupBy {

            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            ).format(Date(it.leaveDate))
        }

    val conflictDates =
        groupedDates.filter {
            it.value.size >= 2
        }

    val highRiskDates =
        groupedDates.filter {
            it.value.size >= 4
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
                    text = "Leave Calendar Intelligence",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Operational manpower conflict & leave overlap analytics",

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

                        val pdfItems = records.map {

                            LeaveCalendarItem(

                                staffName =
                                    it.staffName,

                                leaveType =
                                    it.leaveType,

                                startDate =
                                    SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault()
                                    ).format(
                                        Date(it.leaveDate)
                                    ),

                                endDate =
                                    SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault()
                                    ).format(
                                        Date(it.leaveDate)
                                    ),

                                status =
                                    it.status
                            )
                        }

                        LeaveCalendarIntelligencePdfGenerator.generate(
                            context,
                            pdfItems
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
                        containerColor =
                            Color(0xFF00C6A7)
                    )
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
                    title = "Conflict Days",

                    value = conflictDates.size.toString(),

                    icon = Icons.Default.Warning,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "High Risk",

                    value = highRiskDates.size.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Operational Leave Conflict Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(conflictDates.toList()) { entry ->

                    val date =
                        entry.first

                    val leaves =
                        entry.second

                    val highRisk =
                        leaves.size >= 4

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
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,

                                    tint =
                                        if (highRisk)
                                            Color.Red
                                        else
                                            Color(0xFFFF9800)
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = date,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Leave Requests",
                                value = leaves.size.toString()
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = "Affected Staff",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            leaves.forEach {

                                AnalyticsRow(
                                    label = it.staffName,
                                    value = it.leaveType
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {

                                    Text(

                                        if (highRisk)
                                            "High Operational Risk"
                                        else
                                            "Leave Conflict Detected"
                                    )
                                },

                                colors =
                                    AssistChipDefaults.assistChipColors(

                                        containerColor =

                                            if (highRisk)
                                                Color.Red.copy(alpha = 0.12f)
                                            else
                                                Color(0xFFFF9800)
                                                    .copy(alpha = 0.12f),

                                        labelColor =

                                            if (highRisk)
                                                Color.Red
                                            else
                                                Color(0xFFFF9800)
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