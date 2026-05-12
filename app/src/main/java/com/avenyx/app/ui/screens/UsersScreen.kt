package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.avenyx.app.ui.theme.dashboardGradient

data class UserItem(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val department: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    vm: com.avenyx.app.viewmodel.AuthViewModel,
    onBack: () -> Unit,
    startOnPending: Boolean = false
) {

    val firestore = FirebaseFirestore.getInstance()

    val departments = listOf(

        "BMS",

        "Chiller",

        "HR",

        "Management",

        "Marketing"
    )

    var selectedTab by remember {
        mutableStateOf(if (startOnPending) 0 else 1)
    }

    var search by remember {
        mutableStateOf("")
    }

    var pendingUsers by remember {
        mutableStateOf(listOf<UserItem>())
    }

    var activeUsers by remember {
        mutableStateOf(listOf<UserItem>())
    }

    var selectedUserId by remember {
        mutableStateOf<String?>(null)
    }

    var selectedUserName by remember {
        mutableStateOf("")
    }

    // Open permissions screen
    if (selectedUserId != null) {

        UserPermissionsScreen(

            userId = selectedUserId!!,

            userName = selectedUserName,

            onBack = {
                selectedUserId = null
            }
        )

        return
    }

    fun loadData() {

        firestore.collection("users")
            .whereEqualTo("status", "pending")
            .get()

            .addOnSuccessListener {

                pendingUsers = it.documents.map { doc ->

                    UserItem(
                        id = doc.id,

                        name =
                            doc.getString("name")
                                ?: "Unknown",

                        email =
                            doc.getString("email")
                                ?: "",

                        role =
                            doc.getString("role")
                                ?: "field_staff",

                        department =
                            doc.getString("department")
                                ?: "Not Assigned"
                    )
                }
            }

        firestore.collection("users")
            .whereEqualTo("status", "approved")
            .get()

            .addOnSuccessListener {

                activeUsers = it.documents.map { doc ->

                    UserItem(
                        id = doc.id,

                        name =
                            doc.getString("name")
                                ?: "Unknown",

                        email =
                            doc.getString("email")
                                ?: "",

                        role =
                            doc.getString("role")
                                ?: "field_staff",

                        department =
                            doc.getString("department")
                                ?: "Not Assigned"
                    )
                }
            }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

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
                .height(140.dp)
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
                    .padding(20.dp)
            ) {

                Text(
                    text = "User Management",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Text(
                    text = "Control users & permissions",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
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
                Text("Search users...")
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),

            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        Row(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {

            TabButton(
                title = "Pending",
                selected = selectedTab == 0
            ) {
                selectedTab = 0
            }

            Spacer(modifier = Modifier.width(12.dp))

            TabButton(
                title = "Active",
                selected = selectedTab == 1
            ) {
                selectedTab = 1
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {

            val rawList =
                if (selectedTab == 0)
                    pendingUsers
                else
                    activeUsers

            val filteredList =
                rawList.filter {

                    it.name.contains(
                        search,
                        true
                    ) ||

                            it.email.contains(
                                search,
                                true
                            )
                }

            items(filteredList) { user ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),

                    shape = RoundedCornerShape(18.dp),

                    elevation = CardDefaults.cardElevation(4.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = user.email,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            AssistChip(
                                onClick = {},

                                label = {
                                    Text(user.role)
                                }
                            )

                            AssistChip(
                                onClick = {},

                                label = {
                                    Text(user.department)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (selectedTab == 0) {

                            Row {

                                Button(
                                    onClick = {

                                        firestore.collection("users")
                                            .document(user.id)
                                            .update(
                                                mapOf(
                                                    "status" to "approved",
                                                    "role" to "field_staff"
                                                )
                                            )

                                            .addOnSuccessListener {
                                                loadData()
                                            }
                                    }
                                ) {

                                    Text("Approve")
                                }

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                OutlinedButton(
                                    onClick = {

                                        firestore.collection("users")
                                            .document(user.id)
                                            .update(
                                                "status",
                                                "rejected"
                                            )

                                            .addOnSuccessListener {
                                                loadData()
                                            }
                                    }
                                ) {

                                    Text("Reject")
                                }
                            }

                        } else {

                            var roleExpanded by remember {
                                mutableStateOf(false)
                            }

                            var departmentExpanded by remember {
                                mutableStateOf(false)
                            }

                            Column {

                                Row {

                                    AssistChip(
                                        onClick = {
                                            roleExpanded = true
                                        },

                                        label = {
                                            Text("Change Role")
                                        }
                                    )

                                    Spacer(
                                        modifier = Modifier.width(10.dp)
                                    )

                                    AssistChip(
                                        onClick = {
                                            departmentExpanded = true
                                        },

                                        label = {
                                            Text("Department")
                                        }
                                    )

                                    Spacer(
                                        modifier = Modifier.width(10.dp)
                                    )

                                    AssistChip(
                                        onClick = {

                                            selectedUserId =
                                                user.id

                                            selectedUserName =
                                                user.name
                                        },

                                        label = {
                                            Text("Permissions")
                                        }
                                    )
                                }

                                // Role Dropdown
                                DropdownMenu(
                                    expanded = roleExpanded,

                                    onDismissRequest = {
                                        roleExpanded = false
                                    }
                                ) {

                                    listOf(
                                        "field_staff",
                                        "upper_management",
                                        "inventory_manager",
                                        "super_admin"
                                    ).forEach { role ->

                                        DropdownMenuItem(

                                            text = {
                                                Text(role)
                                            },

                                            onClick = {

                                                roleExpanded = false

                                                firestore.collection("users")
                                                    .document(user.id)
                                                    .update(
                                                        "role",
                                                        role
                                                    )

                                                loadData()
                                            }
                                        )
                                    }
                                }

                                // Department Dropdown
                                DropdownMenu(
                                    expanded = departmentExpanded,

                                    onDismissRequest = {
                                        departmentExpanded = false
                                    }
                                ) {

                                    departments.forEach { department ->

                                        DropdownMenuItem(

                                            text = {
                                                Text(department)
                                            },

                                            onClick = {

                                                departmentExpanded = false

                                                firestore.collection("users")
                                                    .document(user.id)
                                                    .update(
                                                        "department",
                                                        department
                                                    )

                                                loadData()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun TabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    TextButton(
        onClick = onClick
    ) {

        Text(
            text = title,

            color =
                if (selected)
                    Color(0xFF00C6A7)
                else
                    Color.Gray
        )
    }
}