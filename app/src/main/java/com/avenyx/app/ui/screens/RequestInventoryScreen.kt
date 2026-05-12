package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient
import androidx.compose.ui.Alignment
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class InventoryDropdownItem(

    val id: String = "",

    val itemName: String = "",

    val quantity: Long = 0,

    val unit: String = ""
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun RequestInventoryScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val userId =
        auth.currentUser?.uid ?: ""

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    var inventoryItems by remember {
        mutableStateOf(listOf<InventoryDropdownItem>())
    }

    var siteList by remember {
        mutableStateOf(listOf<String>())
    }

    var selectedItem by remember {
        mutableStateOf<InventoryDropdownItem?>(null)
    }

    var quantity by remember {
        mutableStateOf("")
    }

    var priority by remember {
        mutableStateOf("Medium")
    }

    var reason by remember {
        mutableStateOf("")
    }

    var selectedSite by remember {
        mutableStateOf("")
    }

    var customSiteName by remember {
        mutableStateOf("")
    }

    var itemExpanded by remember {
        mutableStateOf(false)
    }

    var siteExpanded by remember {
        mutableStateOf(false)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_items")
            .get()

            .addOnSuccessListener { result ->

                inventoryItems =
                    result.documents.map {

                        InventoryDropdownItem(

                            id = it.id,

                            itemName =
                                it.getString("itemName")
                                    ?: "",

                            quantity =
                                it.getLong("quantity")
                                    ?: 0,

                            unit =
                                it.getString("unit")
                                    ?: ""
                        )
                    }
            }

        firestore.collection("sites")
            .get()

            .addOnSuccessListener { result ->

                siteList =
                    result.documents.mapNotNull {

                        it.getString("name")
                    }
                        .sorted() +
                            "Other"
            }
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
                    .padding(22.dp)
                    .align(Alignment.BottomStart)
            ) {

                Text(
                    text = "Request Inventory",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Request materials & stock",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 20.dp)
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(bottom = 30.dp)
        ) {

            // GLASS FORM CARD
            Card(

                modifier = Modifier.fillMaxWidth(),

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

                elevation = CardDefaults.cardElevation(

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

                    // Inventory Dropdown
                    ExposedDropdownMenuBox(
                        expanded = itemExpanded,

                        onExpandedChange = {
                            itemExpanded = !itemExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value =
                                selectedItem?.itemName ?: "",

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text("Select Inventory Item")
                            },

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = itemExpanded
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),

                            shape = RoundedCornerShape(18.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = itemExpanded,

                            onDismissRequest = {
                                itemExpanded = false
                            }
                        ) {

                            inventoryItems.forEach { item ->

                                DropdownMenuItem(

                                    text = {

                                        Text(
                                            "${item.itemName} (${item.quantity} ${item.unit})"
                                        )
                                    },

                                    onClick = {

                                        selectedItem = item

                                        itemExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quantity
                    OutlinedTextField(
                        value = quantity,

                        onValueChange = {
                            quantity = it
                        },

                        label = {
                            Text("Quantity")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Priority
                    Text(
                        text = "Priority",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontFamily = JosefinSans,

                        color =
                            MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        listOf(
                            "Low",
                            "Medium",
                            "High",
                            "Critical"
                        ).forEach { level ->

                            FilterChip(

                                selected = priority == level,

                                onClick = {
                                    priority = level
                                },

                                label = {
                                    Text(level)
                                },

                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Site Dropdown
                    ExposedDropdownMenuBox(
                        expanded = siteExpanded,

                        onExpandedChange = {
                            siteExpanded = !siteExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = selectedSite,

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text("Select Site")
                            },

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = siteExpanded
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),

                            shape = RoundedCornerShape(18.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = siteExpanded,

                            onDismissRequest = {
                                siteExpanded = false
                            }
                        ) {

                            siteList.forEach { site ->

                                DropdownMenuItem(

                                    text = {
                                        Text(site)
                                    },

                                    onClick = {

                                        selectedSite = site

                                        siteExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Custom Site
                    if (selectedSite == "Other") {

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = customSiteName,

                            onValueChange = {
                                customSiteName = it
                            },

                            label = {
                                Text("Enter Site Name")
                            },

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reason
                    OutlinedTextField(
                        value = reason,

                        onValueChange = {
                            reason = it
                        },

                        label = {
                            Text("Reason / Notes")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        minLines = 4,

                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(

                        onClick = {

                            if (
                                selectedItem == null ||
                                quantity.isBlank()
                            ) return@Button

                            loading = true

                            val finalSiteName =

                                if (selectedSite == "Other") {

                                    customSiteName

                                } else {

                                    selectedSite
                                }

                            firestore.collection("users")
                                .document(userId)
                                .get()

                                .addOnSuccessListener { userDoc ->

                                    val staffName =
                                        userDoc.getString("name")
                                            ?: "Staff"

                                    firestore.collection(
                                        "inventory_requests"
                                    )
                                        .add(
                                            hashMapOf(

                                                "requestedBy" to
                                                        staffName,

                                                "requestedById" to
                                                        userId,

                                                "itemId" to
                                                        selectedItem!!.id,

                                                "itemName" to
                                                        selectedItem!!.itemName,

                                                "quantity" to
                                                        (quantity.toLongOrNull()
                                                            ?: 0),

                                                "priority" to
                                                        priority,

                                                "reason" to
                                                        reason,

                                                "siteName" to
                                                        finalSiteName,

                                                "status" to
                                                        "pending",

                                                "approvedBy" to
                                                        "",

                                                "approvedAt" to
                                                        0L,

                                                "requestedAt" to
                                                        System.currentTimeMillis()
                                            )
                                        )

                                        .addOnSuccessListener {

                                            // Notify admins & inventory managers
                                            firestore.collection("users")
                                                .get()

                                                .addOnSuccessListener { users ->

                                                    users.documents.forEach { user ->

                                                        val role =
                                                            user.getString("role") ?: ""

                                                        if (
                                                            role == "super_admin" ||
                                                            role == "inventory_manager"
                                                        ) {

                                                            firestore.collection("user_notifications")
                                                                .add(
                                                                    hashMapOf(

                                                                        "userId" to user.id,

                                                                        "title" to "New Inventory Request",

                                                                        "message" to
                                                                                "$staffName submitted a request for ${selectedItem!!.itemName}",

                                                                        "type" to "inventory",

                                                                        "isRead" to false,

                                                                        "timestamp" to
                                                                                System.currentTimeMillis()
                                                                    )
                                                                )
                                                        }
                                                    }
                                                }

                                            loading = false

                                            onBack()
                                        }
                                }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),

                        shape = RoundedCornerShape(20.dp),

                        enabled = !loading
                    ) {

                        Text(
                            if (loading)
                                "Submitting..."
                            else
                                "Submit Request",

                            fontFamily = JosefinSans
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}