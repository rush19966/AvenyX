package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

data class LeaveBalances(

    val annual: Long = 14,

    val casual: Long = 7,

    val recovery: Long = 0,

    val medicalUsed: Long = 0
)

@Composable
fun LeaveScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val userId =
        auth.currentUser?.uid ?: ""

    var balances by remember {

        mutableStateOf(
            LeaveBalances()
        )
    }

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    // LOAD BALANCES
    LaunchedEffect(Unit) {

        firestore.collection("users")
            .document(userId)
            .get()

            .addOnSuccessListener { doc ->

                balances = LeaveBalances(

                    annual =
                        doc.getLong(
                            "annualLeaveBalance"
                        ) ?: 14,

                    casual =
                        doc.getLong(
                            "casualLeaveBalance"
                        ) ?: 7,

                    recovery =
                        doc.getLong(
                            "recoveryLeaveBalance"
                        ) ?: 0,

                    medicalUsed =
                        doc.getLong(
                            "medicalLeaveUsed"
                        ) ?: 0
                )
            }
    }

    when (currentScreen) {

        "apply" -> {

            ApplyLeaveScreen(
                vm = vm,
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "history" -> {

            LeaveHistoryScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "calendar" -> {

            TeamCalendarScreen(

                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "approvals" -> {

            LeaveApprovalScreen(
                vm = vm,
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "management" -> {

            LeaveManagementScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        "holidays" -> {

            HolidayManagementScreen(
                onBack = {
                    currentScreen = "home"
                }
            )
        }

        else -> {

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
                            text = "Manage staff leave requests",

                            color =
                                Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {

                    // BALANCE CARDS
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        LeaveBalanceCard(
                            title = "Annual",
                            value = balances.annual.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        LeaveBalanceCard(
                            title = "Casual",
                            value = balances.casual.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        LeaveBalanceCard(
                            title = "Recovery",
                            value = balances.recovery.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        LeaveBalanceCard(
                            title = "Medical Used",
                            value = balances.medicalUsed.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // APPLY LEAVE
                    LeaveMenuCard(
                        title = "Apply Leave",
                        icon = Icons.Default.Add
                    ) {
                        currentScreen = "apply"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // HISTORY
                    LeaveMenuCard(
                        title = "My Leave History",
                        icon = Icons.Default.History
                    ) {
                        currentScreen = "history"
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // TEAM CALENDAR
                    LeaveMenuCard(
                        title = "Team Calendar",
                        icon = Icons.Default.CalendarMonth
                    ) {
                        currentScreen = "calendar"
                    }

                    // APPROVALS
                    if (vm.hasPermission("leave_approve")) {

                        Spacer(modifier = Modifier.height(16.dp))

                        LeaveMenuCard(
                            title = "Leave Approvals",
                            icon = Icons.Default.Approval
                        ) {
                            currentScreen = "approvals"
                        }
                    }

                    // MANAGEMENT
                    if (vm.hasPermission("leave_view_all")) {

                        Spacer(modifier = Modifier.height(16.dp))

                        LeaveMenuCard(
                            title = "Leave Management",
                            icon = Icons.Default.Groups
                        ) {
                            currentScreen = "management"
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LeaveMenuCard(
                            title = "Holiday Management",
                            icon = Icons.Default.Event
                        ) {
                            currentScreen = "holidays"
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveMenuCard(

    title: String,

    icon: androidx.compose.ui.graphics.vector.ImageVector,

    onClick: () -> Unit
) {

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(30.dp),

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

        Box(

            modifier = Modifier
                .fillMaxWidth()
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
        ) {

            Row(

                modifier = Modifier
                    .padding(
                        horizontal = 22.dp,
                        vertical = 24.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Surface(

                    shape = RoundedCornerShape(18.dp),

                    color =

                        if (isDark)

                            Color.White.copy(alpha = 0.08f)

                        else

                            MaterialTheme.colorScheme.primary
                                .copy(alpha = 0.08f)
                ) {

                    Box(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        Icon(

                            icon,

                            contentDescription = null,

                            tint =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.width(18.dp)
                )

                Text(

                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontFamily = JosefinSans,

                    letterSpacing = 0.3.sp,

                    color =
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun LeaveBalanceCard(

    title: String,

    value: String,

    modifier: Modifier = Modifier
) {

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    Card(

        modifier = modifier,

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

        Box(

            modifier = Modifier
                .fillMaxWidth()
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
        ) {

            Column(

                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(

                    text = value,

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme.primary
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(

                    text = title,

                    fontFamily = JosefinSans,

                    color =

                        if (isDark)

                            Color.White.copy(alpha = 0.75f)

                        else

                            Color.Gray
                )
            }
        }
    }
}