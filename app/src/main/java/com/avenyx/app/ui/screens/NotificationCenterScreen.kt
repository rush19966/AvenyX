package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

data class NotificationModel(

    val id: String = "",

    val title: String = "",

    val message: String = "",

    val type: String = "",

    val isRead: Boolean = false,

    val timestamp: Long = 0L
)

@Composable
fun NotificationCenterScreen(

    vm: AuthViewModel,

    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val currentUserId =
        FirebaseAuth.getInstance()
            .currentUser?.uid ?: ""

    var notifications by remember {
        mutableStateOf(listOf<NotificationModel>())
    }

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    val dateFormat =
        SimpleDateFormat(
            "dd MMM yyyy • h:mm a",
            Locale.getDefault()
        )

    LaunchedEffect(Unit) {

        // LOAD BROADCAST + USER NOTIFICATIONS
        firestore.collection("broadcast_notifications")

            .addSnapshotListener { broadcastValue, _ ->

                firestore.collection("user_notifications")

                    .whereEqualTo(
                        "userId",
                        currentUserId
                    )

                    .addSnapshotListener { userValue, _ ->

                        val broadcastNotifications =

                            broadcastValue?.documents?.map {

                                NotificationModel(

                                    id = it.id,

                                    title =
                                        it.getString("title")
                                            ?: "",

                                    message =
                                        it.getString("message")
                                            ?: "",

                                    type =
                                        it.getString("type")
                                            ?: "",

                                    timestamp =
                                        it.getLong("timestamp")
                                            ?: 0L
                                )
                            } ?: emptyList()

                        val userNotifications =

                            userValue?.documents?.map {

                                NotificationModel(

                                    id = it.id,

                                    title =
                                        it.getString("title")
                                            ?: "",

                                    message =
                                        it.getString("message")
                                            ?: "",

                                    type =
                                        it.getString("type")
                                            ?: "",

                                    isRead =
                                        it.getBoolean("isRead")
                                            ?: false,

                                    timestamp =
                                        it.getLong("timestamp")
                                            ?: 0L
                                )
                            } ?: emptyList()

                        notifications =

                            (broadcastNotifications + userNotifications)

                                .sortedByDescending {
                                    it.timestamp
                                }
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

            // BACK BUTTON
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

            // MARK ALL AS READ
            IconButton(

                onClick = {

                    firestore.collection("user_notifications")
                        .whereEqualTo(
                            "userId",
                            currentUserId
                        )
                        .whereEqualTo(
                            "isRead",
                            false
                        )
                        .get()

                        .addOnSuccessListener { result ->

                            result.documents.forEach { doc ->

                                firestore.collection("user_notifications")
                                    .document(doc.id)
                                    .update(
                                        "isRead",
                                        true
                                    )
                            }
                        }
                },

                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {

                Icon(
                    Icons.Default.DoneAll,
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
                    text = "Notifications",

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
                        "${notifications.size} notifications",

                    fontFamily = JosefinSans,

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (notifications.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,

                    tint =
                        MaterialTheme.colorScheme.primary,

                    modifier = Modifier.size(72.dp)
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Text(
                    text = "No Notifications Yet",

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontFamily = JosefinSans
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text =
                        "New updates and announcements will appear here",

                    style =
                        MaterialTheme.typography.bodySmall,

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme
                            .onSurfaceVariant
                )
            }

        } else {

            LazyColumn {

                items(notifications) { notification ->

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

                        Row(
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

                                .padding(20.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Surface(
                                shape = RoundedCornerShape(18.dp),

                                color =
                                    Color(0xFF00C6A7)
                                        .copy(alpha = 0.12f)
                            ) {

                                Box(
                                    modifier =
                                        Modifier.padding(16.dp)
                                ) {

                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null,

                                        tint =
                                            Color(0xFF00C6A7)
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.width(16.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = notification.title,

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    fontFamily = JosefinSans,

                                    color =
                                        MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(
                                    modifier = Modifier.height(5.dp)
                                )

                                Text(
                                    text = notification.message,

                                    style =
                                        MaterialTheme.typography.bodySmall,

                                    fontFamily = JosefinSans,

                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                            .copy(alpha = 0.85f)
                                )

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Text(
                                    text =
                                        dateFormat.format(
                                            Date(notification.timestamp)
                                        ),

                                    style =
                                        MaterialTheme.typography.labelSmall,

                                    fontFamily = JosefinSans,

                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(
                        modifier = Modifier.height(30.dp)
                    )
                }
            }
        }
    }
}