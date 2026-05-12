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
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.DepartmentLeavePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class DepartmentLeaveItem(

    val department: String = "",

    val staffName: String = "",

    val status: String = "",

    val leaveType: String = ""
)

@Composable
fun DepartmentLeaveReportScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    var records by remember {
        mutableStateOf(listOf<DepartmentLeaveItem>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("leave_requests")
            .get()

            .addOnSuccessListener { leaveResult ->

                firestore.collection("users")
                    .get()

                    .addOnSuccessListener { userResult ->

                        val userDepartments =
                            userResult.documents.associate {

                                val name =
                                    it.getString("name")
                                        ?: ""

                                name to
                                        (
                                                it.getString("department")
                                                    ?: "General"
                                                )
                            }

                        records =
                            leaveResult.documents.map {

                                val staffName =
                                    it.getString("staffName")
                                        ?: "Unknown"

                                DepartmentLeaveItem(

                                    department =
                                        userDepartments[staffName]
                                            ?: "General",

                                    staffName = staffName,

                                    status =
                                        it.getString("status")
                                            ?: "pending",

                                    leaveType =
                                        it.getString("leaveType")
                                            ?: "General"
                                )
                            }

                        loading = false
                    }

                    .addOnFailureListener {

                        loading = false
                    }
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val totalDepartments =
        records.map {
            it.department
        }.distinct().size

    val totalLeaves =
        records.size

    val approvedLeaves =
        records.count {
            it.status.equals("approved", true)
        }

    val pendingLeaves =
        records.count {
            it.status.equals("pending", true)
        }

    val analytics =
        records.groupBy {
            it.department
        }
            .mapValues { entry ->

                Triple(

                    entry.value.size,

                    entry.value.count {
                        it.status.equals("approved", true)
                    },

                    entry.value.map {
                        it.staffName
                    }.distinct().size
                )
            }
            .toList()
            .sortedByDescending {
                it.second.first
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
                    text = "Department Leave Report",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Department leave trends & workforce impact analytics",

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

                        DepartmentLeavePdfGenerator.generate(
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
                    title = "Departments",

                    value = totalDepartments.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Total Leaves",

                    value = totalLeaves.toString(),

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
                    title = "Approved",

                    value = approvedLeaves.toString(),

                    icon = Icons.Default.CheckCircle,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Pending",

                    value = pendingLeaves.toString(),

                    icon = Icons.Default.Pending,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Department Leave Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(analytics) { department ->

                    val total =
                        department.second.first

                    val approved =
                        department.second.second

                    val staff =
                        department.second.third

                    val approvalRate =
                        if (total > 0)
                            ((approved.toFloat() / total.toFloat()) * 100).toInt()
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
                                    Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = Color(0xFF00C6A7)
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = department.first,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            AnalyticsRow(
                                label = "Total Leave Requests",
                                value = total.toString()
                            )

                            AnalyticsRow(
                                label = "Approved Leaves",
                                value = approved.toString()
                            )

                            AnalyticsRow(
                                label = "Affected Staff",
                                value = staff.toString()
                            )

                            AnalyticsRow(
                                label = "Approval Rate",
                                value = "$approvalRate%"
                            )

                            val leaveTypes =
                                records.filter {
                                    it.department == department.first
                                }
                                    .groupBy {
                                        it.leaveType
                                    }
                                    .mapValues {
                                        it.value.size
                                    }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = "Leave Type Distribution",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            leaveTypes.forEach {

                                AnalyticsRow(
                                    label = it.key,
                                    value = it.value.toString()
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