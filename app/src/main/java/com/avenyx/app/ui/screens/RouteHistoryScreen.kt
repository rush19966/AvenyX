package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*
import com.avenyx.app.ui.theme.dashboardGradient

data class RoutePoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val timestamp: Long = 0L,
    val siteName: String = ""
)

fun calculateDistance(
    lat1: Double,
    lng1: Double,
    lat2: Double,
    lng2: Double
): Double {

    val earthRadius = 6371.0

    val dLat =
        Math.toRadians(lat2 - lat1)

    val dLng =
        Math.toRadians(lng2 - lng1)

    val a =
        sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLng / 2) *
                sin(dLng / 2)

    val c =
        2 * atan2(
            sqrt(a),
            sqrt(1 - a)
        )

    return earthRadius * c
}

@Composable
fun RouteHistoryScreen(
    sessionId: String,
    staffName: String,
    onBack: () -> Unit
) {

    val firestore =
        FirebaseFirestore.getInstance()

    var routePoints by remember {
        mutableStateOf(listOf<RoutePoint>())
    }

    // Load route history
    LaunchedEffect(Unit) {

        firestore.collection("staff_route_history")
            .whereEqualTo(
                "sessionId",
                sessionId
            )
            .get()
            .addOnSuccessListener { result ->

                val points =
                    result.documents.mapNotNull { doc ->

                        val lat =
                            (doc.get("lat") as? Number)
                                ?.toDouble()

                        val lng =
                            (doc.get("lng") as? Number)
                                ?.toDouble()

                        if (lat != null && lng != null) {

                            RoutePoint(
                                lat = lat,

                                lng = lng,

                                timestamp =
                                    doc.getLong("timestamp")
                                        ?: 0L,

                                siteName =
                                    doc.getString("siteName")
                                        ?: ""
                            )

                        } else {
                            null
                        }
                    }

                routePoints =
                    points.sortedBy {
                        it.timestamp
                    }
            }
    }

    // Total distance
    val totalDistance = remember(routePoints) {

        var distance = 0.0

        for (i in 0 until routePoints.size - 1) {

            val current =
                routePoints[i]

            val next =
                routePoints[i + 1]

            distance += calculateDistance(
                current.lat,
                current.lng,
                next.lat,
                next.lng
            )
        }

        distance
    }

    val cameraPositionState =
        rememberCameraPositionState()

    // Auto fit route
    LaunchedEffect(routePoints) {

        if (routePoints.isNotEmpty()) {

            val boundsBuilder =
                LatLngBounds.Builder()

            routePoints.forEach { point ->

                boundsBuilder.include(
                    LatLng(
                        point.lat,
                        point.lng
                    )
                )
            }

            val bounds =
                boundsBuilder.build()

            cameraPositionState.animate(
                update =
                    CameraUpdateFactory.newLatLngBounds(
                        bounds,
                        120
                    ),

                durationMs = 1000
            )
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
                    text =
                        "${routePoints.size} route points",

                    color =
                        Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Analytics card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            shape = RoundedCornerShape(20.dp),

            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Route Analytics",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF007F73)
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text =
                        "📏 Total Distance: ${
                            String.format(
                                "%.2f",
                                totalDistance
                            )
                        } km"
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text =
                        "📍 Route Points: ${routePoints.size}"
                )
            }
        }

        // Map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState =
                cameraPositionState
        ) {

            // Route line
            if (routePoints.isNotEmpty()) {

                Polyline(
                    points = routePoints.map {

                        LatLng(
                            it.lat,
                            it.lng
                        )
                    }
                )
            }

            // Start marker
            routePoints.firstOrNull()?.let { point ->

                val time =
                    SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(
                        Date(point.timestamp)
                    )

                Marker(
                    state = MarkerState(
                        position = LatLng(
                            point.lat,
                            point.lng
                        )
                    ),

                    title = "Start Point",

                    snippet =
                        "${point.siteName}\n$time"
                )
            }

            // End marker
            routePoints.lastOrNull()?.let { point ->

                val time =
                    SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(
                        Date(point.timestamp)
                    )

                Marker(
                    state = MarkerState(
                        position = LatLng(
                            point.lat,
                            point.lng
                        )
                    ),

                    title = "Latest Position",

                    snippet =
                        "Updated at $time"
                )
            }
        }
    }
}