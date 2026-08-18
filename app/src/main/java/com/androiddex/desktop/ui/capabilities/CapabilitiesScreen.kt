package com.androiddex.desktop.ui.capabilities

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androiddex.desktop.capabilities.DeviceCapabilities
import com.androiddex.desktop.capabilities.DisplayInfo
import com.androiddex.desktop.capabilities.InputCapabilities

@Composable
fun CapabilitiesScreen(
    capabilities: DeviceCapabilities,
    onTestExternalDisplay: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "AndroidDEX \u2014 Fase 0: Viabilidad",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Detecci\u00f3n de capacidades en tiempo real (sin permisos de sistema)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        DeviceInfoCard(capabilities)

        if (capabilities.hasExternalDisplay && onTestExternalDisplay != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = { onTestExternalDisplay() }) {
                Text("Probar en pantalla externa")
            }
        }
        Spacer(Modifier.height(20.dp))

        SectionTitle("Displays detectados", "${capabilities.displays.size}")
        if (capabilities.displays.isEmpty()) {
            Text(
                "Sin datos de display",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            capabilities.displays.forEach { display ->
                DisplayInfoCard(display)
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        SectionTitle("Dispositivos de entrada", "mouse / teclado / touch")
        InputSection(capabilities.input)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DeviceInfoCard(capabilities: DeviceCapabilities) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Dispositivo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            InfoRow("Fabricante", capabilities.manufacturer)
            InfoRow("Modelo", capabilities.productName)
            InfoRow("Android", capabilities.androidVersion)
            InfoRow("API level", "${capabilities.apiLevel}")
            Spacer(Modifier.height(8.dp))
            StatusBadge(
                text = if (capabilities.hasExternalDisplay)
                    "Pantalla externa CONECTADA"
                else
                    "Pantalla externa NO conectada",
                active = capabilities.hasExternalDisplay
            )
        }
    }
}

@Composable
private fun DisplayInfoCard(display: DisplayInfo) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Devices, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Display ${display.displayId}" +
                        if (display.isDefault) " (principal)" else "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                if (display.isExternal) {
                    StatusBadge("EXTERNO", active = true)
                }
            }
            Spacer(Modifier.height(8.dp))
            InfoRow("Resoluci\u00f3n", "${display.widthPx} x ${display.heightPx} px")
            InfoRow("Densidad", "${display.densityDpi} dpi")
            InfoRow("Refresh rate", String.format("%.1f Hz", display.refreshRate))
            InfoRow("Orientaci\u00f3n", display.rotation)
            InfoRow("Estado", display.state)
            InfoRow("Flags", display.flags.joinToString(", ").ifEmpty { "ninguno" })
        }
    }
}

@Composable
private fun InputSection(input: InputCapabilities) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InputChip(Icons.Default.Mouse, "Mouse", input.mouseCount, Modifier.weight(1f))
        InputChip(Icons.Default.Keyboard, "Teclado", input.keyboardCount, Modifier.weight(1f))
        InputChip(Icons.Default.TouchApp, "Touch", input.touchCount, Modifier.weight(1f))
    }
}

@Composable
private fun InputChip(icon: ImageVector, label: String, count: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (count > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = if (count > 0) "Detectado ($count)" else "No detectado",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (count > 0) Color(0xFF2E7D32)
                    else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (subtitle.isNotEmpty()) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun StatusBadge(text: String, active: Boolean) {
    val container = if (active) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant
    val content = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = content)
    }
}


