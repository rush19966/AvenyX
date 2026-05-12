package com.avenyx.app.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import java.util.concurrent.TimeUnit
import com.avenyx.app.ui.theme.dashboardGradient
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyLeaveScreen(
    vm: AuthViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val firestore = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    val userId =
        auth.currentUser?.uid ?: ""

    var selectedLeaveType by remember {
        mutableStateOf("Annual Leave")
    }

    var reason by remember {
        mutableStateOf("")
    }

    var startDateMillis by remember {
        mutableLongStateOf(0L)
    }

    var endDateMillis by remember {
        mutableLongStateOf(0L)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var staffName by remember {
        mutableStateOf("")
    }

    val leaveTypes = listOf(
        "Annual Leave",
        "Casual Leave",
        "Medical Leave",
        "Recovery Leave"
    )

    val isDark =
        MaterialTheme.colorScheme.background ==
                DarkBackground

    // Load staff name
    LaunchedEffect(Unit) {

        firestore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener {

                staffName =
                    it.getString("name")
                        ?: "Unknown Staff"
            }
    }

    val dateFormat =
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

    val totalDays =
        if (
            startDateMillis > 0 &&
            endDateMillis > 0
        ) {

            (
                    TimeUnit.MILLISECONDS.toDays(
                        endDateMillis - startDateMillis
                    ) + 1
                    ).toInt()

        } else 0

    fun openDatePicker(
        onDateSelected: (Long) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            context,

            { _, year, month, day ->

                val selectedCalendar =
                    Calendar.getInstance()

                selectedCalendar.set(
                    year,
                    month,
                    day,
                    0,
                    0,
                    0
                )

                onDateSelected(
                    selectedCalendar.timeInMillis
                )
            },

            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)

        ).show()
    }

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
                    text = "Apply Leave",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Submit a leave request",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(
                    rememberScrollState()
                )
        ) {

            // Leave Type
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = !expanded
                }
            ) {

                OutlinedTextField(
                    value = selectedLeaveType,
                    onValueChange = {},
                    readOnly = true,

                    label = {
                        Text(
                            "Leave Type",
                            fontFamily = JosefinSans
                        )
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),

                    shape = RoundedCornerShape(20.dp),

                    textStyle =
                        MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JosefinSans
                        )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {

                    leaveTypes.forEach { type ->

                        DropdownMenuItem(
                            text = {

                                Text(
                                    type,
                                    fontFamily = JosefinSans
                                )
                            },

                            onClick = {

                                selectedLeaveType = type

                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Start Date
            OutlinedButton(
                onClick = {

                    openDatePicker {
                        startDateMillis = it
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),

                shape = RoundedCornerShape(20.dp),

                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            ) {

                Text(

                    text =

                        if (startDateMillis == 0L)
                            "Select Start Date"

                        else
                            "Start: ${
                                dateFormat.format(
                                    Date(startDateMillis)
                                )
                            }",

                    fontFamily = JosefinSans
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // End Date
            OutlinedButton(
                onClick = {

                    openDatePicker {
                        endDateMillis = it
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),

                shape = RoundedCornerShape(20.dp),

                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            ) {

                Text(

                    text =

                        if (endDateMillis == 0L)
                            "Select End Date"

                        else
                            "End: ${
                                dateFormat.format(
                                    Date(endDateMillis)
                                )
                            }",

                    fontFamily = JosefinSans
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Days Card
            if (totalDays > 0) {

                Card(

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

                        Text(
                            text = "Total Days: $totalDays",

                            modifier = Modifier.padding(18.dp),

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontFamily = JosefinSans
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }

            // Reason
            OutlinedTextField(
                value = reason,

                onValueChange = {
                    reason = it
                },

                label = {
                    Text(
                        "Reason",
                        fontFamily = JosefinSans
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),

                shape = RoundedCornerShape(20.dp),

                textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = JosefinSans
                    )
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Submit
            Button(
                onClick = {

                    if (
                        startDateMillis == 0L ||
                        endDateMillis == 0L ||
                        reason.isBlank()
                    ) {

                        Toast.makeText(
                            context,
                            "Please complete all fields",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    loading = true

                    val requestData = hashMapOf(

                        "userId" to userId,

                        "staffName" to staffName,

                        "leaveType" to selectedLeaveType,

                        "startDate" to startDateMillis,

                        "endDate" to endDateMillis,

                        "days" to totalDays,

                        "reason" to reason,

                        "status" to "pending",

                        "submittedAt" to
                                System.currentTimeMillis(),

                        "approvedBy" to "",

                        "approvedAt" to 0L
                    )

                    firestore.collection("leave_requests")
                        .add(requestData)

                        .addOnSuccessListener {

                            loading = false

                            Toast.makeText(
                                context,
                                "Leave request submitted",
                                Toast.LENGTH_SHORT
                            ).show()

                            onBack()
                        }

                        .addOnFailureListener {

                            loading = false

                            Toast.makeText(
                                context,
                                "Failed to submit request",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),

                shape = RoundedCornerShape(22.dp)
            ) {

                Text(

                    text =

                        if (loading)
                            "Submitting..."

                        else
                            "Submit Leave Request",

                    fontFamily = JosefinSans
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}