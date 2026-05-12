package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.JosefinSans

@Composable
fun BroadcastNotificationScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var title by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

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
                    .padding(22.dp)
                    .align(
                        androidx.compose.ui.Alignment.BottomStart
                    )
            ) {

                Text(
                    text = "Broadcast Notification",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Send announcement to all users",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = title,

                onValueChange = {
                    title = it
                },

                label = {
                    Text("Notification Title")
                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            OutlinedTextField(
                value = message,

                onValueChange = {
                    message = it
                },

                label = {
                    Text("Message")
                },

                modifier = Modifier.fillMaxWidth(),

                minLines = 5,

                shape = RoundedCornerShape(18.dp)
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(

                onClick = {

                    if (
                        title.isBlank() ||
                        message.isBlank()
                    ) return@Button

                    loading = true

                    firestore.collection("users")
                        .get()

                        .addOnSuccessListener { users ->

                            users.documents.forEach { user ->

                                firestore.collection(
                                    "user_notifications"
                                )
                                    .add(
                                        hashMapOf(

                                            "userId" to user.id,

                                            "title" to title,

                                            "message" to message,

                                            "type" to "broadcast",

                                            "isRead" to false,

                                            "timestamp" to
                                                    System.currentTimeMillis()
                                        )
                                    )
                            }

                            loading = false

                            onBack()
                        }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),

                shape = RoundedCornerShape(18.dp)
            ) {

                Text(
                    if (loading)
                        "Sending..."
                    else
                        "Send Broadcast",

                    fontFamily = JosefinSans
                )
            }
        }
    }
}