package com.avenyx.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.LeaveApprovalIntelligencePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.roundToInt
import com.avenyx.app.ui.theme.dashboardGradient

data class LeaveApprovalModel(

    val staffName: String = "",

    val status: String = "",

    val requestTime: Long = 0,

    val approvedTime: Long = 0
)

@Composable
fun LeaveApprovalIntelligenceScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    var records by remember {
        mutableStateOf(listOf<LeaveApprovalModel>())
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

                        LeaveApprovalModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            status =
                                it.getString("status")
                                    ?: "pending",

                            requestTime =
                                it.getLong("requestedAt")
                                    ?: 0,

                            approvedTime =
                                it.getLong("approvedAt")
                                    ?: 0
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val approved =
        records.filter {
            it.status.equals("approved", true)
        }

    val rejected =
        records.filter {
            it.status.equals("rejected", true)
        }

    val pending =
        records.filter {
            it.status.equals("pending", true)
        }

    val validApprovals =
        approved.filter {

            it.approvedTime > it.requestTime &&
                    it.requestTime > 0
        }

    val avgApprovalHours =
        if (validApprovals.isNotEmpty()) {

            validApprovals.map {

                val hours =
                    ((it.approvedTime - it.requestTime)
                            / (1000 * 60 * 60)).toFloat()

                if (hours in 0f..168f)
                    hours
                else
                    0f

            }.average().roundToInt()

        } else 0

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
                    text = "Leave Approval Intelligence",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Approval efficiency & leave processing analytics",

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

                        LeaveApprovalIntelligencePdfGenerator.generate(
                            context,
                            records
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
                    title = "Approved",

                    value = approved.size.toString(),

                    icon = Icons.Default.CheckCircle,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Pending",

                    value = pending.size.toString(),

                    icon = Icons.Default.Pending,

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
                    title = "Rejected",

                    value = rejected.size.toString(),

                    icon = Icons.Default.Cancel,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Avg Approval",

                    value = "${avgApprovalHours}h",

                    icon = Icons.Default.Schedule,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Approval Processing Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(records.sortedByDescending {
                    it.requestTime
                }) { item ->

                    val approvalHours =
                        if (
                            item.approvedTime > 0 &&
                            item.requestTime > 0
                        ) {

                            ((item.approvedTime - item.requestTime)
                                    / (1000 * 60 * 60))

                        } else 0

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

                            Text(
                                text = item.staffName,

                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AnalyticsRow(
                                label = "Status",
                                value = item.status.uppercase()
                            )

                            AnalyticsRow(
                                label = "Processing Time",
                                value =
                                    if (item.status == "approved")
                                        "$approvalHours hours"
                                    else
                                        "-"
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {

                                    Text(
                                        item.status.uppercase()
                                    )
                                },

                                colors =
                                    AssistChipDefaults.assistChipColors(

                                        containerColor =

                                            when (item.status) {

                                                "approved" ->
                                                    Color(0xFF4CAF50)
                                                        .copy(alpha = 0.12f)

                                                "rejected" ->
                                                    Color.Red
                                                        .copy(alpha = 0.12f)

                                                else ->
                                                    Color(0xFFFF9800)
                                                        .copy(alpha = 0.12f)
                                            },

                                        labelColor =

                                            when (item.status) {

                                                "approved" ->
                                                    Color(0xFF4CAF50)

                                                "rejected" ->
                                                    Color.Red

                                                else ->
                                                    Color(0xFFFF9800)
                                            }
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