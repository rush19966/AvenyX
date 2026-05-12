package com.avenyx.app.ui.screens

import androidx.compose.ui.graphics.vector.ImageVector

data class DashboardItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit = {}
)