package com.avenyx.app.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val firestore =
        FirebaseFirestore.getInstance()

    init {

        loadCurrentUser()
    }

    // STATE
    var loading by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var userRole by mutableStateOf<String?>(null)
        private set

    var permissions by mutableStateOf<List<String>>(
        emptyList()
    )
        private set

    fun clearMessage() {
        message = null
    }

    // AUTO LOAD USER
    fun loadCurrentUser() {

        val currentUser =
            auth.currentUser ?: return

        val uid =
            currentUser.uid

        firestore.collection("users")
            .document(uid)
            .get()

            .addOnSuccessListener { doc ->

                val status =
                    doc.getString("status")
                        ?: "pending"

                if (status != "approved") {

                    auth.signOut()

                    userRole = null

                    permissions = emptyList()

                    return@addOnSuccessListener
                }

                val role =
                    doc.getString("role")
                        ?: "field_staff"

                userRole = role

                firestore.collection("roles")
                    .document(role)
                    .get()

                    .addOnSuccessListener { roleDoc ->

                        val rolePermissions =
                            roleDoc.get("permissions")
                                    as? List<String>
                                ?: emptyList()

                        val userPermissions =
                            doc.get("permissions")
                                    as? List<String>
                                ?: emptyList()

                        permissions =
                            (rolePermissions + userPermissions)
                                .distinct()
                    }
            }
    }

    // LOGOUT
    fun logout() {

        auth.signOut()

        userRole = null

        permissions = emptyList()

        message = null
    }

    // PERMISSION CHECK
    fun hasPermission(
        permission: String
    ): Boolean {

        return userRole == "super_admin" ||
                permissions.contains(permission)
    }

    // REGISTER
    // REGISTER
    fun signup(
        name: String,
        email: String,
        password: String,
        department: String
    ) {

        if (
            name.isBlank() ||
            email.isBlank() ||
            password.isBlank() ||
            department.isBlank()
        ) {

            message = "Please fill all fields"

            return
        }

        loading = true

        auth.createUserWithEmailAndPassword(
            email,
            password
        )

            .addOnSuccessListener { result ->

                val uid =
                    result.user?.uid
                        ?: return@addOnSuccessListener

                val userMap = hashMapOf(

                    "userId" to uid,

                    "name" to name,

                    "email" to email,

                    "department" to department,

                    "role" to "pending",

                    "status" to "pending",

                    "permissions" to emptyList<String>(),

                    // Leave balances
                    "annualLeaveBalance" to 14,

                    "casualLeaveBalance" to 7,

                    "recoveryLeaveBalance" to 0,

                    "medicalLeaveUsed" to 0,

                    "createdAt" to
                            System.currentTimeMillis()
                )

                firestore.collection("users")
                    .document(uid)
                    .set(userMap)

                    .addOnSuccessListener {

                        loading = false

                        auth.signOut()

                        message =
                            "Registration successful 🎉 Await admin approval"
                    }

                    .addOnFailureListener {

                        loading = false

                        message =
                            "Failed to save user data"
                    }
            }

            .addOnFailureListener { e ->

                loading = false

                message = when {

                    e.message?.contains(
                        "email address is already in use",
                        true
                    ) == true -> {

                        "This email is already registered"
                    }

                    else -> {
                        "Registration failed"
                    }
                }
            }
    }

    // LOGIN
    fun login(
        email: String,
        password: String
    ) {

        if (
            email.isBlank() ||
            password.isBlank()
        ) {

            message =
                "Please enter email and password"

            return
        }

        loading = true

        auth.signInWithEmailAndPassword(
            email,
            password
        )

            .addOnSuccessListener { result ->

                val uid =
                    result.user?.uid
                        ?: return@addOnSuccessListener

                firestore.collection("users")
                    .document(uid)
                    .get()

                    .addOnSuccessListener { doc ->

                        val status =
                            doc.getString("status")
                                ?: "pending"

                        if (status != "approved") {

                            auth.signOut()

                            loading = false

                            message =
                                "Your account is pending admin approval"

                            return@addOnSuccessListener
                        }

                        // ROLE
                        val role =
                            doc.getString("role")
                                ?: "field_staff"

                        userRole = role

                        // ROLE PERMISSIONS
                        firestore.collection("roles")
                            .document(role)
                            .get()

                            .addOnSuccessListener { roleDoc ->

                                val rolePermissions =
                                    roleDoc.get("permissions")
                                            as? List<String>
                                        ?: emptyList()

                                // USER CUSTOM PERMISSIONS
                                val userPermissions =
                                    doc.get("permissions")
                                            as? List<String>
                                        ?: emptyList()

                                permissions =
                                    (rolePermissions + userPermissions)
                                        .distinct()

                                loading = false

                                FirebaseMessaging.getInstance()
                                    .token

                                    .addOnSuccessListener { token ->

                                        firestore.collection("users")
                                            .document(uid)

                                            .update(
                                                "fcmToken",
                                                token
                                            )
                                    }

                                message =
                                    "LOGIN_SUCCESS"
                            }

                            .addOnFailureListener {

                                loading = false

                                message =
                                    "Failed to load permissions"
                            }
                    }

                    .addOnFailureListener {

                        loading = false

                        message =
                            "Failed to verify user data"
                    }
            }

            .addOnFailureListener { e ->

                loading = false

                message = when {

                    e.message?.contains(
                        "password",
                        true
                    ) == true -> {

                        "Incorrect password"
                    }

                    e.message?.contains(
                        "no user record",
                        true
                    ) == true -> {

                        "User not found"
                    }

                    else -> {
                        "Login failed"
                    }
                }
            }
    }
}