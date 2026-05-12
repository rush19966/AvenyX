package com.avenyx.app.tracking

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object LocationRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun updateLocation(lat: Double, lng: Double) {

        val uid = auth.currentUser?.uid ?: return

        val data = hashMapOf(
            "userId" to uid,
            "latitude" to lat,
            "longitude" to lng,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("staff_locations")
            .document(uid)
            .set(data)
    }
}