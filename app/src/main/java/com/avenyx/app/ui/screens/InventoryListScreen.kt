package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class InventoryListModel(

    val itemName: String = "",

    val department: String = "",

    val category: String = "",

    val quantity: Long = 0,

    val minimumStock: Long = 0,

    val unit: String = ""
)

@Composable
fun InventoryListScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    var items by remember {
        mutableStateOf(listOf<InventoryListModel>())
    }

    var selectedDepartment by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_items")
            .get()

            .addOnSuccessListener { result ->

                items =
                    result.documents.map {

                        InventoryListModel(

                            itemName =
                                it.getString("itemName")
                                    ?: "",

                            department =
                                it.getString("department")
                                    ?: "",

                            category =
                                it.getString("category")
                                    ?: "",

                            quantity =
                                it.getLong("quantity")
                                    ?: 0,

                            minimumStock =
                                it.getLong("minimumStock")
                                    ?: 0,

                            unit =
                                it.getString("unit")
                                    ?: ""
                        )
                    }
                        .sortedBy {
                            it.itemName
                        }
            }
    }

    val departments =
        items.map { it.department }
            .distinct()
            .sorted()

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
                onClick = {

                    if (selectedDepartment != null) {

                        selectedDepartment = null

                    } else {

                        onBack()
                    }
                },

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
                    .padding(22.dp)
                    .align(Alignment.BottomStart)
            ) {

                Text(
                    text =
                        if (selectedDepartment == null)
                            "Inventory Departments"
                        else
                            selectedDepartment!!,

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text =
                        if (selectedDepartment == null)
                            "Browse inventory by department"
                        else
                            "Department inventory items",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        // DEPARTMENT VIEW
        if (selectedDepartment == null) {

            LazyColumn(

                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 20.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                items(departments) { department ->

                    val departmentCount =
                        items.count {
                            it.department == department
                        }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                selectedDepartment =
                                    department
                            },

                        shape = RoundedCornerShape(30.dp),

                        colors = CardDefaults.cardColors(

                            containerColor =

                                if (isDark)

                                    Color.White.copy(alpha = 0.07f)

                                else

                                    MaterialTheme.colorScheme.surfaceVariant
                        ),

                        border =

                            if (isDark)

                                BorderStroke(
                                    1.dp,
                                    Color.White.copy(alpha = 0.06f)
                                )

                            else null,

                        elevation =
                            CardDefaults.cardElevation(

                                defaultElevation =

                                    if (isDark) 0.dp
                                    else 4.dp
                            )
                    ) {

                        Column(
                            modifier = Modifier
                                .background(

                                    if (isDark)

                                        Brush.verticalGradient(

                                            colors = listOf(

                                                Color.White.copy(alpha = 0.10f),

                                                Color.White.copy(alpha = 0.025f)
                                            )
                                        )

                                    else

                                        Brush.verticalGradient(

                                            colors = listOf(

                                                MaterialTheme.colorScheme.surfaceVariant,

                                                MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        )
                                )
                                .padding(22.dp)
                        ) {

                            Text(
                                text = department,

                                style =
                                    MaterialTheme.typography.titleMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    "$departmentCount inventory items",

                                color =
                                    if (isDark)

                                        Color(0xFF94A3B8)

                                    else

                                        Color.Gray
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

        } else {

            // INVENTORY ITEMS VIEW

            val filteredItems =
                items.filter {
                    it.department == selectedDepartment
                }

            LazyColumn(

                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 20.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                items(filteredItems) { item ->

                    val lowStock =
                        item.quantity <= item.minimumStock

                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),

                        shape = RoundedCornerShape(30.dp),

                        colors = CardDefaults.cardColors(

                            containerColor =

                                if (isDark)

                                    Color.White.copy(alpha = 0.07f)

                                else

                                    MaterialTheme.colorScheme.surfaceVariant
                        ),

                        border =

                            if (isDark)

                                BorderStroke(
                                    1.dp,
                                    Color.White.copy(alpha = 0.06f)
                                )

                            else null,

                        elevation =
                            CardDefaults.cardElevation(

                                defaultElevation =

                                    if (isDark) 0.dp
                                    else 4.dp
                            )
                    ) {

                        Column(
                            modifier = Modifier
                                .background(

                                    if (isDark)

                                        Brush.verticalGradient(

                                            colors = listOf(

                                                Color.White.copy(alpha = 0.10f),

                                                Color.White.copy(alpha = 0.025f)
                                            )
                                        )

                                    else

                                        Brush.verticalGradient(

                                            colors = listOf(

                                                MaterialTheme.colorScheme.surfaceVariant,

                                                MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        )
                                )
                                .padding(22.dp)
                        ) {

                            Row {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = item.itemName,

                                        style =
                                            MaterialTheme.typography.titleMedium,

                                        fontFamily = JosefinSans,

                                        color =
                                            MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(
                                        modifier = Modifier.height(10.dp)
                                    )

                                    Text(
                                        text =
                                            "Category: ${item.category}",

                                        color =
                                            MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            "Available: ${item.quantity} ${item.unit}",

                                        color =
                                            MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            "Minimum Stock: ${item.minimumStock}",

                                        color =
                                            MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (lowStock) {

                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color.Red
                                    )
                                }
                            }

                            if (lowStock) {

                                Spacer(
                                    modifier = Modifier.height(14.dp)
                                )

                                Text(
                                    text = "⚠ Low Stock Alert",

                                    color = Color.Red
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}