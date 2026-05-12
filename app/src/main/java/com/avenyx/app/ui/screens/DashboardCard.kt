package com.avenyx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.DarkBackground
import com.avenyx.app.ui.theme.JosefinSans

@Composable
fun DashboardCard(
    item: DashboardItem
) {

    val isDark =

        MaterialTheme.colorScheme.background ==
                DarkBackground

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable { item.onClick() },

        shape = RoundedCornerShape(34.dp),

        colors = CardDefaults.cardColors(

            containerColor =

                if (isDark)

                    Color.White.copy(alpha = 0.08f)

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

                .fillMaxSize()

                .clip(RoundedCornerShape(34.dp))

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
                    .fillMaxSize()
                    .padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Surface(

                    shape = RoundedCornerShape(22.dp),

                    color =

                        if (isDark)

                            Color.White.copy(alpha = 0.06f)

                        else

                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ) {

                    Box(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Icon(

                            imageVector = item.icon,

                            contentDescription = item.title,

                            tint = MaterialTheme.colorScheme.primary,

                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(

                    text = item.title,

                    style =

                        MaterialTheme.typography.titleMedium.copy(

                            fontFamily = JosefinSans
                        ),

                    color =

                        if (isDark)

                            Color(0xFFF8FAFC)

                        else

                            MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}