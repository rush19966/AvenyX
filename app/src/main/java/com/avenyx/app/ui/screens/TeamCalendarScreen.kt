package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.DayPosition
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.*
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

data class TeamLeaveModel(

    val staffName: String = "",

    val leaveType: String = "",

    val startDate: Long = 0L,

    val endDate: Long = 0L
)

@Composable
fun TeamCalendarScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var leaves by remember {
        mutableStateOf(listOf<TeamLeaveModel>())
    }

    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }

    LaunchedEffect(Unit) {

        firestore.collection("leave_requests")
            .whereEqualTo("status", "approved")
            .get()

            .addOnSuccessListener { result ->

                leaves =
                    result.documents.map {

                        TeamLeaveModel(

                            staffName =
                                it.getString("staffName")
                                    ?: "Staff",

                            leaveType =
                                it.getString("leaveType")
                                    ?: "",

                            startDate =
                                it.getLong("startDate")
                                    ?: 0L,

                            endDate =
                                it.getLong("endDate")
                                    ?: 0L
                        )
                    }
            }
    }

    val currentMonth = remember {
        YearMonth.now()
    }

    val startMonth = remember {
        currentMonth.minusMonths(12)
    }

    val endMonth = remember {
        currentMonth.plusMonths(12)
    }

    val calendarState =
        rememberCalendarState(

            startMonth = startMonth,

            endMonth = endMonth,

            firstVisibleMonth = currentMonth,

            firstDayOfWeek = DayOfWeek.MONDAY
        )

    val selectedLeaves = remember(
        selectedDate,
        leaves
    ) {

        leaves.filter { leave ->

            val start =
                java.time.Instant.ofEpochMilli(
                    leave.startDate
                )
                    .atZone(
                        ZoneId.systemDefault()
                    )
                    .toLocalDate()

            val end =
                java.time.Instant.ofEpochMilli(
                    leave.endDate
                )
                    .atZone(
                        ZoneId.systemDefault()
                    )
                    .toLocalDate()

            !selectedDate.isBefore(start) &&
                    !selectedDate.isAfter(end)
        }
    }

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
                    text = "Team Calendar",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Team leave visibility",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // WEEK DAYS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),

            horizontalArrangement =
                Arrangement.SpaceAround
        ) {

            DayOfWeek.entries.forEach { day ->

                Text(
                    text =
                        day.getDisplayName(
                            TextStyle.SHORT,
                            Locale.getDefault()
                        ),

                    modifier = Modifier.weight(1f),

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // CALENDAR
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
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

            Box(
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

                    .padding(12.dp)
            ) {

                HorizontalCalendar(

                    state = calendarState,

                    dayContent = { day ->

                        DayCell(

                            day = day,

                            selectedDate = selectedDate,

                            leaves = leaves,

                            isDark = isDark,

                            onClick = {
                                selectedDate = day.date
                            }
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = selectedDate.toString(),

            style =
                MaterialTheme.typography.titleLarge,

            fontFamily = JosefinSans,

            modifier = Modifier.padding(
                horizontal = 16.dp
            ),

            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedLeaves.isEmpty()) {

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),

                shape = RoundedCornerShape(24.dp),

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

                    else null
            ) {

                Text(
                    text = "No leaves on this day",

                    modifier = Modifier.padding(20.dp),

                    fontFamily = JosefinSans,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            LazyColumn {

                items(selectedLeaves) { leave ->

                    Card(
                        modifier = Modifier
                            .padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            )
                            .fillMaxWidth(),

                        shape = RoundedCornerShape(26.dp),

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
                                text = leave.staffName,

                                style =
                                    MaterialTheme.typography.titleMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = leave.leaveType,

                                color = Color(0xFF00C6A7),

                                fontWeight = FontWeight.Bold,

                                fontFamily = JosefinSans
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun DayCell(
    day: CalendarDay,
    selectedDate: LocalDate,
    leaves: List<TeamLeaveModel>,
    isDark: Boolean,
    onClick: () -> Unit
) {

    val date = day.date

    val isSelected =
        date == selectedDate

    val hasLeave = remember(
        date,
        leaves
    ) {

        leaves.any { leave ->

            val start =
                java.time.Instant.ofEpochMilli(
                    leave.startDate
                )
                    .atZone(
                        ZoneId.systemDefault()
                    )
                    .toLocalDate()

            val end =
                java.time.Instant.ofEpochMilli(
                    leave.endDate
                )
                    .atZone(
                        ZoneId.systemDefault()
                    )
                    .toLocalDate()

            !date.isBefore(start) &&
                    !date.isAfter(end)
        }
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .clip(CircleShape)
            .background(

                when {

                    isSelected ->
                        Color(0xFF00C6A7)

                    hasLeave ->
                        Color(0x3300C6A7)

                    else ->
                        Color.Transparent
                }
            )
            .clickable(
                enabled =
                    day.position ==
                            DayPosition.MonthDate
            ) {
                onClick()
            },

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = date.dayOfMonth.toString(),

            fontFamily = JosefinSans,

            color =
                when {

                    isSelected ->
                        Color.White

                    day.position !=
                            DayPosition.MonthDate ->

                        if (isDark)
                            Color.DarkGray
                        else
                            Color.LightGray

                    else ->

                        MaterialTheme.colorScheme.onSurface
                }
        )
    }
}