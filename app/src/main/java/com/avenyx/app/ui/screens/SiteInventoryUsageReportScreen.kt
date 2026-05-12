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
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.SiteInventoryUsagePdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class SiteInventoryUsageModel(

    val siteName: String = "",

    val itemName: String = "",

    val quantity: Long = 0,

    val status: String = ""
)

data class SiteInventoryUsageItem(

    val siteName: String = "",

    val totalRequests: Int = 0,

    val totalQuantity: Long = 0
)

@Composable
fun SiteInventoryUsageReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var requests by remember {
        mutableStateOf(listOf<SiteInventoryUsageModel>())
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

                        SiteInventoryUsageModel(

                            siteName =
                                it.getString("siteName")
                                    ?: "Unknown Site",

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

    val totalSites =
        requests.map {
            it.siteName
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

    val siteAnalytics =
        requests.groupBy {
            it.siteName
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
        siteAnalytics.map {

            SiteInventoryUsageItem(

                siteName = it.first,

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
                    text = "Site Inventory Usage",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Project inventory consumption analytics",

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

                        SiteInventoryUsagePdfGenerator.generate(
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
                    title = "Sites",

                    value = totalSites.toString(),

                    icon = Icons.Default.Business,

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

                    icon = Icons.Default.LocationOn,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Project Consumption Intelligence",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {

                items(siteAnalytics) { site ->

                    val requestCount =
                        site.second.first

                    val quantityUsed =
                        site.second.second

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
                                    Icons.Default.Business,
                                    contentDescription = null,
                                    tint = Color(0xFF00C6A7)
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = site.first,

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
                                    it.siteName == site.first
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