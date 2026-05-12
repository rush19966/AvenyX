package com.avenyx.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.avenyx.app.navigation.AppNavigation
import com.avenyx.app.services.LeaveBalanceResetWorker
import com.avenyx.app.ui.theme.AvenyXTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private val LOCATION_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)

        // SAVE FCM TOKEN
        saveFCMToken()

        // Start yearly leave reset worker
        startLeaveResetWorker()

        // Request location permission
        checkLocationPermission()

        setContent {

            var themeMode by remember {

                mutableStateOf(
                    com.avenyx.app.ui.theme.ThemePreference
                        .getTheme(this)
                )
            }

            AvenyXTheme(
                themeMode = themeMode
            ) {

                AppNavigation(

                    onThemeChanged = {

                        themeMode =
                            com.avenyx.app.ui.theme.ThemePreference
                                .getTheme(this)
                    }
                )
            }
        }
    }

    // SAVE FIREBASE CLOUD MESSAGING TOKEN
    private fun saveFCMToken() {

        val userId =
            FirebaseAuth.getInstance()
                .currentUser?.uid ?: return

        FirebaseMessaging.getInstance()
            .token

            .addOnSuccessListener { token ->

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)

                    .update(
                        "fcmToken",
                        token
                    )

                Log.d(
                    "FCM_TOKEN",
                    token
                )
            }
    }

    // Leave reset worker
    private fun startLeaveResetWorker() {

        val workRequest =

            PeriodicWorkRequestBuilder<
                    LeaveBalanceResetWorker>(
                1,
                TimeUnit.DAYS
            ).build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(

                "leave_reset_worker",

                ExistingPeriodicWorkPolicy.KEEP,

                workRequest
            )
    }

    // Location permission
    private fun checkLocationPermission() {

        val fineLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            )

        val coarseLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

        if (
            fineLocation != PackageManager.PERMISSION_GRANTED ||

            coarseLocation != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(

                this,

                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),

                LOCATION_PERMISSION_CODE
            )
        }
    }

    // Silent permission handling
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == LOCATION_PERMISSION_CODE) {

            // Silent handling
        }
    }
}