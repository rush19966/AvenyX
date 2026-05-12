package com.avenyx.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.avenyx.app.ui.reports.LowStockPdfGenerator
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import com.avenyx.app.ui.theme.dashboardGradient

data class LowStockItem(

    val itemName: String = "",

    val department: String = "",

    val category: String = "",

    val quantity: Long = 0,

    val minimumStock: Long = 0,

    val unit: String = ""
)

@Composable
fun LowStockReportScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var items by remember {
        mutableStateOf(listOf<LowStockItem>())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var exporting by remember {
        mutableStateOf(false)
    }

    var generatedFile by remember {
        mutableStateOf<File?>(null)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_items")
            .get()

            .addOnSuccessListener { result ->

                items =
                    result.documents.mapNotNull {

                        val quantity =
                            it.getLong("quantity") ?: 0

                        val minimum =
                            it.getLong("minimumStock") ?: 0

                        if (quantity <= minimum) {

                            LowStockItem(

                                itemName =
                                    it.getString("itemName")
                                        ?: "",

                                department =
                                    it.getString("department")
                                        ?: "General",

                                category =
                                    it.getString("category")
                                        ?: "",

                                quantity = quantity,

                                minimumStock = minimum,

                                unit =
                                    it.getString("unit")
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

    val criticalItems =
        items.count {
            it.quantity == 0L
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
                .height(170.dp)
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
                    text = "Low Stock Report",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    color = Color.White
                )

                Text(
                    text =
                        "Inventory shortages & critical stock alerts",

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

                    exporting = true

                    try {

                        val file =
                            LowStockPdfGenerator.generate(
                                context,
                                items
                            )

                        generatedFile = file

                        Toast.makeText(
                            context,
                            "Executive PDF Report Generated",
                            Toast.LENGTH_LONG
                        ).show()

                        val uri: Uri =
                            FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                file
                            )

                        val openIntent =
                            Intent(Intent.ACTION_VIEW).apply {

                                setDataAndType(
                                    uri,
                                    "application/pdf"
                                )

                                flags =
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                            }

                        context.startActivity(openIntent)

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "Failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    exporting = false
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

                    if (exporting)
                        "Generating PDF..."
                    else
                        "Generate Executive PDF Report"
                )
            }

            // SHARE BUTTON
            generatedFile?.let { file ->

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(

                    onClick = {

                        val uri =
                            FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                file
                            )

                        val shareIntent =
                            Intent(Intent.ACTION_SEND).apply {

                                type = "application/pdf"

                                putExtra(
                                    Intent.EXTRA_STREAM,
                                    uri
                                )

                                addFlags(
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            }

                        context.startActivity(

                            Intent.createChooser(
                                shareIntent,
                                "Share Executive Report"
                            )
                        )
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(56.dp),

                    shape = RoundedCornerShape(18.dp)
                ) {

                    Icon(
                        Icons.Default.Share,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text("Share PDF Report")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SUMMARY CARDS
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ReportSummaryCard(
                    title = "Low Stock",

                    value = items.size.toString(),

                    icon = Icons.Default.Inventory,

                    modifier = Modifier.weight(1f)
                )

                ReportSummaryCard(
                    title = "Critical",

                    value = criticalItems.toString(),

                    icon = Icons.Default.Warning,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Inventory Intelligence",

                style = MaterialTheme.typography.titleLarge,

                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {

                items(items) { item ->

                    Card(
                        modifier = Modifier
                            .padding(
                                horizontal = 16.dp,
                                vertical = 6.dp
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
                                    Icons.Default.Warning,
                                    contentDescription = null,

                                    tint =
                                        if (item.quantity == 0L)
                                            Color.Red
                                        else
                                            Color(0xFFFF9800)
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = item.itemName,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text =
                                    "Department: ${item.department}"
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "Category: ${item.category}"
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "Current Stock: ${item.quantity} ${item.unit}"
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "Minimum Required: ${item.minimumStock}"
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            AssistChip(
                                onClick = {},

                                label = {

                                    Text(

                                        if (item.quantity == 0L)
                                            "Critical Out Of Stock"
                                        else
                                            "Low Stock"
                                    )
                                },

                                colors =
                                    AssistChipDefaults.assistChipColors(

                                        containerColor =

                                            if (item.quantity == 0L)
                                                Color.Red.copy(alpha = 0.12f)
                                            else
                                                Color(0xFFFF9800)
                                                    .copy(alpha = 0.12f),

                                        labelColor =

                                            if (item.quantity == 0L)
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