package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient
import androidx.compose.foundation.BorderStroke
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

val inventoryCategories = mapOf(

    "BMS" to listOf(

        "Controllers",

        "IO Modules",

        "Sensors",

        "Actuators",

        "VFDs",

        "Power Supplies",

        "Networking",

        "Licenses",

        "Relays & Contactors",

        "Panels & Accessories",

        "Cables",

        "Gateways",

        "Touch Panels",

        "Workstation Equipment"
    ),

    "Chiller" to listOf(

        "DC/DC Kits",

        "Compressor Parts",

        "Sensors",

        "Drives",

        "Power Modules",

        "Boards",

        "Pumps",

        "Valves",

        "Filters",

        "Refrigerant Components",

        "Communication Modules",

        "Electrical Components"
    ),

    "HVAC" to listOf(

        "Motors",

        "Filters",

        "Belts",

        "Dampers",

        "Actuators",

        "Thermostats",

        "Sensors",

        "FCU Parts",

        "AHU Parts"
    ),

    "Electrical" to listOf(

        "Breakers",

        "Contactors",

        "Relays",

        "Cables",

        "Power Supplies",

        "Meters"
    ),

    "Tools" to listOf(

        "Hand Tools",

        "Testing Equipment",

        "Power Tools",

        "Ladders"
    ),

    "Consumables" to listOf(

        "Cable Ties",

        "Tapes",

        "Connectors",

        "Labels",

        "Fasteners",

        "WD-40",

        "Contact Cleaner",

        "Cable Markers"
    )
)

data class InventoryItemModel(

    val id: String = "",

    val itemName: String = "",

    val department: String = "",

    val category: String = "",

    val quantity: Long = 0,

    val minimumStock: Long = 0,

    val unit: String = ""
)

