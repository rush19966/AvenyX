package com.avenyx.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun dashboardGradient(): Brush {

    val isDark =

        MaterialTheme.colorScheme.background ==
                DarkBackground

    return Brush.verticalGradient(

        colors =

            if (isDark) {

                listOf(

                    Color(0xFF181D26),

                    Color(0xFF0B0F14)
                )

            } else {

                listOf(

                    Color(0xFF16C47F),

                    Color(0xFF2DD4BF)
                )
            }
    )
}