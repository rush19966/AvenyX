package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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

data class HolidayModel(

    val id: String = "",

    val name: String = "",

    val date: Long = 0L,

    val type: String = "mercantile",

    val notes: String = "",

    val createdBy: String = "",

    val createdAt: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayManagementScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var holidays by remember {
        mutableStateOf(listOf<HolidayModel>())
    }

    var showDialog by remember {
        mutableStateOf(false)
    }

    var holidayName by remember {
        mutableStateOf("")
    }

    var holidayDate by remember {
        mutableStateOf("")
    }

    var holidayType by remember {
        mutableStateOf("Mercantile")
    }

    var holidayNotes by remember {
        mutableStateOf("")
    }

    var typeExpanded by remember {
        mutableStateOf(false)
    }

    fun loadHolidays() {

        firestore.collection("holidays")
            .get()

            .addOnSuccessListener { result ->

                holidays =
                    result.documents.map {

                        HolidayModel(

                            id = it.id,

                            name =
                                it.getString("name")
                                    ?: "",

                            date =
                                it.getLong("date")
                                    ?: 0L,

                            type =
                                it.getString("type")
                                    ?: "mercantile",

                            notes =
                                it.getString("notes")
                                    ?: "",

                            createdBy =
                                it.getString("createdBy")
                                    ?: "",

                            createdAt =
                                it.getLong("createdAt")
                                    ?: 0L
                        )
                    }

                        .sortedBy { it.date }
            }
    }

    LaunchedEffect(Unit) {
        loadHolidays()
    }

    val formatter =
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

        // Header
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
                    text = "Holiday Management",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${holidays.size} holidays",

                    fontFamily = JosefinSans,

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                showDialog = true
            },

            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(56.dp),

            shape = RoundedCornerShape(20.dp)
        ) {

            Icon(Icons.Default.Add, null)

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                "Add Holiday",

                fontFamily = JosefinSans
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {

            items(holidays) { holiday ->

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

                    Row(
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

                            .padding(20.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = holiday.name,

                                style =
                                    MaterialTheme.typography.titleMedium,

                                fontFamily = JosefinSans,

                                color = Color(0xFF00C6A7)
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(
                                formatter.format(
                                    Date(holiday.date)
                                ),

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                holiday.type.uppercase(),

                                style =
                                    MaterialTheme.typography.labelMedium,

                                fontFamily = JosefinSans,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (holiday.notes.isNotBlank()) {

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )

                                Text(
                                    holiday.notes,

                                    style =
                                        MaterialTheme.typography.bodyMedium,

                                    fontFamily = JosefinSans,

                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = {

                                firestore.collection(
                                    "holidays"
                                )
                                    .document(holiday.id)
                                    .delete()

                                    .addOnSuccessListener {
                                        loadHolidays()
                                    }
                            }
                        ) {

                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color.Red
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

    // Add holiday dialog
    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            confirmButton = {

                Button(

                    onClick = {

                        try {

                            val parsedDate =
                                SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                                ).parse(holidayDate)

                            if (parsedDate != null) {

                                firestore.collection(
                                    "holidays"
                                )
                                    .add(
                                        hashMapOf(

                                            "name" to holidayName,

                                            "date" to parsedDate.time,

                                            "type" to holidayType,

                                            "notes" to holidayNotes,

                                            "createdBy" to "Admin",

                                            "createdAt" to System.currentTimeMillis()
                                        )
                                    )

                                    .addOnSuccessListener {

                                        holidayName = ""

                                        holidayDate = ""

                                        holidayType = "Mercantile"

                                        holidayNotes = ""

                                        showDialog = false

                                        loadHolidays()
                                    }
                            }

                        } catch (_: Exception) {
                        }
                    }
                ) {

                    Text(
                        "Save",

                        fontFamily = JosefinSans
                    )
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        showDialog = false
                    }
                ) {

                    Text(
                        "Cancel",

                        fontFamily = JosefinSans
                    )
                }
            },

            title = {
                Text(
                    "Add Holiday",

                    fontFamily = JosefinSans
                )
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = holidayName,

                        onValueChange = {
                            holidayName = it
                        },

                        label = {
                            Text(
                                "Holiday Name",

                                fontFamily = JosefinSans
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = holidayDate,

                        onValueChange = {
                            holidayDate = it
                        },

                        label = {
                            Text(
                                "Date (dd/MM/yyyy)",

                                fontFamily = JosefinSans
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    ExposedDropdownMenuBox(

                        expanded = typeExpanded,

                        onExpandedChange = {
                            typeExpanded = !typeExpanded
                        }
                    ) {

                        OutlinedTextField(

                            value = holidayType,

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text(
                                    "Holiday Type",

                                    fontFamily = JosefinSans
                                )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),

                            shape = RoundedCornerShape(16.dp)
                        )

                        ExposedDropdownMenu(

                            expanded = typeExpanded,

                            onDismissRequest = {
                                typeExpanded = false
                            }
                        ) {

                            listOf(

                                "Mercantile",

                                "Company",

                                "Optional",

                                "Special"

                            ).forEach { type ->

                                DropdownMenuItem(

                                    text = {
                                        Text(
                                            type,

                                            fontFamily = JosefinSans
                                        )
                                    },

                                    onClick = {

                                        holidayType = type

                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(

                        value = holidayNotes,

                        onValueChange = {
                            holidayNotes = it
                        },

                        label = {
                            Text(
                                "Notes",

                                fontFamily = JosefinSans
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        )
    }
}