@Composable
fun InventoryManagementScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var items by remember {
        mutableStateOf(listOf<InventoryItemModel>())
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var editingItem by remember {
        mutableStateOf<InventoryItemModel?>(null)
    }

    fun loadItems() {

        firestore.collection("inventory_items")
            .get()

            .addOnSuccessListener { result ->

                items =
                    result.documents.map {

                        InventoryItemModel(

                            id = it.id,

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
            }
    }

    LaunchedEffect(Unit) {
        loadItems()
    }
    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
    MaterialTheme.colorScheme.background
)
    ) {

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
                    .padding(22.dp)
            ) {

                Text(
                    text = "Inventory Management",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Manage inventory stock",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                showAddDialog = true
            },

            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(56.dp),

            shape = RoundedCornerShape(20.dp)
        ) {

            Icon(Icons.Default.Add, null)

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                "Add Inventory Item",

                fontFamily = JosefinSans
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {

            items(items) { item ->

                val lowStock =
                    item.quantity <= item.minimumStock

                Card(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                        .fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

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

                            .padding(20.dp)
                    ) {

                        Text(
                            text = item.itemName,

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Department: ${item.department}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Category: ${item.category}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text =
                                "Stock: ${item.quantity} ${item.unit}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text =
                                "Minimum: ${item.minimumStock}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        if (lowStock) {

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "⚠ Low Stock",

                                color = Color.Red,

                                fontFamily = JosefinSans
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row {

                            OutlinedButton(
                                onClick = {
                                    editingItem = item
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Icon(Icons.Default.Edit, null)

                                Spacer(
                                    modifier = Modifier.width(6.dp)
                                )

                                Text(
                                    "Edit",

                                    fontFamily = JosefinSans
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            OutlinedButton(
                                onClick = {

                                    firestore.collection(
                                        "inventory_items"
                                    )
                                        .document(item.id)
                                        .delete()

                                        .addOnSuccessListener {
                                            loadItems()
                                        }
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Icon(Icons.Default.Delete, null)

                                Spacer(
                                    modifier = Modifier.width(6.dp)
                                )

                                Text(
                                    "Delete",

                                    fontFamily = JosefinSans
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    if (showAddDialog) {

        InventoryItemDialog(

            title = "Add Inventory Item",

            onDismiss = {
                showAddDialog = false
            },

            onSave = { itemName,
                       department,
                       category,
                       quantity,
                       minimumStock,
                       unit ->

                firestore.collection("inventory_items")
                    .add(
                        hashMapOf(

                            "itemName" to itemName,

                            "department" to department,

                            "category" to category,

                            "quantity" to quantity,

                            "minimumStock" to minimumStock,

                            "unit" to unit
                        )
                    )

                    .addOnSuccessListener {

                        showAddDialog = false

                        loadItems()
                    }
            }
        )
    }

    editingItem?.let { item ->

        InventoryItemDialog(

            title = "Edit Inventory Item",

            existingItem = item,

            onDismiss = {
                editingItem = null
            },

            onSave = { itemName,
                       department,
                       category,
                       quantity,
                       minimumStock,
                       unit ->

                firestore.collection("inventory_items")
                    .document(item.id)

                    .update(
                        mapOf(

                            "itemName" to itemName,

                            "department" to department,

                            "category" to category,

                            "quantity" to quantity,

                            "minimumStock" to minimumStock,

                            "unit" to unit
                        )
                    )

                    .addOnSuccessListener {

                        editingItem = null

                        loadItems()
                    }
            }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun InventoryItemDialog(
    title: String,

    existingItem: InventoryItemModel? = null,

    onDismiss: () -> Unit,

    onSave: (
        itemName: String,
        department: String,
        category: String,
        quantity: Long,
        minimumStock: Long,
        unit: String
    ) -> Unit
) {

    var itemName by remember {
        mutableStateOf(
            existingItem?.itemName ?: ""
        )
    }

    var department by remember {
        mutableStateOf(
            existingItem?.department ?: "BMS"
        )
    }

    var category by remember {
        mutableStateOf(
            existingItem?.category ?: ""
        )
    }

    var quantity by remember {
        mutableStateOf(
            existingItem?.quantity?.toString() ?: ""
        )
    }

    var minimumStock by remember {
        mutableStateOf(
            existingItem?.minimumStock?.toString()
                ?: ""
        )
    }

    var unit by remember {
        mutableStateOf(
            existingItem?.unit ?: ""
        )
    }

    var departmentExpanded by remember {
        mutableStateOf(false)
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    val categories =
        inventoryCategories[department]
            ?: emptyList()

    AlertDialog(

        onDismissRequest = onDismiss,

        containerColor =

            if (
                MaterialTheme.colorScheme.background ==
                DarkBackground
            )

                Color(0xFF18212B)

            else

                MaterialTheme.colorScheme.surface,

        shape = RoundedCornerShape(28.dp),

        confirmButton = {

            Button(
                onClick = {

                    onSave(

                        itemName,

                        department,

                        category,

                        quantity.toLongOrNull() ?: 0,

                        minimumStock.toLongOrNull() ?: 0,

                        unit
                    )
                },

                shape = RoundedCornerShape(16.dp)
            ) {

                Text(
                    "Save",

                    fontFamily = JosefinSans
                )
            }
        },

        dismissButton = {

            OutlinedButton(
                onClick = onDismiss,

                shape = RoundedCornerShape(16.dp)
            ) {

                Text(
                    "Cancel",

                    fontFamily = JosefinSans
                )
            }
        },

        title = {

            Text(

                text = title,

                fontFamily = JosefinSans,

                color =
                    MaterialTheme.colorScheme.onSurface
            )
        },

        text = {

            Column {

                OutlinedTextField(
                    value = itemName,

                    onValueChange = {
                        itemName = it
                    },

                    label = {
                        Text(
                            "Item Name",

                            fontFamily = JosefinSans
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Department Dropdown
                ExposedDropdownMenuBox(
                    expanded = departmentExpanded,

                    onExpandedChange = {
                        departmentExpanded =
                            !departmentExpanded
                    }
                ) {

                    OutlinedTextField(
                        value = department,

                        onValueChange = {},

                        readOnly = true,

                        label = {
                            Text(
                                "Department",

                                fontFamily = JosefinSans
                            )
                        },

                        trailingIcon = {
                            ExposedDropdownMenuDefaults
                                .TrailingIcon(
                                    expanded =
                                        departmentExpanded
                                )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),

                        shape = RoundedCornerShape(18.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = departmentExpanded,

                        onDismissRequest = {
                            departmentExpanded = false
                        }
                    ) {

                        inventoryCategories.keys.forEach {

                            DropdownMenuItem(

                                text = {

                                    Text(
                                        it,

                                        fontFamily = JosefinSans
                                    )
                                },

                                onClick = {

                                    department = it

                                    category = ""

                                    departmentExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,

                    onExpandedChange = {
                        categoryExpanded =
                            !categoryExpanded
                    }
                ) {

                    OutlinedTextField(
                        value = category,

                        onValueChange = {},

                        readOnly = true,

                        label = {
                            Text(
                                "Category",

                                fontFamily = JosefinSans
                            )
                        },

                        trailingIcon = {
                            ExposedDropdownMenuDefaults
                                .TrailingIcon(
                                    expanded =
                                        categoryExpanded
                                )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),

                        shape = RoundedCornerShape(18.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,

                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {

                        categories.forEach {

                            DropdownMenuItem(

                                text = {

                                    Text(
                                        it,

                                        fontFamily = JosefinSans
                                    )
                                },

                                onClick = {

                                    category = it

                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantity,

                    onValueChange = {
                        quantity = it
                    },

                    label = {
                        Text(
                            "Quantity",

                            fontFamily = JosefinSans
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = minimumStock,

                    onValueChange = {
                        minimumStock = it
                    },

                    label = {
                        Text(
                            "Minimum Stock",

                            fontFamily = JosefinSans
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = unit,

                    onValueChange = {
                        unit = it
                    },

                    label = {
                        Text(
                            "Unit",

                            fontFamily = JosefinSans
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp)
                )
            }
        }
    )
}