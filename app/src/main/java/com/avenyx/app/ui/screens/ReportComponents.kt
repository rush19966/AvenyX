package com.avenyx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.avenyx.app.ui.theme.dashboardGradient

@Composable
fun ReportHeader(

    title: String,

    subtitle: String,

    onBack: () -> Unit
) {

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
                text = title,

                style =
                    MaterialTheme.typography.headlineSmall,

                color = Color.White
            )

            Text(
                text = subtitle,

                color =
                    Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun ReportSummaryCard(

    title: String,

    value: String,

    icon: ImageVector,

    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(18.dp),

        elevation =
            CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF00C6A7)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,

                style =
                    MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,

                style =
                    MaterialTheme.typography.bodySmall,

                color = Color.Gray
            )
        }
    }
}

@Composable
fun AnalyticsRow(

    label: String,

    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = label,

            style =
                MaterialTheme.typography.bodyMedium,

            color = Color.Gray
        )

        Text(
            text = value,

            style =
                MaterialTheme.typography.bodyMedium
        )
    }

    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun EmptyReportState(

    message: String = "No report data available"
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(
                Icons.Default.Assessment,
                contentDescription = null,
                tint = Color.LightGray,

                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = message,

                color = Color.Gray,

                style =
                    MaterialTheme.typography.bodyMedium
            )
        }
    }
}