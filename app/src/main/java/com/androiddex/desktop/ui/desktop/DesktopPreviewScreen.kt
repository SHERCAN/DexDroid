package com.androiddex.desktop.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Escritorio de prueba que se muestra en el monitor externo (GATE 1).
 * Es la semilla visual de la Fase 1 (Desktop Shell).
 */
@Composable
fun DesktopPreviewScreen(displayName: String = "") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B2A4A))
    ) {
        // Texto informativo superior
        Text(
            text = "GATE 1 \u2014 Desktop Shell activo" +
                if (displayName.isNotBlank()) " en: $displayName" else "",
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        )

        // Ventana de ejemplo (placeholder de window management)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.72f)
                .fillMaxHeight(0.6f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF23262F))
        ) {
            Column(Modifier.fillMaxSize()) {
                // Barra de titulo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2D3038))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "AndroidDEX Shell",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.weight(1f))
                    listOf(
                        Color(0xFFE0B341),
                        Color(0xFF45A049),
                        Color(0xFFE05545)
                    ).forEach { c ->
                        Box(
                            Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(c)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        "Ventana de demostraci\u00f3n. En esta fase se validar\u00e1 el " +
                            "comportamiento de aplicaciones de terceros (Fase 3).",
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Taskbar (Fase 1 - semilla)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(52.dp)
                .background(Color(0xFF12141F))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TaskbarIcon(Icons.Default.Home, "Inicio")
            Spacer(Modifier.width(10.dp))
            TaskbarIcon(Icons.Default.Web, "Chrome")
            Spacer(Modifier.width(10.dp))
            TaskbarIcon(Icons.Default.Folder, "Files")
            Spacer(Modifier.width(10.dp))
            TaskbarIcon(Icons.Default.Settings, "Ajustes")
            Spacer(Modifier.weight(1f))
            Text(
                text = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun TaskbarIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = Color.White
        )
    }
}
