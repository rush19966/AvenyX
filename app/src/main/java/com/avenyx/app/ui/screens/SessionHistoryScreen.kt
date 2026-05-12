package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import com.avenyx.app.ui.theme.dashboardGradient

data class TrackingSession(
    val sessionId: String = "",
    val siteName: String = "",
    val checkInTime: Long = 0L,
    val checkOutTime: Long = 0L,
    val totalDuration: Long = 0L
)

@Composable
fun SessionHistoryScreen(
    userId: String,
    staffName: String,
    onSessionSelected: (String) -> Unit,
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var sessions by remember {
        mutableStateOf(listOf<TrackingSession>())
    }

    LaunchedEffect(Unit) {

        firestore.collection("tracking_sessions")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->

                val loadedSessions =
                    result.documents.map {

                        TrackingSession(
                            sessionId = it.id,

                            siteName =
                                it.getString("siteName") ?: "",

                            checkInTime =
                                it.getLong("checkInTime") ?: 0L,

                            checkOutTime =
                                it.getLong("checkOutTime") ?: 0L,

                            totalDuration =
                                it.getLong("totalDuration") ?: 0L
                        )
                    }

                sessions =
                    loadedSessions.sortedByDescending {
                        it.checkInTime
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
                    text = staffName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Text(
                    text = "Session History",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(sessions) { session ->

                val checkIn =
                    SimpleDateFormat(
                        "MMM dd • h:mm a",
                        Locale.getDefault()
                    ).format(Date(session.checkInTime))

                val checkOut =
                    SimpleDateFormat(
                        "h:mm a",
                        Locale.getDefault()
                    ).format(Date(session.checkOutTime))

                val hours =
                    TimeUnit.MILLISECONDS.toHours(
                        session.totalDuration
                    )

                val minutes =
                    TimeUnit.MILLISECONDS.toMinutes(
                        session.totalDuration
                    ) % 60

                Card(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                        .fillMaxWidth()
                        .clickable {

                            onSessionSelected(
                                session.sessionId
                            )
                        },

                    shape = RoundedCornerShape(18.dp),

                    elevation = CardDefaults.cardElevation(4.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = session.siteName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF007F73)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("🕒 $checkIn → $checkOut")

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            "⏱ ${hours}h ${minutes}m"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            "Tap to view route",
                            color = Color.Gray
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