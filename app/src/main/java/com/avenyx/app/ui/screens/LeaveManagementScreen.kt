package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class LeaveManagementModel(

    val id: String = "",

    val userId: String = "",

    val staffName: String = "",

    val leaveType: String = "",

    val startDate: Long = 0L,

    val endDate: Long = 0L,

    val days: Int = 0,

    val reason: String = "",

    val status: String = "",

    val approvedBy: String = "",

    val approvedAt: Long = 0L,

    val eligibleRecoveryLeave: Boolean = false,

    val recoveryLeaveGranted: Boolean = false,
)

@Composable
fun LeaveManagementScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var search by remember {
        mutableStateOf("")
    }

    var requests by remember {
        mutableStateOf(listOf<LeaveManagementModel>())
    }

    var recoverySessions by remember {
        mutableStateOf(listOf<LeaveManagementModel>())
    }

    var selectedFilter by remember {
        mutableStateOf("all")
    }

    var selectedTab by remember {
        mutableStateOf("leave_requests")
    }

    fun loadData() {

        // Leave requests
        firestore.collection("leave_requests")
            .get()

            .addOnSuccessListener { result ->

                requests =
                    result.documents.map {

                        LeaveManagementModel(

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
                                    ?: "",

                            approvedBy =
                                it.getString("approvedBy")
                                    ?: "",

                            approvedAt =
                                it.getLong("approvedAt")
                                    ?: 0L
                        )
                    }

                        .sortedByDescending {
                            it.startDate
                        }
            }

        // Recovery leave eligible sessions
        firestore.collection("tracking_sessions")
            .whereEqualTo(
                "eligibleRecoveryLeave",
                true
            )
            .get()

            .addOnSuccessListener { result ->

                recoverySessions =
                    result.documents.map {

                        LeaveManagementModel(

                            id = it.id,

                            userId =
                                it.getString("userId")
                                    ?: "",

                            staffName =
                                it.getString("staffName")
                                    ?: "",

                            leaveType =
                                "Recovery Leave",

                            startDate =
                                it.getLong("checkInTime")
                                    ?: 0L,

                            endDate =
                                it.getLong("checkOutTime")
                                    ?: 0L,

                            days = 1,

                            reason =
                                "Worked on weekend/holiday",

                            status =
                                if (
                                    it.getBoolean(
                                        "recoveryLeaveGranted"
                                    ) == true
                                ) {
                                    "granted"
                                } else {
                                    "pending"
                                },

                            eligibleRecoveryLeave =
                                it.getBoolean(
                                    "eligibleRecoveryLeave"
                                ) ?: false,

                            recoveryLeaveGranted =
                                it.getBoolean(
                                    "recoveryLeaveGranted"
                                ) ?: false
                        )
                    }

                        .sortedByDescending {
                            it.startDate
                        }
            }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    val activeList =
        if (selectedTab == "leave_requests")
            requests
        else
            recoverySessions

    val filteredRequests =
        activeList.filter {

            val matchesSearch =
                it.staffName.contains(
                    search,
                    ignoreCase = true
                )

            val matchesFilter = when (selectedFilter) {

                "all" -> true

                else ->
                    it.status.equals(
                        selectedFilter,
                        ignoreCase = true
                    )
            }

            matchesSearch && matchesFilter
        }

    val pendingCount =
        activeList.count {
            it.status == "pending"
        }

    val approvedCount =
        activeList.count {
            it.status == "approved" ||
                    it.status == "granted"
        }

    val rejectedCount =
        activeList.count {
            it.status == "rejected"
        }

    val cancelledCount =
        activeList.count {
            it.status == "cancelled"
        }

    val dateFormat =
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

    val dateTimeFormat =
        SimpleDateFormat(
            "dd MMM yyyy • h:mm a",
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
                    text = "Leave Management",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${activeList.size} records",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tabs
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            FilterChip(
                selected =
                    selectedTab == "leave_requests",

                onClick = {
                    selectedTab = "leave_requests"
                },

                label = {
                    Text(
                        "Leave Requests",
                        fontFamily = JosefinSans
                    )
                }
            )

            FilterChip(
                selected =
                    selectedTab == "recovery",

                onClick = {
                    selectedTab = "recovery"
                },

                label = {
                    Text(
                        "Recovery Leave",
                        fontFamily = JosefinSans
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search
        OutlinedTextField(
            value = search,

            onValueChange = {
                search = it
            },

            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },

            placeholder = {
                Text(
                    "Search employee...",

                    fontFamily = JosefinSans
                )
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),

            shape = RoundedCornerShape(18.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Stats
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            LeaveStatCard(
                "Pending",
                pendingCount,
                Modifier.weight(1f)
            )

            LeaveStatCard(
                "Approved",
                approvedCount,
                Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            LeaveStatCard(
                "Rejected",
                rejectedCount,
                Modifier.weight(1f)
            )

            LeaveStatCard(
                "Cancelled",
                cancelledCount,
                Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            items(
                listOf(
                    "all",
                    "pending",
                    "approved",
                    "rejected",
                    "cancelled",
                    "granted"
                )
            ) { filter ->

                FilterChip(
                    selected =
                        selectedFilter == filter,

                    onClick = {
                        selectedFilter = filter
                    },

                    label = {

                        Text(
                            text = filter.uppercase(),

                            fontFamily = JosefinSans,

                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // LIST
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(filteredRequests) { request ->

                val statusColor =
                    when (request.status) {

                        "approved",
                        "granted" ->
                            Color(0xFF00C853)

                        "rejected" ->
                            Color.Red

                        "cancelled" ->
                            Color.Gray

                        else ->
                            Color(0xFFFFB300)
                    }

                val leaveColor =
                    when (request.leaveType.lowercase()) {

                        "annual leave" ->
                            Color(0xFF2979FF)

                        "casual leave" ->
                            Color(0xFFFF9800)

                        "medical leave" ->
                            Color(0xFFE53935)

                        "recovery leave" ->
                            Color(0xFF8E24AA)

                        else ->
                            Color(0xFF00C6A7)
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

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(
                                        leaveColor.copy(alpha = 0.15f),
                                        RoundedCornerShape(14.dp)
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = request.staffName
                                        .take(1)
                                        .uppercase(),

                                    color = leaveColor,

                                    fontFamily = JosefinSans
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = request.staffName,

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    fontFamily = JosefinSans,

                                    color =
                                        MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(
                                    modifier = Modifier.height(2.dp)
                                )

                                Text(
                                    text = request.leaveType,

                                    color = leaveColor,

                                    style =
                                        MaterialTheme.typography.labelMedium,

                                    fontFamily = JosefinSans
                                )
                            }

                            Surface(
                                color =
                                    statusColor.copy(alpha = 0.15f),

                                shape =
                                    RoundedCornerShape(50)
                            ) {

                                Text(
                                    text =
                                        request.status.uppercase(),

                                    color = statusColor,

                                    style =
                                        MaterialTheme.typography.labelMedium,

                                    fontFamily = JosefinSans,

                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement =
                                Arrangement.SpaceBetween,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text =
                                    "${
                                        dateFormat.format(
                                            Date(request.startDate)
                                        )
                                    } → ${
                                        dateFormat.format(
                                            Date(request.endDate)
                                        )
                                    }",

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text =
                                    "${request.days} day(s)",

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = request.reason,

                            style =
                                MaterialTheme.typography.bodyMedium,

                            fontFamily = JosefinSans,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (request.recoveryLeaveGranted) {

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Surface(
                                color = Color(0xFF00C853)
                                    .copy(alpha = 0.12f),

                                shape =
                                    RoundedCornerShape(50)
                            ) {

                                Text(
                                    text =
                                        "✅ Recovery Leave Granted",

                                    color =
                                        Color(0xFF00C853),

                                    fontFamily = JosefinSans,

                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }

                        if (
                            request.eligibleRecoveryLeave &&
                            !request.recoveryLeaveGranted
                        ) {

                            Spacer(
                                modifier = Modifier.height(14.dp)
                            )

                            Card(
                                shape = RoundedCornerShape(22.dp),

                                colors =
                                    CardDefaults.cardColors(
                                        containerColor =
                                            if (isDark)
                                                Color(0xFF2A2415)
                                            else
                                                Color(0xFFFFF8E1)
                                    )
                            ) {

                                Column(
                                    modifier =
                                        Modifier.padding(16.dp)
                                ) {

                                    Text(
                                        text =
                                            "⚡ Eligible For Recovery Leave",

                                        color =
                                            Color(0xFFFF8F00),

                                        fontFamily = JosefinSans
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(12.dp)
                                    )

                                    Button(

                                        onClick = {

                                            val userRef =
                                                firestore.collection("users")
                                                    .document(request.userId)

                                            userRef.get()
                                                .addOnSuccessListener { userDoc ->

                                                    val currentBalance =
                                                        userDoc.getLong(
                                                            "recoveryLeaveBalance"
                                                        ) ?: 0

                                                    userRef.update(
                                                        "recoveryLeaveBalance",
                                                        currentBalance + 1
                                                    )

                                                    firestore.collection(
                                                        "tracking_sessions"
                                                    )
                                                        .document(request.id)
                                                        .update(
                                                            "recoveryLeaveGranted",
                                                            true
                                                        )

                                                    firestore.collection(
                                                        "leave_balance_logs"
                                                    )
                                                        .add(
                                                            hashMapOf(

                                                                "userId" to
                                                                        request.userId,

                                                                "staffName" to
                                                                        request.staffName,

                                                                "type" to
                                                                        "recovery_leave",

                                                                "action" to
                                                                        "granted",

                                                                "amount" to 1,

                                                                "timestamp" to
                                                                        System.currentTimeMillis()
                                                            )
                                                        )

                                                    loadData()
                                                }
                                        },

                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(52.dp),

                                        shape = RoundedCornerShape(18.dp)
                                    ) {

                                        Text(
                                            "Grant Recovery Leave",

                                            fontFamily = JosefinSans
                                        )
                                    }
                                }
                            }
                        }

                        if (request.approvedBy.isNotBlank()) {

                            Spacer(
                                modifier = Modifier.height(14.dp)
                            )

                            HorizontalDivider(
                                color =
                                    Color.LightGray.copy(
                                        alpha = 0.4f
                                    )
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text =
                                    if (
                                        request.status ==
                                        "approved"
                                    )
                                        "Approved by ${request.approvedBy}"
                                    else if (
                                        request.status ==
                                        "rejected"
                                    )
                                        "Rejected by ${request.approvedBy}"
                                    else
                                        "Action by ${request.approvedBy}",

                                style =
                                    MaterialTheme.typography.labelMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            Text(
                                text =
                                    dateTimeFormat.format(
                                        Date(request.approvedAt)
                                    ),

                                style =
                                    MaterialTheme.typography.labelMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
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

@Composable
fun LeaveStatCard(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(22.dp),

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
            modifier = Modifier.padding(18.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = value.toString(),

                style =
                    MaterialTheme.typography.headlineSmall,

                fontFamily = JosefinSans,

                color = Color(0xFF00C6A7)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,

                fontFamily = JosefinSans,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}