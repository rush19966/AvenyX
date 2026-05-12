package com.avenyx.app.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.services.LocationService
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit
import com.avenyx.app.ui.theme.dashboardGradient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.sp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import android.content.IntentFilter
import android.os.BatteryManager

@SuppressLint("MissingPermission")
@Composable
fun TrackingScreen(
    vm: AuthViewModel,
    site: Site?,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    fun getBatteryLevel(): Int {

        val batteryStatus = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level =
            batteryStatus?.getIntExtra(
                BatteryManager.EXTRA_LEVEL,
                -1
            ) ?: -1

        val scale =
            batteryStatus?.getIntExtra(
                BatteryManager.EXTRA_SCALE,
                -1
            ) ?: -1

        return ((level.toFloat() / scale.toFloat()) * 100).toInt()
    }

    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    val userId = auth.currentUser?.uid ?: ""

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var checkedIn by remember {
        mutableStateOf(false)
    }

    var checkedInAt by remember {
        mutableStateOf<Long?>(null)
    }

    var durationText by remember {
        mutableStateOf("0h 0m 0s")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var currentSessionId by remember {
        mutableStateOf<String?>(null)
    }

    // Listen for tracking state
    LaunchedEffect(Unit) {

        firestore.collection("staff_locations")
            .document(userId)
            .addSnapshotListener { doc, _ ->

                if (doc != null && doc.exists()) {

                    checkedIn =
                        doc.getBoolean("checkedIn") ?: false

                    checkedInAt =
                        doc.getLong("checkedInAt")

                    currentSessionId =
                        doc.getString("sessionId")

                } else {

                    checkedIn = false
                    checkedInAt = null
                    currentSessionId = null
                }
            }
    }

    // Live timer
    LaunchedEffect(checkedIn, checkedInAt) {

        while (checkedIn && checkedInAt != null) {

            val diff =
                System.currentTimeMillis() - (checkedInAt ?: 0L)

            val hours =
                TimeUnit.MILLISECONDS.toHours(diff)

            val minutes =
                TimeUnit.MILLISECONDS.toMinutes(diff) % 60

            val seconds =
                TimeUnit.MILLISECONDS.toSeconds(diff) % 60

            durationText =
                "${hours}h ${minutes}m ${seconds}s"

            delay(1000)
        }

        if (!checkedIn) {
            durationText = "0h 0m 0s"
        }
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
            .verticalScroll(
                rememberScrollState()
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
                    .align(Alignment.BottomStart)
                    .padding(22.dp)
            ) {

                Text(
                    text = "Site Tracking",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Track field activity",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Site card
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Selected Site",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = site?.name ?: "No Site Selected",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF007F73)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = site?.address ?: "",
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Status card
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        if (checkedIn)
                            "Currently Checked In"
                        else
                            "Currently Checked Out",

                    color =
                        if (checkedIn)
                            Color(0xFF00C853)
                        else
                            Color.Red
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = durationText,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Buttons
        Column(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {

            // CHECK IN
            Button(
                onClick = {

                    if (checkedIn) return@Button

                    loading = true

                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        null
                    ).addOnSuccessListener { location ->

                        loading = false

                        if (location != null) {

                            firestore.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener { userDoc ->

                                    val staffName =
                                        userDoc.getString("name")
                                            ?: userDoc.getString("email")
                                            ?: "Unknown Staff"

                                    val now =
                                        System.currentTimeMillis()

                                    val batteryLevel =
                                        getBatteryLevel()

                                    val sessionRef =
                                        firestore.collection("tracking_sessions")
                                            .document()

                                    currentSessionId =
                                        sessionRef.id

                                    val data = hashMapOf(

                                        "userId" to userId,

                                        "sessionId" to currentSessionId,

                                        "staffName" to staffName,

                                        "siteId" to (site?.id ?: ""),

                                        "siteName" to (site?.name ?: ""),

                                        "siteAddress" to (site?.address ?: ""),

                                        "lat" to location.latitude,

                                        "lng" to location.longitude,

                                        "checkedIn" to true,

                                        "checkedInAt" to now,

                                        "checkedOutAt" to null,

                                        "batteryLevel" to batteryLevel,

                                        "batteryAtCheckIn" to batteryLevel,

                                        "timestamp" to now
                                    )

                                    firestore.collection("staff_locations")
                                        .document(userId)
                                        .set(data)

                                        .addOnSuccessListener {

                                            // Save first route point
                                            val routeData = hashMapOf(

                                                "sessionId" to currentSessionId,

                                                "userId" to userId,

                                                "staffName" to staffName,

                                                "siteName" to (site?.name ?: ""),

                                                "lat" to location.latitude,

                                                "lng" to location.longitude,

                                                "timestamp" to now
                                            )

                                            firestore.collection("staff_route_history")
                                                .add(routeData)

                                            // Save tracking session
                                            sessionRef.set(
                                                hashMapOf(

                                                    "sessionId" to currentSessionId,

                                                    "userId" to userId,

                                                    "staffName" to staffName,

                                                    "siteId" to (site?.id ?: ""),

                                                    "siteName" to (site?.name ?: ""),

                                                    "checkInTime" to now,

                                                    "checkOutTime" to 0L,

                                                    "totalDuration" to 0L,

                                                    "eligibleRecoveryLeave" to false,

                                                    "recoveryLeaveGranted" to false
                                                )
                                            )

                                            // Save recent site
                                            site?.let {

                                                firestore.collection("user_recent_sites")
                                                    .document(userId)
                                                    .collection("sites")
                                                    .document(it.id)
                                                    .set(
                                                        mapOf(
                                                            "siteId" to it.id,
                                                            "name" to it.name,
                                                            "address" to it.address,
                                                            "timestamp" to System.currentTimeMillis()
                                                        )
                                                    )
                                            }

                                            val intent = Intent(
                                                context,
                                                LocationService::class.java
                                            )

                                            context.startForegroundService(intent)

                                            Toast.makeText(
                                                context,
                                                "Checked In",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }

                        } else {

                            Toast.makeText(
                                context,
                                "Unable to get location",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),

                enabled = !loading && !checkedIn,

                shape = RoundedCornerShape(16.dp)
            ) {

                Icon(Icons.Default.LocationOn, null)

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    if (loading)
                        "Checking In..."
                    else
                        "Check In"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CHECK OUT
            OutlinedButton(

                onClick = {

                    if (!checkedIn) return@OutlinedButton

                    val checkOutTime =
                        System.currentTimeMillis()

                    val batteryAtCheckOut =
                        getBatteryLevel()

                    val totalDuration =
                        checkOutTime - (checkedInAt ?: checkOutTime)

                    firestore.collection("staff_locations")
                        .document(userId)
                        .update(
                            mapOf(
                                "checkedIn" to false,
                                "checkedOutAt" to checkOutTime,
                                "checkedInAt" to null,
                                "batteryAtCheckOut" to batteryAtCheckOut
                            )
                        )

                        .addOnSuccessListener {

                            currentSessionId?.let { sessionId ->

                                val calendar =
                                    java.util.Calendar.getInstance()

                                val dayOfWeek =
                                    calendar.get(
                                        java.util.Calendar.DAY_OF_WEEK
                                    )

                                val isWeekend =
                                    dayOfWeek ==
                                            java.util.Calendar.SATURDAY ||

                                            dayOfWeek ==
                                            java.util.Calendar.SUNDAY

                                val workedHours =
                                    TimeUnit.MILLISECONDS.toHours(
                                        totalDuration
                                    )

                                val todayCalendar =
                                    java.util.Calendar.getInstance()

                                todayCalendar.set(
                                    java.util.Calendar.HOUR_OF_DAY,
                                    0
                                )

                                todayCalendar.set(
                                    java.util.Calendar.MINUTE,
                                    0
                                )

                                todayCalendar.set(
                                    java.util.Calendar.SECOND,
                                    0
                                )

                                todayCalendar.set(
                                    java.util.Calendar.MILLISECOND,
                                    0
                                )

                                val startOfDay =
                                    todayCalendar.timeInMillis

                                val endOfDay =
                                    startOfDay +
                                            (24 * 60 * 60 * 1000)

                                firestore.collection("holidays")

                                    .whereGreaterThanOrEqualTo(
                                        "date",
                                        startOfDay
                                    )

                                    .whereLessThan(
                                        "date",
                                        endOfDay
                                    )

                                    .get()

                                    .addOnSuccessListener { holidayResult ->

                                        val isHoliday =
                                            !holidayResult.isEmpty

                                        val eligibleRecoveryLeave =

                                            workedHours >= 8 &&
                                                    (
                                                            isWeekend ||
                                                                    isHoliday
                                                            )

                                        firestore.collection(
                                            "tracking_sessions"
                                        )
                                            .document(sessionId)

                                            .update(
                                                mapOf(

                                                    "checkOutTime" to checkOutTime,

                                                    "totalDuration" to totalDuration,

                                                    "eligibleRecoveryLeave" to
                                                            eligibleRecoveryLeave
                                                )
                                            )
                                    }
                            }

                            val intent = Intent(
                                context,
                                LocationService::class.java
                            )

                            context.stopService(intent)

                            Toast.makeText(
                                context,
                                "Checked Out",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),

                enabled = checkedIn,

                shape = RoundedCornerShape(16.dp)
            ) {

                Icon(Icons.Default.Stop, null)

                Spacer(modifier = Modifier.width(8.dp))

                Text("Check Out")
            }
        }
    }
}