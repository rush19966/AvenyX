package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient

@Composable
fun UserPermissionsScreen(
    userId: String,
    userName: String,
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val allPermissions = listOf(

        // Tracking
        "checkin",
        "tracking_view",

        // Leave
        "leave_request",
        "leave_approve",
        "leave_view_all",

        // Inventory
        "inventory_request",
        "inventory_approve",
        "inventory_manage",

        // Reports
        "reports_view",

        // Notifications
        "notifications_send",

        // Admin
        "users_manage",
        "roles_manage",
        "analytics_view"
    )

    var selectedPermissions by remember {
        mutableStateOf(listOf<String>())
    }

    LaunchedEffect(Unit) {

        firestore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { doc ->

                selectedPermissions =
                    doc.get("permissions")
                            as? List<String>
                        ?: emptyList()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
    MaterialTheme.colorScheme.background
)
    ) {

        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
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
                    text = userName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Text(
                    text = "User Permissions",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        LazyColumn {

            items(allPermissions) { permission ->

                val checked =
                    selectedPermissions.contains(permission)

                Card(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                        .fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(20.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = permission,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Switch(
                            checked = checked,

                            onCheckedChange = { enabled ->

                                val updatedPermissions =

                                    if (enabled) {

                                        selectedPermissions +
                                                permission

                                    } else {

                                        selectedPermissions -
                                                permission
                                    }

                                selectedPermissions =
                                    updatedPermissions

                                firestore.collection("users")
                                    .document(userId)
                                    .update(
                                        "permissions",
                                        updatedPermissions
                                    )
                            }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}