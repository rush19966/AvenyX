package com.avenyx.app.services

import com.avenyx.app.data.model.User
import com.google.firebase.auth.FirebaseAuth

object AuthManager {

    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUser(): User? {
        val u = auth.currentUser ?: return null
        return User(userId = u.uid, email = u.email ?: "")
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = getCurrentUser()
                if (user != null) onSuccess(user)
                else onError("User not found after login")
            }
            .addOnFailureListener {
                onError(it.message ?: "Login failed")
            }
    }

    fun signup(
        email: String,
        password: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = getCurrentUser()
                if (user != null) onSuccess(user)
                else onError("User not created properly")
            }
            .addOnFailureListener {
                onError(it.message ?: "Registration failed")
            }
    }

    fun logout() {
        auth.signOut()
    }
}