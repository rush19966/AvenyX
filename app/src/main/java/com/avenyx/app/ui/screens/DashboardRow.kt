package com.avenyx.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardRow(items: List<DashboardItem>) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        items.forEach { item ->
            Box(modifier = Modifier.weight(1f)) {
                DashboardCard(item)
            }
        }
    }
}