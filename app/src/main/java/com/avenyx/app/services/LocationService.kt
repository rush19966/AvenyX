package com.avenyx.app.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.avenyx.app.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random
import android.content.Context
import android.content.IntentFilter
import android.os.BatteryManager

class LocationService : Service() {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    private val handler =
        Handler(Looper.getMainLooper())

    private fun getBatteryLevel(): Int {

        val batteryStatus = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryStatus?.getIntExtra(
            BatteryManager.EXTRA_LEVEL,
            -1
        ) ?: -1

        val scale = batteryStatus?.getIntExtra(
            BatteryManager.EXTRA_SCALE,
            -1
        ) ?: -1

        return (
                (level.toFloat() / scale.toFloat()) * 100
                ).toInt()
    }

    override fun onCreate() {
        super.onCreate()

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        startForeground(
            1,
            createNotification()
        )

        startRandomTracking()
    }

    // Start randomized tracking
    private fun startRandomTracking() {

        scheduleNextUpdate()
    }

    // Random update cycle
    private fun scheduleNextUpdate() {

        // TESTING
        // 1 minute updates

        val randomMinutes =
            Random.nextLong(15, 61)

        val delayMillis =
            randomMinutes * 60 * 1000

        handler.postDelayed({

            uploadCurrentLocation()

            // Continue loop
            scheduleNextUpdate()

        }, delayMillis)
    }

    @SuppressLint("MissingPermission")
    private fun uploadCurrentLocation() {

        val userId =
            auth.currentUser?.uid ?: return

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location == null) return@addOnSuccessListener

            val now =
                System.currentTimeMillis()

            // Update live staff location
            firestore.collection("staff_locations")
                .document(userId)
                .update(
                    mapOf(
                        "lat" to location.latitude,
                        "lng" to location.longitude,
                        "timestamp" to now,
                        "checkedIn" to true,
                        "batteryLevel" to getBatteryLevel()
                    )
                )

            // Save route history point
            firestore.collection("staff_locations")
                .document(userId)
                .get()
                .addOnSuccessListener { doc ->

                    val sessionId =
                        doc.getString("sessionId") ?: ""

                    if (sessionId.isBlank()) return@addOnSuccessListener

                    val routeData = hashMapOf(

                        "sessionId" to sessionId,

                        "userId" to userId,

                        "staffName" to (
                                doc.getString("staffName")
                                    ?: "Staff"
                                ),

                        "siteName" to (
                                doc.getString("siteName")
                                    ?: ""
                                ),

                        "lat" to location.latitude,

                        "lng" to location.longitude,

                        "timestamp" to now
                    )

                    firestore.collection("staff_route_history")
                        .add(routeData)
                }
        }
    }

    // Foreground notification
    private fun createNotification(): Notification {

        val channelId = "tracking_channel"

        val channel = NotificationChannel(
            channelId,
            "Tracking Service",
            NotificationManager.IMPORTANCE_LOW
        )

        val manager =
            getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(channel)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Tracking Active")
            .setContentText("Background location tracking enabled")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()

        handler.removeCallbacksAndMessages(null)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}