package com.dexdroid.desktop.ui.desktop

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dexdroid.desktop.desktop.DesktopUiState
import com.dexdroid.desktop.desktop.DesktopViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Tab "Desktop" (FASE D1): tarjeta de estado + botones Iniciar/Detener.
 * El estado mostrado viene del probe TCP al banner RFB, no del comando enviado.
 */
@Composable
fun DesktopScreen(viewModel: DesktopViewModel) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        while (isActive) {
            viewModel.refresh()
            delay(2000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Escritorio Debian",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )

        StatusCard(state)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = viewModel::startDesktop,
                enabled = !state.busy && state.termuxInstalled
            ) {
                Text("Iniciar")
            }
            OutlinedButton(
                onClick = viewModel::stopDesktop,
                enabled = !state.busy && state.termuxInstalled
            ) {
                Text("Detener")
            }
        }

        if (state.busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        state.message?.let { message ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!state.termuxInstalled) {
            Card {
                Text(
                    text = "Termux no está instalado. Instala el build debug de GitHub " +
                        "con proot-distro + Debian antes de usar esta función.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusCard(state: DesktopUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = if (state.desktopRunning) Color(0xFF2E7D32) else Color(0xFF9E9E9E),
                            shape = CircleShape
                        )
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (state.desktopRunning) "Escritorio activo" else "Escritorio detenido",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            state.banner?.let { banner ->
                Text(
                    text = banner,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.probeDetail?.let { detail ->
                Text(
                    text = "Probe: $detail",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = "VNC: 127.0.0.1:5900 · verificación por banner RFB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
