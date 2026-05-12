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
import androidx.compose.ui.Alignment
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class MyInventoryRequestModel(

    val itemName: String = "",

    val quantity: Long = 0,

    val priority: String = "",

    val reason: String = "",

    val siteName: String = "",

    val status: String = "",

    val approvedBy: String = "",

    val requestedAt: Long = 0L
)

@Composable
fun MyInventoryRequestsScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val userId =
        auth.currentUser?.uid ?: ""

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    var requests by remember {
        mutableStateOf(listOf<MyInventoryRequestModel>())
    }

    LaunchedEffect(Unit) {

        firestore.collection("inventory_requests")
            .whereEqualTo(
                "requestedById",
                userId
            )
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        MyInventoryRequestModel(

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

                            status =
                                it.getString("status")
                                    ?: "",

                            approvedBy =
                                it.getString("approvedBy")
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
                    text = "My Requests",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Inventory request history",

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

                val statusColor =
                    when (request.status) {

                        "approved" ->
                            Color(0xFF00C853)

                        "rejected" ->
                            Color.Red

                        else ->
                            Color(0xFFFFB300)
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
                            modifier = Modifier.height(14.dp)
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
                                "Priority: ${request.priority}",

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
                                Text(request.status)
                            },

                            colors =
                                AssistChipDefaults.assistChipColors(

                                    containerColor =
                                        statusColor.copy(alpha = 0.15f),

                                    labelColor =
                                        statusColor
                                ),

                            shape = RoundedCornerShape(14.dp)
                        )

                        if (
                            request.approvedBy.isNotBlank()
                        ) {

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text =
                                    "Approved By: ${request.approvedBy}",

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = date,

                            style =
                                MaterialTheme.typography.bodySmall,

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
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}