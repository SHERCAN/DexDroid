package com.androiddex.desktop.ui.desktop

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Web
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Fase 1 - Desktop Shell: escritorio con iconos, ventana arrastrable/redimensionable
 * y taskbar (Inicio, apps, Wi-Fi, volumen, bater\u00eda y reloj). Se muestra en el monitor.
 */
@Composable
fun DesktopShellScreen(displayName: String = "") {
    val context = LocalContext.current
    var startMenuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF22335E), Color(0xFF141A2E), Color(0xFF0B0F1E))
                )
            )
    ) {
        Text(
            text = "GATE 1 \u2014 Desktop Shell" +
                if (displayName.isNotBlank()) " en: $displayName" else "",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        )

        // Iconos del escritorio
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 34.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DesktopIcon(Icons.Default.Web, "Chrome")
            DesktopIcon(Icons.Default.Folder, "Files")
            DesktopIcon(Icons.Default.Settings, "Ajustes")
        }

        // Ventana de ejemplo (arrastrar por la barra de t\u00edtulo, redimensionar esquina inferior derecha)
        DesktopWindow(
            title = "AndroidDEX Shell",
            modifier = Modifier.align(Alignment.Center)
        )

        // Men\u00fa inicio
        if (startMenuOpen) {
            StartMenu(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 60.dp),
                onClose = { startMenuOpen = false }
            )
        }

        // Taskbar
        DesktopTaskbar(
            context = context,
            startMenuOpen = startMenuOpen,
            onToggleStartMenu = { startMenuOpen = !startMenuOpen },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DesktopIcon(icon: ImageVector, label: String) {
    Column(
        modifier = Modifier.width(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2D3038))
                .clickable(onClick = {}),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DesktopWindow(title: String, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var widthDp by remember { mutableStateOf(440.dp) }
    var heightDp by remember { mutableStateOf(300.dp) }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .width(widthDp)
            .height(heightDp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF23262F))
            .border(1.dp, Color(0xFF3A3F4B), RoundedCornerShape(10.dp))
    ) {
        Column(Modifier.fillMaxSize()) {
            // Barra de t\u00edtulo (arrastrable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2D3038))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.weight(1f))
                WindowButton(Color(0xFFE0B341))
                Spacer(Modifier.width(6.dp))
                WindowButton(Color(0xFF45A049))
                Spacer(Modifier.width(6.dp))
                WindowButton(Color(0xFFE05545))
            }
            // Contenido
            Box(Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    "Ventana de demostraci\u00f3n: arr\u00e1strala por la barra de t\u00edtulo " +
                        "y redimensiona desde la esquina inferior derecha.",
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        // Asa de redimensionado
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp)
                .background(Color(0xFF3A3F4B).copy(alpha = 0.5f), RoundedCornerShape(topStart = 8.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val dx = with(density) { dragAmount.x.toDp() }
                        val dy = with(density) { dragAmount.y.toDp() }
                        widthDp = (widthDp + dx).coerceIn(240.dp, 900.dp)
                        heightDp = (heightDp + dy).coerceIn(160.dp, 620.dp)
                    }
                }
        )
    }
}

@Composable
private fun WindowButton(color: Color) {
    Box(
        Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun DesktopTaskbar(
    context: Context,
    startMenuOpen: Boolean,
    onToggleStartMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1000L)
        }
    }
    val batteryLevel = remember(context) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Color(0xFF0E1118))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TaskbarButton(Icons.Default.Home, "Inicio", active = startMenuOpen, onClick = onToggleStartMenu)
        Spacer(Modifier.width(6.dp))
        TaskbarButton(Icons.Default.Web, "Chrome", active = true, onClick = {})
        Spacer(Modifier.width(6.dp))
        TaskbarButton(Icons.Default.Folder, "Files", active = false, onClick = {})
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.Wifi, contentDescription = "Wi-Fi", tint = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.width(10.dp))
        Icon(Icons.Default.VolumeUp, contentDescription = "Volumen", tint = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.width(10.dp))
        BatteryIndicator(level = batteryLevel)
        Spacer(Modifier.width(10.dp))
        Text(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TaskbarButton(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) Color(0xFF2A2F3D) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) Color(0xFF7FB3FF) else Color.White
        )
    }
}

@Composable
private fun BatteryIndicator(level: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$level%",
            color = Color.White.copy(alpha = 0.9f),
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier
                .width(22.dp)
                .height(11.dp)
                .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                .padding(1.dp)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(level.coerceIn(0, 100) / 100f)
                    .background(if (level > 20) Color(0xFF45A049) else Color(0xFFE05545))
            )
        }
        Box(
            Modifier
                .width(2.dp)
                .height(5.dp)
                .background(Color.White.copy(alpha = 0.7f))
        )
    }
}

@Composable
private fun StartMenu(modifier: Modifier, onClose: () -> Unit) {
    Box(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF171A24))
            .border(1.dp, Color(0xFF2A2F3D), RoundedCornerShape(10.dp))
    ) {
        Column(Modifier.padding(8.dp)) {
            Text(
                "Aplicaciones",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
            StartMenuItem(Icons.Default.Web, "Chrome", onClose)
            StartMenuItem(Icons.Default.Folder, "Files", onClose)
            StartMenuItem(Icons.Default.Settings, "Ajustes", onClose)
        }
    }
}

@Composable
private fun StartMenuItem(icon: ImageVector, label: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClose)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White)
        Spacer(Modifier.width(10.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}
