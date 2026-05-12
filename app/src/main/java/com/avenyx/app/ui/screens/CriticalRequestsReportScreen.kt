package com.avenyx.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.reports.CriticalRequestsPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

data class CriticalRequestItem(

    val itemName: String = "",

    val requestedBy: String = "",

    val siteName: String = "",

    val priority: String = "",

    val quantity: Long = 0,

    val status: String = ""
)

@Composable
fun CriticalRequestsReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var requests by remember {
        mutableStateOf(listOf<CriticalRequestItem>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_requests")
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.mapNotNull {

                        val priority =
                            it.getString("priority")
                                ?: ""

                        if (
                            priority.equals("High", true) ||
                            priority.equals("Critical", true)
                        ) {

                            CriticalRequestItem(

                                itemName =
                                    it.getString("itemName")
                                        ?: "",

                                requestedBy =
                                    it.getString("requestedBy")
                                        ?: "",

                                siteName =
                                    it.getString("siteName")
                                        ?: "",

                                priority = priority,

                                quantity =
                                    it.getLong("quantity")
                                        ?: 0,

                                status =
                                    it.getString("status")
                                        ?: ""
                            )

                        } else null
                    }

                loading = false
            }

            .addOnFailureListener {

                loading = false
            }
    }

    val totalCritical =
        requests.size

    val approved =
        requests.count {
            it.status.equals("approved", true)
        }

    val pending =
        requests.count {
            it.status.equals("pending", true)
        }

    val criticalOnly =
        requests.count {
            it.priority.equals("Critical", true)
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
                    text = "Critical Requests Report",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Operational escalation & urgent inventory tracking",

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

                        CriticalRequestsPdfGenerator.generate(
                            context = context,
                            items = requests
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
                    title = "Urgent",

                    value = totalCritical.toString(),

                    icon = Icons.Default.Warning,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Critical",

                    value = criticalOnly.toString(),

                    icon = Icons.Default.PriorityHigh,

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

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Urgent Operations Queue",

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {

                items(requests) { request ->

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
                                    Icons.Default.PriorityHigh,
                                    contentDescription = null,

                                    tint =
                                        if (
                                            request.priority.equals(
                                                "Critical",
                                                true
                                            )
                                        )
                                            Color.Red
                                        else
                                            Color(0xFFFF9800)
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = request.itemName,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AnalyticsRow(
                                label = "Requested By",
                                value = request.requestedBy
                            )

                            AnalyticsRow(
                                label = "Site",
                                value = request.siteName
                            )

                            AnalyticsRow(
                                label = "Quantity",
                                value = request.quantity.toString()
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Row {

                                AssistChip(
                                    onClick = {},

                                    label = {
                                        Text(request.priority)
                                    },

                                    colors =
                                        AssistChipDefaults.assistChipColors(

                                            containerColor =

                                                if (
                                                    request.priority.equals(
                                                        "Critical",
                                                        true
                                                    )
                                                )
                                                    Color.Red.copy(alpha = 0.12f)
                                                else
                                                    Color(0xFFFF9800)
                                                        .copy(alpha = 0.12f),

                                            labelColor =

                                                if (
                                                    request.priority.equals(
                                                        "Critical",
                                                        true
                                                    )
                                                )
                                                    Color.Red
                                                else
                                                    Color(0xFFFF9800)
                                        )
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                AssistChip(
                                    onClick = {},

                                    label = {
                                        Text(request.status)
                                    }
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