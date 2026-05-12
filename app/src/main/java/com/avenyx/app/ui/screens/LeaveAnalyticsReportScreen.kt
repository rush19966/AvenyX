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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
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
import com.avenyx.app.ui.reports.LeaveAnalyticsPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class LeaveAnalyticsItem(

    val staffName: String = "",

    val leaveType: String = "",

    val status: String = "",

    val reason: String = ""
)

@Composable
fun LeaveAnalyticsReportScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    var records by remember {
        mutableStateOf(listOf<LeaveAnalyticsItem>())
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

                        LeaveAnalyticsItem(

                            staffName =
                                it.getString("staffName")
                                    ?: "Unknown",

                            leaveType =
                                it.getString("leaveType")
                                    ?: "General",

                            status =
                                it.getString("status")
                                    ?: "pending",

                            reason =
                                it.getString("reason")
                                    ?: ""
                        )
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val approved =
        records.count {
            it.status.equals("approved", true)
        }

    val rejected =
        records.count {
            it.status.equals("rejected", true)
        }

    val pending =
        records.count {
            it.status.equals("pending", true)
        }

    val approvalRate =
        if (records.isNotEmpty())
            ((approved.toFloat() / records.size.toFloat()) * 100).toInt()
        else
            0

    val topUsers =
        records.groupBy {
            it.staffName
        }
            .mapValues {
                it.value.size
            }
            .toList()
            .sortedByDescending {
                it.second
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
                    text = "Leave Analytics",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Executive leave intelligence & workforce analytics",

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

                        LeaveAnalyticsPdfGenerator.generate(
                            context = context,
                            items = records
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
                    title = "Approved",

                    value = approved.toString(),

                    icon = Icons.Default.CheckCircle,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Pending",

                    value = pending.toString(),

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

                    value = rejected.toString(),

                    icon = Icons.Default.Cancel,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Approval Rate",

                    value = "$approvalRate%",

                    icon = Icons.Default.Assessment,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Top Leave Usage",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(topUsers) { user ->

                    val leaveCount =
                        user.second

                    val leaveTypes =
                        records.filter {
                            it.staffName == user.first
                        }
                            .groupBy {
                                it.leaveType
                            }
                            .mapValues {
                                it.value.size
                            }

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
                                    text = user.first,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Total Leave Requests",
                                value = leaveCount.toString()
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = "Leave Distribution",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            leaveTypes.forEach {

                                AnalyticsRow(
                                    label = it.key,
                                    value = "${it.value}"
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