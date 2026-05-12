package com.avenyx.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import com.avenyx.app.ui.reports.InventoryUsagePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class InventoryUsageRequest(

    val itemName: String = "",

    val requestedBy: String = "",

    val siteName: String = "",

    val priority: String = "",

    val quantity: Long = 0,

    val status: String = ""
)

data class InventoryUsageModel(

    val itemName: String = "",

    val department: String = "",

    val totalRequests: Int = 0,

    val totalQuantity: Long = 0
)

@Composable
fun InventoryUsageReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var requests by remember {
        mutableStateOf(listOf<InventoryUsageRequest>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_requests")
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        InventoryUsageRequest(

                            itemName =
                                it.getString("itemName")
                                    ?: "",

                            requestedBy =
                                it.getString("requestedBy")
                                    ?: "",

                            siteName =
                                it.getString("siteName")
                                    ?: "",

                            priority =
                                it.getString("priority")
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

    val totalRequests =
        requests.size

    val approvedRequests =
        requests.count {
            it.status == "approved"
        }

    val pendingRequests =
        requests.count {
            it.status == "pending"
        }

    val totalQuantity =
        requests.sumOf {
            it.quantity
        }

    val usageModels =

        requests.groupBy {
            it.itemName
        }
            .map {

                InventoryUsageModel(

                    itemName = it.key,

                    department = "General",

                    totalRequests =
                        it.value.size,

                    totalQuantity =
                        it.value.sumOf { req ->
                            req.quantity
                        }
                )
            }

    val topItems =
        requests.groupBy {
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
            .take(5)

    val topRequesters =
        requests.groupBy {
            it.requestedBy
        }
            .mapValues {
                it.value.size
            }
            .toList()
            .sortedByDescending {
                it.second
            }
            .take(5)

    val topSites =
        requests.groupBy {
            it.siteName
        }
            .mapValues {
                it.value.size
            }
            .toList()
            .sortedByDescending {
                it.second
            }
            .take(5)

    val criticalRequests =
        requests.count {
            it.priority.equals(
                "Critical",
                true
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
                    text = "Inventory Usage Report",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Inventory consumption & operational analytics",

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

                        InventoryUsagePdfGenerator.generate(
                            context = context,
                            items = usageModels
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
                    title = "Requests",

                    value = totalRequests.toString(),

                    icon = Icons.Default.Inventory,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Approved",

                    value = approvedRequests.toString(),

                    icon = Icons.Default.Assessment,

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
                    title = "Pending",

                    value = pendingRequests.toString(),

                    icon = Icons.Default.PriorityHigh,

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

            LazyColumn {

                // TOP ITEMS
                item {

                    AnalyticsSectionCard(
                        title = "Top Requested Inventory",
                        icon = Icons.Default.Inventory
                    ) {

                        topItems.forEach {

                            AnalyticsRow(
                                label = it.first,
                                value = "${it.second} units"
                            )
                        }
                    }
                }

                // TOP REQUESTERS
                item {

                    AnalyticsSectionCard(
                        title = "Top Requesters",
                        icon = Icons.Default.Person
                    ) {

                        topRequesters.forEach {

                            AnalyticsRow(
                                label = it.first,
                                value = "${it.second} requests"
                            )
                        }
                    }
                }

                // TOP SITES
                item {

                    AnalyticsSectionCard(
                        title = "Top Site Consumption",
                        icon = Icons.Default.Business
                    ) {

                        topSites.forEach {

                            AnalyticsRow(
                                label = it.first,
                                value = "${it.second} requests"
                            )
                        }
                    }
                }

                // PRIORITY ANALYTICS
                item {

                    AnalyticsSectionCard(
                        title = "Priority Analytics",
                        icon = Icons.Default.PriorityHigh
                    ) {

                        AnalyticsRow(
                            label = "Critical Requests",
                            value = criticalRequests.toString()
                        )

                        AnalyticsRow(
                            label = "High Priority",
                            value =
                                requests.count {
                                    it.priority == "High"
                                }.toString()
                        )

                        AnalyticsRow(
                            label = "Medium Priority",
                            value =
                                requests.count {
                                    it.priority == "Medium"
                                }.toString()
                        )

                        AnalyticsRow(
                            label = "Low Priority",
                            value =
                                requests.count {
                                    it.priority == "Low"
                                }.toString()
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun AnalyticsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
            .fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(5.dp)
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFF00C6A7)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}