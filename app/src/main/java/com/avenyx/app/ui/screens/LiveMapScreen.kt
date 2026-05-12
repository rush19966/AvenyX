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
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import java.util.concurrent.TimeUnit

data class StaffMarker(
    val sessionId: String = "",
    val userId: String = "",
    val staffName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val siteName: String = "",
    val checkedIn: Boolean = false,
    val checkedInAt: Long = 0L,
    val timestamp: Long = 0L,
    val batteryLevel: Int = 0
)
@Composable
fun LiveMapScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    if (!vm.hasPermission("tracking_view")) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Access Denied")
        }

        return
    }

    val firestore = FirebaseFirestore.getInstance()

    var staffLocations by remember {
        mutableStateOf(listOf<StaffMarker>())
    }

    var selectedStaff by remember {
        mutableStateOf<StaffMarker?>(null)
    }

    var selectedStaffUserId by remember {
        mutableStateOf<String?>(null)
    }

    var selectedSessionId by remember {
        mutableStateOf<String?>(null)
    }

    var selectedStaffName by remember {
        mutableStateOf("")
    }

    var currentTime by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    // Live timer
    LaunchedEffect(Unit) {

        while (true) {

            currentTime =
                System.currentTimeMillis()

            delay(1000)
        }
    }

    // Live firestore updates
    LaunchedEffect(Unit) {

        firestore.collection("staff_locations")
            .addSnapshotListener { snapshot, _ ->

                if (snapshot != null) {

                    val list =
                        mutableListOf<StaffMarker>()

                    for (doc in snapshot.documents) {

                        val checkedIn =
                            doc.getBoolean("checkedIn")
                                ?: false

                        if (checkedIn) {

                            val lat =
                                (doc.get("lat") as? Number)
                                    ?.toDouble() ?: 0.0

                            val lng =
                                (doc.get("lng") as? Number)
                                    ?.toDouble() ?: 0.0

                            list.add(
                                StaffMarker(

                                    sessionId =
                                        doc.getString("sessionId")
                                            ?: "",

                                    userId =
                                        doc.getString("userId")
                                            ?: "",

                                    staffName =
                                        doc.getString("staffName")
                                            ?: "Staff",

                                    lat = lat,

                                    lng = lng,

                                    siteName =
                                        doc.getString("siteName")
                                            ?: "",

                                    checkedIn = true,

                                    checkedInAt =
                                        doc.getLong("checkedInAt")
                                            ?: 0L,

                                    timestamp =
                                        doc.getLong("timestamp")
                                            ?: 0L,

                                    batteryLevel =
                                        (doc.getLong("batteryLevel")
                                            ?: 0L).toInt()
                                )
                            )
                        }
                    }

                    staffLocations = list
                }
            }
    }

    // Route history screen
    if (selectedSessionId != null) {

        RouteHistoryScreen(

            sessionId = selectedSessionId!!,

            staffName = selectedStaffName,

            onBack = {
                selectedSessionId = null
            }
        )

        return
    }

    // Session history screen
    if (selectedStaffUserId != null) {

        SessionHistoryScreen(

            userId = selectedStaffUserId!!,

            staffName = selectedStaffName,

            onSessionSelected = { sessionId ->

                selectedSessionId = sessionId
            },

            onBack = {
                selectedStaffUserId = null
            }
        )

        return
    }

    val cameraPositionState =
        rememberCameraPositionState {

            position = CameraPosition.fromLatLngZoom(
                LatLng(7.8731, 80.7718),
                7f
            )
        }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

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
                        text = "Live Staff Map",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )

                    Text(
                        text = "${staffLocations.size} staff active",
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Map
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {

                staffLocations.forEach { staff ->

                    Marker(

                        state = MarkerState(
                            position = LatLng(
                                staff.lat,
                                staff.lng
                            )
                        ),

                        title = staff.staffName,

                        snippet = staff.siteName,

                        onClick = {

                            selectedStaff = staff

                            true
                        }
                    )
                }
            }
        }

        // Bottom info card
        selectedStaff?.let { staff ->

            val checkedInDuration =
                currentTime - staff.checkedInAt

            val durationHours =
                TimeUnit.MILLISECONDS.toHours(
                    checkedInDuration
                )

            val durationMinutes =
                TimeUnit.MILLISECONDS.toMinutes(
                    checkedInDuration
                ) % 60

            val checkedInTime =
                SimpleDateFormat(
                    "h:mm a",
                    Locale.getDefault()
                ).format(
                    Date(staff.checkedInAt)
                )

            val updatedAgo =
                currentTime - staff.timestamp

            val updatedMinutes =
                TimeUnit.MILLISECONDS.toMinutes(updatedAgo)

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),

                shape = RoundedCornerShape(24.dp),

                elevation = CardDefaults.cardElevation(10.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "👤 ${staff.staffName}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("🏢 ${staff.siteName}")

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("🟢 Live")

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = when {

                            staff.batteryLevel >= 50 ->
                                "🔋 Battery: ${staff.batteryLevel}%"

                            staff.batteryLevel >= 20 ->
                                "🟡 Battery: ${staff.batteryLevel}%"

                            else ->
                                "🔴 Battery: ${staff.batteryLevel}%"
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "🕒 Checked In: $checkedInTime"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "⏱ Duration: ${durationHours}h ${durationMinutes}m"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "📍 Updated ${updatedMinutes} mins ago"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row {

                        Button(
                            onClick = {

                                selectedStaffUserId =
                                    staff.userId

                                selectedStaffName =
                                    staff.staffName
                            },

                            modifier = Modifier.weight(1f)
                        ) {

                            Text("View Route")
                        }

                        Spacer(
                            modifier = Modifier.width(12.dp)
                        )

                        OutlinedButton(
                            onClick = {
                                selectedStaff = null
                            },

                            modifier = Modifier.weight(1f)
                        ) {

                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}