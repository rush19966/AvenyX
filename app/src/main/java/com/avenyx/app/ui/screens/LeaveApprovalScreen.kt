package com.avenyx.app.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class ApprovalLeaveModel(

    val id: String = "",

    val userId: String = "",

    val staffName: String = "",

    val leaveType: String = "",

    val startDate: Long = 0L,

    val endDate: Long = 0L,

    val days: Int = 0,

    val reason: String = "",

    val status: String = ""
)

@Composable
fun LeaveApprovalScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val approverName =
        auth.currentUser?.email ?: "Manager"

    var requests by remember {
        mutableStateOf(listOf<ApprovalLeaveModel>())
    }

    fun loadRequests() {

        firestore.collection("leave_requests")
            .whereEqualTo("status", "pending")
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        ApprovalLeaveModel(

                            id = it.id,

                            userId =
                                it.getString("userId")
                                    ?: "",

                            staffName =
                                it.getString("staffName")
                                    ?: "",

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
                                    ?: ""
                        )
                    }

                        .sortedBy {
                            it.startDate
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
                    text = "Leave Approvals",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${requests.size} pending requests",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(requests) { request ->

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

                    elevation =
                        CardDefaults.cardElevation(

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
                            text = request.staffName,

                            style =
                                MaterialTheme.typography.titleLarge,

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "📄 ${request.leaveType}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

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

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text =
                                "⏱ ${request.days} day(s)",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text =
                                "📝 ${request.reason}",

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row {

                            // APPROVE
                            Button(
                                onClick = {

                                    firestore.collection("leave_requests")
                                        .document(request.id)
                                        .update(
                                            mapOf(

                                                "status" to "approved",

                                                "approvedBy" to approverName,

                                                "approvedAt" to
                                                        System.currentTimeMillis()
                                            )
                                        )

                                        .addOnSuccessListener {

                                            // Deduct balances
                                            val userRef =
                                                firestore.collection("users")
                                                    .document(request.userId)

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
                                                                balance - request.days
                                                            )
                                                        }

                                                        "Casual Leave" -> {

                                                            val balance =
                                                                userDoc.getLong(
                                                                    "casualLeaveBalance"
                                                                ) ?: 7

                                                            userRef.update(
                                                                "casualLeaveBalance",
                                                                balance - request.days
                                                            )
                                                        }

                                                        "Recovery Leave" -> {

                                                            val balance =
                                                                userDoc.getLong(
                                                                    "recoveryLeaveBalance"
                                                                ) ?: 0

                                                            userRef.update(
                                                                "recoveryLeaveBalance",
                                                                balance - request.days
                                                            )
                                                        }

                                                        "Medical Leave" -> {

                                                            val used =
                                                                userDoc.getLong(
                                                                    "medicalLeaveUsed"
                                                                ) ?: 0

                                                            userRef.update(
                                                                "medicalLeaveUsed",
                                                                used + request.days
                                                            )
                                                        }
                                                    }
                                                }

                                            firestore.collection("user_notifications")
                                                .add(
                                                    hashMapOf(

                                                        "userId" to request.userId,

                                                        "title" to "Leave Approved",

                                                        "message" to
                                                                "Your ${request.leaveType} has been approved",

                                                        "type" to "leave",

                                                        "isRead" to false,

                                                        "timestamp" to
                                                                System.currentTimeMillis()
                                                    )
                                                )

                                            Toast.makeText(
                                                context,
                                                "Leave Approved",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            loadRequests()
                                        }
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    "Approve",

                                    fontFamily = JosefinSans
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            // REJECT
                            OutlinedButton(
                                onClick = {

                                    firestore.collection("leave_requests")
                                        .document(request.id)
                                        .update(
                                            mapOf(

                                                "status" to "rejected",

                                                "approvedBy" to approverName,

                                                "approvedAt" to
                                                        System.currentTimeMillis()
                                            )
                                        )

                                        .addOnSuccessListener {

                                            firestore.collection("user_notifications")
                                                .add(
                                                    hashMapOf(

                                                        "userId" to request.userId,

                                                        "title" to "Leave Rejected",

                                                        "message" to
                                                                "Your ${request.leaveType} has been rejected",

                                                        "type" to "leave",

                                                        "isRead" to false,

                                                        "timestamp" to
                                                                System.currentTimeMillis()
                                                    )
                                                )

                                            Toast.makeText(
                                                context,
                                                "Leave Rejected",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            loadRequests()
                                        }
                                },

                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),

                                shape = RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    "Reject",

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