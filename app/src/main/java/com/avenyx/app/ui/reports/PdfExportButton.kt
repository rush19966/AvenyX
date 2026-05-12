package com.avenyx.app.ui.reports

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PdfExportButton(

    exporting: Boolean,

    buttonText: String = "Generate Executive PDF Report",

    onClick: () -> Unit
) {

    Button(

        onClick = onClick,

        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),

        shape =
            androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
    ) {

        Icon(
            Icons.Default.Download,
            contentDescription = null
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(

            if (exporting)
                "Generating PDF..."
            else
                buttonText
        )
    }
}