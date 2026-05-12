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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.DepartmentInventoryAnalyticsPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class DepartmentInventoryRequest(

    val department: String = "",

    val itemName: String = "",

    val quantity: Long = 0,

    val status: String = ""
)

data class DepartmentInventoryAnalyticsItem(

    val department: String = "",

    val totalRequests: Int = 0,

    val totalQuantity: Long = 0
)

@Composable
fun DepartmentInventoryAnalyticsScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var requests by remember {
        mutableStateOf(listOf<DepartmentInventoryRequest>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_requests")
            .get()

            .addOnSuccessListener { requestResult ->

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

                        requests =
                            requestResult.documents.map {

                                val userId =
                                    it.getString("requestedById")
                                        ?: ""

                                DepartmentInventoryRequest(

                                    department =
                                        userDepartments[userId]
                                            ?: "General",

                                    itemName =
                                        it.getString("itemName")
                                            ?: "",

                                    quantity =
                                        it.getLong("quantity")
                                            ?: 0,

                                    status =
                                        it.getString("status")
                                            ?: ""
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
        requests.map {
            it.department
        }.distinct().size

    val totalRequests =
        requests.size

    val approvedRequests =
        requests.count {
            it.status.equals("approved", true)
        }

    val totalQuantity =
        requests.sumOf {
            it.quantity
        }

    val departmentAnalytics =
        requests.groupBy {
            it.department
        }
            .mapValues { entry ->

                val totalQty =
                    entry.value.sumOf {
                        it.quantity
                    }

                Pair(
                    entry.value.size,
                    totalQty
                )
            }
            .toList()
            .sortedByDescending {
                it.second.second
            }

    val pdfItems =
        departmentAnalytics.map {

            DepartmentInventoryAnalyticsItem(

                department = it.first,

                totalRequests = it.second.first,

                totalQuantity = it.second.second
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
                .height(160.dp)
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
                        "Department inventory intelligence & procurement analytics",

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

                        DepartmentInventoryAnalyticsPdfGenerator.generate(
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

            Spacer(modifier = Modifier.height(18.dp))

            // SUMMARY CARDS
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ReportSummaryCard(
                    title = "Departments",

                    value = totalDepartments.toString(),

                    icon = Icons.Default.Groups,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Requests",

                    value = totalRequests.toString(),

                    icon = Icons.Default.Inventory,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ReportSummaryCard(
                    title = "Approved",

                    value = approvedRequests.toString(),

                    icon = Icons.Default.Assessment,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Qty Used",

                    value = totalQuantity.toString(),

                    icon = Icons.Default.Business,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Department Consumption Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {

                items(departmentAnalytics) { department ->

                    val requestCount =
                        department.second.first

                    val quantityUsed =
                        department.second.second

                    Card(
                        modifier = Modifier
                            .padding(
                                horizontal = 16.dp,
                                vertical = 6.dp
                            )
                            .fillMaxWidth(),

                        shape = RoundedCornerShape(18.dp),

                        elevation =
                            CardDefaults.cardElevation(4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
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
                                    modifier = Modifier.width(10.dp)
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
                                label = "Total Requests",
                                value = requestCount.toString()
                            )

                            AnalyticsRow(
                                label = "Total Quantity Used",
                                value = quantityUsed.toString()
                            )

                            val topItems =
                                requests.filter {
                                    it.department == department.first
                                }
                                    .groupBy {
                                        it.itemName
                                    }
                                    .mapValues {
                                        it.value.sumOf { req ->
                                            req.quantity
                                        }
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
                                text = "Top Inventory Used",

                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            topItems.forEach {

                                AnalyticsRow(
                                    label = it.first,
                                    value = "${it.second} units"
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