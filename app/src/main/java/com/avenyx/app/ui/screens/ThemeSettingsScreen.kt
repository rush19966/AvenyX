package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.avenyx.app.ui.theme.ThemePreference
import com.avenyx.app.ui.theme.dashboardGradient

@Composable
fun ThemeSettingsScreen(

    onBack: () -> Unit,

    onThemeChanged: () -> Unit
) {

    val context = LocalContext.current

    var selectedTheme by remember {

        mutableStateOf(
            ThemePreference.getTheme(context)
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
                    .padding(20.dp)
                    .fillMaxHeight(),

                verticalArrangement =
                    Arrangement.Bottom
            ) {

                Text(
                    text = "Appearance",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = Color.White
                )

                Text(
                    text =
                        "Customize application theme",

                    color =
                        Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SYSTEM
        ThemeCard(

            title = "System Default",

            subtitle =
                "Automatically follow device theme",

            selected =
                selectedTheme == ThemePreference.SYSTEM

        ) {

            selectedTheme = ThemePreference.SYSTEM

            ThemePreference.saveTheme(

                context,

                ThemePreference.SYSTEM
            )

            onThemeChanged()
        }

        // LIGHT
        ThemeCard(

            title = "Light Mode",

            subtitle =
                "Clean and bright appearance",

            selected =
                selectedTheme == ThemePreference.LIGHT

        ) {

            selectedTheme = ThemePreference.LIGHT

            ThemePreference.saveTheme(

                context,

                ThemePreference.LIGHT
            )

            onThemeChanged()
        }

        // DARK
        ThemeCard(

            title = "Dark Mode",

            subtitle =
                "Modern low-light experience",

            selected =
                selectedTheme == ThemePreference.DARK

        ) {

            selectedTheme = ThemePreference.DARK

            ThemePreference.saveTheme(

                context,

                ThemePreference.DARK
            )

            onThemeChanged()
        }
    }
}

@Composable
fun ThemeCard(

    title: String,

    subtitle: String,

    selected: Boolean,

    onClick: () -> Unit
) {

    Card(

        onClick = onClick,

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),

        shape = RoundedCornerShape(18.dp),

        elevation =
            CardDefaults.cardElevation(4.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column {

                Text(
                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = subtitle,

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        MaterialTheme.colorScheme.onBackground
                            .copy(alpha = 0.7f)
                )
            }

            RadioButton(

                selected = selected,

                onClick = onClick
            )
        }
    }
}