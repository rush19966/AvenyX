package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.JosefinSans
import com.avenyx.app.ui.theme.dashboardGradient
import com.google.firebase.firestore.FirebaseFirestore

data class LeaveBalanceUser(

    val userId: String = "",

    val name: String = "",

    val email: String = "",

    val annual: Long = 14,

    val casual: Long = 7,

    val recovery: Long = 0
)

@Composable
fun LeaveBalanceManagementScreen(
    onBack: () -> Unit
) {

    val firestore = FirebaseFirestore.getInstance()

    var users by remember {
        mutableStateOf(listOf<LeaveBalanceUser>())
    }

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedUser by remember {
        mutableStateOf<LeaveBalanceUser?>(null)
    }

    LaunchedEffect(Unit) {

        firestore.collection("users")
            .get()

            .addOnSuccessListener { result ->

                users =
                    result.documents.map {

                        LeaveBalanceUser(

                            userId = it.id,

                            name =
                                it.getString("name")
                                    ?: "",

                            email =
                                it.getString("email")
                                    ?: "",

                            annual =
                                it.getLong(
                                    "annualLeaveBalance"
                                ) ?: 14,

                            casual =
                                it.getLong(
                                    "casualLeaveBalance"
                                ) ?: 7,

                            recovery =
                                it.getLong(
                                    "recoveryLeaveBalance"
                                ) ?: 0
                        )
                    }
            }
    }

    val filteredUsers = users.filter {

        it.name.contains(
            searchText,
            ignoreCase = true
        ) ||

                it.email.contains(
                    searchText,
                    ignoreCase = true
                )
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
                    text = "Leave Balances",

                    style =
                        MaterialTheme.typography.headlineMedium,

                    fontFamily = JosefinSans,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Manage employee leave balances",

                    color =
                        Color.White.copy(alpha = 0.82f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SEARCH
        OutlinedTextField(
            value = searchText,

            onValueChange = {
                searchText = it
            },

            label = {
                Text("Search Employee")
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),

            shape = RoundedCornerShape(18.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 4.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            items(filteredUsers) { user ->

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(24.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    if (user.name.isNotBlank())
                                        user.name
                                    else
                                        user.email,

                                style =
                                    MaterialTheme.typography.titleMedium,

                                fontFamily = JosefinSans
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "Annual: ${user.annual}",

                                style =
                                    MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text =
                                    "Casual: ${user.casual}",

                                style =
                                    MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text =
                                    "Recovery: ${user.recovery}",

                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }

                        FilledTonalButton(
                            onClick = {

                                selectedUser = user
                            }
                        ) {

                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(6.dp)
                            )

                            Text(
                                "Edit",

                                fontFamily = JosefinSans
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // EDIT DIALOG
    selectedUser?.let { user ->

        var annual by remember {
            mutableStateOf(user.annual.toString())
        }

        var casual by remember {
            mutableStateOf(user.casual.toString())
        }

        var recovery by remember {
            mutableStateOf(user.recovery.toString())
        }

        AlertDialog(

            onDismissRequest = {
                selectedUser = null
            },

            confirmButton = {

                Button(

                    onClick = {

                        firestore.collection("users")
                            .document(user.userId)

                            .update(
                                mapOf(

                                    "annualLeaveBalance" to
                                            (annual.toLongOrNull()
                                                ?: 0),

                                    "casualLeaveBalance" to
                                            (casual.toLongOrNull()
                                                ?: 0),

                                    "recoveryLeaveBalance" to
                                            (recovery.toLongOrNull()
                                                ?: 0)
                                )
                            )

                            .addOnSuccessListener {

                                users =
                                    users.map {

                                        if (it.userId == user.userId) {

                                            it.copy(

                                                annual =
                                                    annual.toLongOrNull()
                                                        ?: 0,

                                                casual =
                                                    casual.toLongOrNull()
                                                        ?: 0,

                                                recovery =
                                                    recovery.toLongOrNull()
                                                        ?: 0
                                            )

                                        } else it
                                    }

                                selectedUser = null
                            }
                    }
                ) {

                    Icon(
                        Icons.Default.Save,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text(
                        "Save",

                        fontFamily = JosefinSans
                    )
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        selectedUser = null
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
                    text =
                        if (user.name.isNotBlank())
                            user.name
                        else
                            user.email,

                    fontFamily = JosefinSans
                )
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = annual,

                        onValueChange = {
                            annual = it
                        },

                        label = {
                            Text("Annual Leave")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = casual,

                        onValueChange = {
                            casual = it
                        },

                        label = {
                            Text("Casual Leave")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = recovery,

                        onValueChange = {
                            recovery = it
                        },

                        label = {
                            Text("Recovery Leave")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            },

            shape = RoundedCornerShape(28.dp)
        )
    }
}