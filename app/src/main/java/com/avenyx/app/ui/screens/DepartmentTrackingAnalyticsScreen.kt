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
import com.avenyx.app.ui.reports.DepartmentTrackingAnalyticsPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class DepartmentTrackingModel(

    val department: String = "",

    val staffName: String = "",

    val siteName: String = "",

    val checkedOutAt: Long = 0
)

data class DepartmentTrackingItem(

    val department: String = "",

    val totalVisits: Int = 0,

    val uniqueStaff: Int = 0
)

@Composable
fun DepartmentTrackingAnalyticsScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var records by remember {
        mutableStateOf(listOf<DepartmentTrackingModel>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("staff_locations")
            .get()

            .addOnSuccessListener { trackingResult ->

                firestore.collection("users")
                    .get()

                    .addOnSuccessListener { usersResult ->

                        val userDepartments =
                            usersResult.documents.associate {

                                it.id to
                                        (
                                                it.getString("department")
                                                    ?: "General"
                                                )
                            }

                        records =
                            trackingResult.documents.map {

                                val userId =
                                    it.getString("userId")
                                        ?: ""

                                DepartmentTrackingModel(

                                    department =
                                        userDepartments[userId]
                                            ?: "General",

                                    staffName =
                                        it.getString("staffName")
                                            ?: "Unknown",

                                    siteName =
                                        it.getString("siteName")
                                            ?: "Unknown Site",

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

            .addOnFailureListener {

                loading = false
            }
    }

    val totalDepartments =
        records.map {
            it.department
        }.distinct().size

    val totalAttendance =
        records.size

    val completedSessions =
        records.count {
            it.checkedOutAt > 0
        }

    val activeSites =
        records.map {
            it.siteName
        }.distinct().size

    val analytics =
        records.groupBy {
            it.department
        }
            .mapValues { entry ->

                Triple(

                    entry.value.size,

                    entry.value.map {
                        it.staffName
                    }.distinct().size,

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
        analytics.map {

            DepartmentTrackingItem(

                department = it.first,

                totalVisits = it.second.first,

                uniqueStaff = it.second.second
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
                    text = "Department Analytics",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Department workforce intelligence & attendance analytics",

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

                        DepartmentTrackingAnalyticsPdfGenerator.generate(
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
                    title = "Departments",

                    value = totalDepartments.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Attendance",

                    value = totalAttendance.toString(),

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
                    title = "Completed",

                    value = completedSessions.toString(),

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

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Department Workforce Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn {

                items(analytics) { department ->

                    val attendance =
                        department.second.first

                    val staff =
                        department.second.second

                    val sites =
                        department.second.third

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
                                label = "Attendance Records",
                                value = attendance.toString()
                            )

                            AnalyticsRow(
                                label = "Active Staff",
                                value = staff.toString()
                            )

                            AnalyticsRow(
                                label = "Sites Covered",
                                value = sites.toString()
                            )

                            val topStaff =
                                records.filter {
                                    it.department == department.first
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
                                text = "Top Active Staff",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            topStaff.forEach {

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