package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class LeaveRequestModel(

    val id: String = "",

    val leaveType: String = "",

    val startDate: Long = 0L,

    val endDate: Long = 0L,

    val days: Int = 0,

    val reason: String = "",

    val status: String = "",

    val submittedAt: Long = 0L,

    val approvedBy: String = "",

    val approvedAt: Long = 0L
)

@Composable
fun LeaveHistoryScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val userId =
        auth.currentUser?.uid ?: ""

    var requests by remember {
        mutableStateOf(listOf<LeaveRequestModel>())
    }

    fun loadRequests() {

        firestore.collection("leave_requests")
            .whereEqualTo("userId", userId)
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        LeaveRequestModel(

                            id = it.id,

                            leaveType =
                                it.getString("leaveType")
                                    ?: "",

                            startDate =
                                it.getLong("startDate")
                                    ?: 0L,

                            endDate =
                                it.getLong("endDate")
                                    ?: 0L,

                            days =
                                (it.getLong("days")
                                    ?: 0L).toInt(),

                            reason =
                                it.getString("reason")
                                    ?: "",

                            status =
                                it.getString("status")
                                    ?: "pending",

                            submittedAt =
                                it.getLong("submittedAt")
                                    ?: 0L,

                            approvedBy =
                                it.getString("approvedBy")
                                    ?: "",

                            approvedAt =
                                it.getLong("approvedAt")
                                    ?: 0L
                        )
                    }

                        .sortedByDescending {
                            it.submittedAt
                        }
            }
    }

    LaunchedEffect(Unit) {
        loadRequests()
    }

    val dateFormat =
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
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
                    text = "My Leave History",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${requests.size} requests",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(requests) { request ->

                val statusColor =
                    when (request.status) {

                        "approved" ->
                            Color(0xFF00C853)

                        "rejected" ->
                            Color.Red

                        "cancelled" ->
                            Color.Gray

                        else ->
                            Color(0xFFFFB300)
                    }

                Card(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                        .fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(

                        containerColor =

                            if (isDark)

                                Color.White.copy(alpha = 0.07f)

                            else

                                MaterialTheme.colorScheme.surfaceVariant
                    ),

                    border =

                        if (isDark)

                            BorderStroke(
                                1.dp,
                                Color.White.copy(alpha = 0.06f)
                            )

                        else null,

                    elevation = CardDefaults.cardElevation(

                        defaultElevation =
                            if (isDark) 0.dp
                            else 4.dp
                    )
                ) {

                    Column(
                        modifier = Modifier

                            .background(

                                if (isDark)

                                    Brush.verticalGradient(

                                        colors = listOf(

                                            Color.White.copy(alpha = 0.10f),

                                            Color.White.copy(alpha = 0.025f)
                                        )
                                    )

                                else

                                    Brush.verticalGradient(

                                        colors = listOf(

                                            MaterialTheme.colorScheme.surfaceVariant,

                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                            )

                            .padding(20.dp)
                    ) {

                        Text(
                            text = request.leaveType,

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text =
                                "📅 ${
                                    dateFormat.format(
                                        Date(request.startDate)
                                    )
                                } → ${
                                    dateFormat.format(
                                        Date(request.endDate)
                                    )
                                }",

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text =
                                "⏱ ${request.days} day(s)",

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text =
                                "📝 ${request.reason}",

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        if (request.status != "pending") {

                            Spacer(modifier = Modifier.height(10.dp))

                            val approvedDate =
                                if (request.approvedAt > 0L)
                                    SimpleDateFormat(
                                        "dd MMM yyyy • h:mm a",
                                        Locale.getDefault()
                                    ).format(
                                        Date(request.approvedAt)
                                    )
                                else
                                    "-"

                            Text(
                                text =
                                    "👤 Action By: ${request.approvedBy}",

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text =
                                    "🕒 Action Time: $approvedDate",

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(

                            color =
                                statusColor.copy(alpha = 0.15f),

                            shape = RoundedCornerShape(50)
                        ) {

                            Text(
                                text = request.status.uppercase(),

                                color = statusColor,

                                fontFamily = JosefinSans,

                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 6.dp
                                )
                            )
                        }

                        // Cancel leave
                        if (
                            request.status == "pending" ||

                            (
                                    request.status == "approved" &&
                                            request.startDate >
                                            System.currentTimeMillis()
                                    )
                        ) {

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(

                                onClick = {

                                    firestore.collection("leave_requests")
                                        .document(request.id)
                                        .update(
                                            mapOf(
                                                "status" to "cancelled"
                                            )
                                        )

                                        .addOnSuccessListener {

                                            // Restore balances if approved
                                            if (request.status == "approved") {

                                                val userRef =
                                                    firestore.collection("users")
                                                        .document(userId)

                                                userRef.get()
                                                    .addOnSuccessListener { userDoc ->

                                                        when (request.leaveType) {

                                                            "Annual Leave" -> {

                                                                val balance =
                                                                    userDoc.getLong(
                                                                        "annualLeaveBalance"
                                                                    ) ?: 14

                                                                userRef.update(
                                                                    "annualLeaveBalance",
                                                                    balance + request.days
                                                                )
                                                            }

                                                            "Casual Leave" -> {

                                                                val balance =
                                                                    userDoc.getLong(
                                                                        "casualLeaveBalance"
                                                                    ) ?: 7

                                                                userRef.update(
                                                                    "casualLeaveBalance",
                                                                    balance + request.days
                                                                )
                                                            }

                                                            "Recovery Leave" -> {

                                                                val balance =
                                                                    userDoc.getLong(
                                                                        "recoveryLeaveBalance"
                                                                    ) ?: 0

                                                                userRef.update(
                                                                    "recoveryLeaveBalance",
                                                                    balance + request.days
                                                                )
                                                            }

                                                            "Medical Leave" -> {

                                                                val used =
                                                                    userDoc.getLong(
                                                                        "medicalLeaveUsed"
                                                                    ) ?: 0

                                                                userRef.update(
                                                                    "medicalLeaveUsed",
                                                                    used - request.days
                                                                )
                                                            }
                                                        }
                                                    }
                                            }

                                            loadRequests()
                                        }
                                },

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    "Cancel Leave",

                                    fontFamily = JosefinSans
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}