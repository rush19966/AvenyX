package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.avenyx.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import com.avenyx.app.ui.theme.dashboardGradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit
) {

    val vm: AuthViewModel = viewModel()

    val focusManager = LocalFocusManager.current

    val departments = listOf(

        "BMS",

        "Chiller",

        "HR",

        "Management",

        "Marketing"
    )

    var name by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var selectedDepartment by remember {
        mutableStateOf("")
    }

    var departmentExpanded by remember {
        mutableStateOf(false)
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(vm.message) {

        vm.message?.let { msg ->

            snackbarHostState.showSnackbar(msg)

            if (
                msg.contains(
                    "successful",
                    true
                )
            ) {

                delay(1500)

                onBackToLogin()
            }

            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
    MaterialTheme.colorScheme.background
)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        dashboardGradient()
                    )
            ) {

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {

                    Text(
                        text = "Create Account",

                        style =
                            MaterialTheme.typography.headlineMedium,

                        color = Color.White
                    )

                    Text(
                        text = "Join AvenyX",

                        color =
                            Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.padding(horizontal = 16.dp),

                shape = RoundedCornerShape(20.dp),

                elevation =
                    CardDefaults.cardElevation(6.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    // Full Name
                    OutlinedTextField(
                        value = name,

                        onValueChange = {
                            name = it
                        },

                        label = {
                            Text("Full Name")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Email
                    OutlinedTextField(
                        value = email,

                        onValueChange = {
                            email = it
                        },

                        label = {
                            Text("Email")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Department Dropdown
                    ExposedDropdownMenuBox(
                        expanded = departmentExpanded,

                        onExpandedChange = {

                            departmentExpanded =
                                !departmentExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = selectedDepartment,

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text("Department")
                            },

                            trailingIcon = {

                                ExposedDropdownMenuDefaults
                                    .TrailingIcon(
                                        expanded =
                                            departmentExpanded
                                    )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),

                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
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

                                        selectedDepartment =
                                            department

                                        departmentExpanded =
                                            false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Password
                    OutlinedTextField(
                        value = password,

                        onValueChange = {
                            password = it
                        },

                        label = {
                            Text("Password")
                        },

                        visualTransformation =

                            if (passwordVisible)
                                VisualTransformation.None
                            else
                                PasswordVisualTransformation(),

                        trailingIcon = {

                            IconButton(
                                onClick = {

                                    passwordVisible =
                                        !passwordVisible
                                }
                            ) {

                                Icon(

                                    imageVector =

                                        if (passwordVisible)
                                            Icons.Default.VisibilityOff
                                        else
                                            Icons.Default.Visibility,

                                    contentDescription = null
                                )
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Create Account Button
                    Button(

                        onClick = {

                            focusManager.clearFocus()

                            vm.signup(
                                name = name,
                                email = email,
                                password = password,
                                department = selectedDepartment
                            )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        shape = RoundedCornerShape(14.dp)
                    ) {

                        Text(

                            if (vm.loading)
                                "Creating..."
                            else
                                "Create Account"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Already have an account? Login →",

                color = Color(0xFF00C6A7),

                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable {

                        onBackToLogin()
                    }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}