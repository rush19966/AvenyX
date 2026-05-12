package com.avenyx.app.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.avenyx.app.MainActivity
import com.avenyx.app.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService :
    FirebaseMessagingService() {

    override fun onMessageReceived(
        message: RemoteMessage
    ) {

        super.onMessageReceived(message)

        val title =
            message.notification?.title ?: "AvenyX"

        val body =
            message.notification?.body ?: ""

        showNotification(title, body)
    }

    private fun showNotification(
        title: String,
        body: String
    ) {

        val channelId = "avenyx_notifications"

        // OPEN APP WHEN CLICKED
        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        val pendingIntent =
            PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

        // CREATE CHANNEL
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel =
                NotificationChannel(

                    channelId,

                    "AvenyX Notifications",

                    NotificationManager.IMPORTANCE_HIGH
                )

            val manager =
                getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(channel)
        }

        // BUILD NOTIFICATION
        val builder =
            NotificationCompat.Builder(
                this,
                channelId
            )

                .setSmallIcon(R.mipmap.ic_launcher)

                .setContentTitle(title)

                .setContentText(body)

                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )

                .setContentIntent(pendingIntent)

                .setAutoCancel(true)

        NotificationManagerCompat
            .from(this)
            .notify(
                System.currentTimeMillis().toInt(),
                builder.build()
            )
    }
}