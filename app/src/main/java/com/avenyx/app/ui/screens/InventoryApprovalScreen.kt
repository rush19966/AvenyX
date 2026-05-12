package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.text.SimpleDateFormat
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class InventoryApprovalModel(

    val id: String = "",

    val requestedBy: String = "",

    val requestedById: String = "",

    val itemId: String = "",

    val itemName: String = "",

    val quantity: Long = 0,

    val priority: String = "",

    val reason: String = "",

    val siteName: String = "",

    val requestedAt: Long = 0L
)

@Composable
fun InventoryApprovalScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val approverName =
        auth.currentUser?.email ?: "Manager"

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    var requests by remember {
        mutableStateOf(listOf<InventoryApprovalModel>())
    }

    fun loadRequests() {

        firestore.collection("inventory_requests")
            .whereEqualTo("status", "pending")
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        InventoryApprovalModel(

                            id = it.id,

                            requestedBy =
                                it.getString("requestedBy")
                                    ?: "",

                            requestedById =
                                it.getString("requestedById")
                                    ?: "",

                            itemId =
                                it.getString("itemId")
                                    ?: "",

                            itemName =
                                it.getString("itemName")
                                    ?: "",

                            quantity =
                                it.getLong("quantity")
                                    ?: 0,

                            priority =
                                it.getString("priority")
                                    ?: "",

                            reason =
                                it.getString("reason")
                                    ?: "",

                            siteName =
                                it.getString("siteName")
                                    ?: "",

                            requestedAt =
                                it.getLong("requestedAt")
                                    ?: 0L
                        )
                    }
                        .sortedByDescending {
                            it.requestedAt
                        }
            }
    }

    LaunchedEffect(Unit) {
        loadRequests()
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
                    .align(androidx.compose.ui.Alignment.BottomStart)
                    .padding(22.dp)
            ) {

                Text(
                    text = "Inventory Approvals",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Approve inventory requests",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        LazyColumn(

            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 20.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            items(requests) { request ->

                val priorityColor =
                    when (request.priority) {

                        "Critical" ->
                            Color.Red

                        "High" ->
                            Color(0xFFFF6D00)

                        "Medium" ->
                            Color(0xFFFFB300)

                        else ->
                            Color.Gray
                    }

                val date =
                    SimpleDateFormat(
                        "dd MMM yyyy • hh:mm a",
                        Locale.getDefault()
                    ).format(
                        Date(request.requestedAt)
                    )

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

                        Text(
                            text = request.itemName,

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
                                "Requested By: ${request.requestedBy}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Quantity: ${request.quantity}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Site: ${request.siteName}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Reason: ${request.reason}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        AssistChip(
                            onClick = {},

                            label = {
                                Text(request.priority)
                            },

                            colors =
                                AssistChipDefaults.assistChipColors(
                                    containerColor =
                                        priorityColor.copy(alpha = 0.15f),

                                    labelColor =
                                        priorityColor
                                )
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = date,

                            color =
                                if (isDark)

                                    Color(0xFF94A3B8)

                                else

                                    Color.Gray
                        )

                        Spacer(
                            modifier = Modifier.height(18.dp)
                        )

                        Row {

                            // APPROVE
                            Button(

                                onClick = {

                                    firestore.collection(
                                        "inventory_items"
                                    )
                                        .document(request.itemId)
                                        .get()

                                        .addOnSuccessListener { itemDoc ->

                                            val currentQty =
                                                itemDoc.getLong(
                                                    "quantity"
                                                ) ?: 0

                                            val updatedQty =
                                                currentQty -
                                                        request.quantity

                                            firestore.collection(
                                                "inventory_items"
                                            )
                                                .document(request.itemId)

                                                .update(
                                                    "quantity",
                                                    updatedQty
                                                )

                                                .addOnSuccessListener {

                                                    // LOW STOCK ALERT
                                                    if (updatedQty <= 5) {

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

                                                                                    "title" to "Low Stock Alert",

                                                                                    "message" to
                                                                                            "${request.itemName} stock is critically low ($updatedQty remaining)",

                                                                                    "type" to "inventory_alert",

                                                                                    "isRead" to false,

                                                                                    "timestamp" to
                                                                                            System.currentTimeMillis()
                                                                                )
                                                                            )
                                                                    }
                                                                }
                                                            }
                                                    }
                                                }

                                            firestore.collection(
                                                "inventory_requests"
                                            )
                                                .document(request.id)

                                                .update(
                                                    mapOf(

                                                        "status" to
                                                                "approved",

                                                        "approvedBy" to
                                                                approverName,

                                                        "approvedAt" to
                                                                System.currentTimeMillis()
                                                    )
                                                )

                                                .addOnSuccessListener {

                                                    firestore.collection("user_notifications")
                                                        .add(
                                                            hashMapOf(

                                                                "userId" to request.requestedById,

                                                                "title" to "Inventory Request Approved",

                                                                "message" to
                                                                        "Your request for ${request.itemName} has been approved",

                                                                "type" to "inventory",

                                                                "isRead" to false,

                                                                "timestamp" to
                                                                        System.currentTimeMillis()
                                                            )
                                                        )

                                                    loadRequests()
                                                }
                                        }
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    "Approve",

                                    fontFamily = JosefinSans
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            // REJECT
                            OutlinedButton(

                                onClick = {

                                    firestore.collection(
                                        "inventory_requests"
                                    )
                                        .document(request.id)

                                        .update(
                                            mapOf(

                                                "status" to
                                                        "rejected",

                                                "approvedBy" to
                                                        approverName,

                                                "approvedAt" to
                                                        System.currentTimeMillis()
                                            )
                                        )

                                        .addOnSuccessListener {

                                            firestore.collection("user_notifications")
                                                .add(
                                                    hashMapOf(

                                                        "userId" to request.requestedById,

                                                        "title" to "Inventory Request Rejected",

                                                        "message" to
                                                                "Your request for ${request.itemName} has been rejected",

                                                        "type" to "inventory",

                                                        "isRead" to false,

                                                        "timestamp" to
                                                                System.currentTimeMillis()
                                                    )
                                                )

                                            loadRequests()
                                        }
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    "Reject",

                                    fontFamily = JosefinSans
                                )
                            }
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