package com.dexdroid.desktop.ui.desktop

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dexdroid.desktop.launcher.LaunchableApp
import com.dexdroid.desktop.launcher.LauncherRepository
import com.dexdroid.desktop.presentation.VirtualPointer
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Fase 1 - Desktop Shell: escritorio con iconos, ventana arrastrable/redimensionable
 * y taskbar. Se renderiza en el monitor (Presentation).
 *
 * La app no puede mover el cursor nativo del sistema al display externo, por lo que
 * este shell consume [VirtualPointer]: el mouse f\u00edsico se captura en el tel\u00e9fono
 * (MainActivity.dispatchTouchEvent/dispatchGenericMotionEvent) y aqu\u00ed se traduce a
 * movimiento del cursor, clicks y arrastre de ventanas.
 */
@Composable
fun DesktopShellScreen(
    displayName: String = "",
    onLaunchApp: (LaunchableApp) -> Unit = {}
) {
    val context = LocalContext.current
    var startMenuOpen by remember { mutableStateOf(false) }
    var windowOpen by remember { mutableStateOf(true) }
    val apps = remember(context) { LauncherRepository(context).getLaunchableApps() }

    val pointer by VirtualPointer.state.collectAsState()
    var rootSize by remember { mutableStateOf(IntSize.Zero) }

    // Zonas de interaccion (key -> rect en px del root, calculado via onGloballyPositioned)
    val hitRects = remember { mutableStateMapOf<String, Rect>() }
    fun isInside(px: Offset): String? =
        hitRects.entries.firstOrNull { it.value.contains(px) }?.key

    // Estado de arrastre / redimension de la ventana
    var windowOffsetX by remember { mutableFloatStateOf(0f) }
    var windowOffsetY by remember { mutableFloatStateOf(0f) }
    var windowWidthDp by remember { mutableStateOf(440.dp) }
    var windowHeightDp by remember { mutableStateOf(300.dp) }
    var windowMaximized by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    var dragging by remember { mutableStateOf(false) }
    var resizing by remember { mutableStateOf(false) }
    var lastPx by remember { mutableStateOf(Offset.Zero) }

    // Detector de clicks / drag del puntero virtual
    val windowButtons = setOf("windowClose", "windowMaximize", "windowMinimize")
    LaunchedEffect(pointer.down, pointer.xNorm, pointer.yNorm, rootSize) {
        if (rootSize.width == 0 || rootSize.height == 0) return@LaunchedEffect
        val px = Offset(pointer.xNorm * rootSize.width, pointer.yNorm * rootSize.height)

        if (pointer.down && !dragging && !resizing) {
            // Nuevo press: buscar zona con arrastre/redimension
            lastPx = px
            val zone = isInside(px)
            if (zone != null && zone !in windowButtons) {
                // Si estaba maximizada y se coge por el titulo, restaurar antes de mover
                if (zone == "windowTitle" && windowMaximized) {
                    windowMaximized = false
                }
                dragging = zone == "windowTitle"
                resizing = zone == "resizeHandle"
            }
        }
    }
    LaunchedEffect(pointer.down, pointer.xNorm, pointer.yNorm) {
        if (!pointer.down) return@LaunchedEffect
        if (dragging || resizing) {
            val px = Offset(pointer.xNorm * rootSize.width, pointer.yNorm * rootSize.height)
            val dx = px.x - lastPx.x
            val dy = px.y - lastPx.y
            if (dragging) {
                windowOffsetX += dx
                windowOffsetY += dy
            } else {
                val wDx = with(density) { dx.toDp() }
                val wDy = with(density) { dy.toDp() }
                windowWidthDp = (windowWidthDp + wDx).coerceIn(240.dp, 900.dp)
                windowHeightDp = (windowHeightDp + wDy).coerceIn(160.dp, 620.dp)
            }
            lastPx = px
        }
    }
    LaunchedEffect(pointer.down) {
        if (!pointer.down && (dragging || resizing)) {
            // Fin del drag/resize -> liberar
            dragging = false
            resizing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootSize = it.size }
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF22335E), Color(0xFF141A2E), Color(0xFF0B0F1E))
                )
            )
    ) {
        Text(
            text = "DEXDROID \u2014 Desktop Shell" +
                if (displayName.isNotBlank()) " en: $displayName" else "",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        )

        // Iconos del escritorio (apps reales resueltas)
        val desktopApps = remember(apps) {
            listOfNotNull(
                apps.find { it.label.contains("chrome", true) || it.packageName.contains("chrome") }
                    ?.let { it to Icons.Default.Web },
                apps.find {
                    it.label.contains("archiv", true) || it.label.contains("file", true) ||
                        it.label.contains("documentos", true) ||
                        it.packageName.contains("documentsui")
                }?.let { it to Icons.Default.Folder },
                apps.find {
                    it.label.contains("ajuste", true) ||
                        it.label.contains("configura", true) ||
                        it.label.contains("settings", true) ||
                        it.packageName.contains("com.android.settings")
                }?.let { it to Icons.Default.Settings }
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 34.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            desktopApps.forEachIndexed { index, (app, icon) ->
                DesktopIcon(
                    icon = icon,
                    label = app.label,
                    onHit = { hitRects["appIcon$index"] = it },
                    onLaunch = { onLaunchApp(app) }
                )
            }
        }

        // Ventana de ejemplo (arrastrar por la barra de titulo, redimensionar esquina inferior derecha)
        if (windowOpen) {
        Box(
            modifier = Modifier
                .offset { IntOffset(windowOffsetX.roundToInt(), windowOffsetY.roundToInt()) }
                .width(windowWidthDp)
                .height(windowHeightDp)
                .zIndex(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF23262F))
                    .border(1.dp, Color(0xFF3A3F4B), RoundedCornerShape(10.dp))
            ) {
                Column(Modifier.fillMaxSize()) {
                    // Barra de titulo (arrastrable)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF2D3038))
                            .onGloballyPositioned {
                                hitRects["windowTitle"] = it.boundsInRoot()
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "DEXDROID Shell",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.weight(1f))
                        WindowButton(Color(0xFFE0B341), isClickable = true, onHit = { hitRects["windowMinimize"] = it })
                        Spacer(Modifier.width(6.dp))
                        WindowButton(Color(0xFF45A049), isClickable = true, onHit = { hitRects["windowMaximize"] = it })
                        Spacer(Modifier.width(6.dp))
                        WindowButton(Color(0xFFE05545), isClickable = true, onHit = { hitRects["windowClose"] = it })
                    }
                    // Contenido
                    Box(Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            "Ventana de demostracion: arrastrala por la barra de titulo " +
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
                        .onGloballyPositioned {
                            hitRects["resizeHandle"] = it.boundsInRoot()
                        }
                )
            }
        }
        } // if windowOpen

        // Menu inicio
        if (startMenuOpen) {
            StartMenu(
                apps = apps,
                icons = mapOf(
                    "Chrome" to Icons.Default.Web,
                    "Files" to Icons.Default.Folder,
                    "Ajustes" to Icons.Default.Settings
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 60.dp)
                    .zIndex(3f),
                onHit = { key, rect -> hitRects["startMenu_$key"] = rect },
                onLaunch = { app ->
                    onLaunchApp(app)
                    startMenuOpen = false
                },
                onClose = { startMenuOpen = false }
            )
        }

        // Taskbar
        DesktopTaskbar(
            context = context,
            startMenuOpen = startMenuOpen,
            onToggleStartMenu = { startMenuOpen = !startMenuOpen },
            onHitStartMenu = { hitRects["startMenu"] = it },
            onHitChrome = { hitRects["taskbarChrome"] = it },
            onHitFiles = { hitRects["taskbarFiles"] = it },
            modifier = Modifier.align(Alignment.BottomCenter).zIndex(2f)
        )

        // Cursor del puntero virtual
        VirtualPointerCursor(
            position = Offset(
                pointer.xNorm * rootSize.width.coerceAtLeast(1),
                pointer.yNorm * rootSize.height.coerceAtLeast(1)
            ),
            pressed = pointer.down
        )

        // Click logic: al soltar el boton sobre una zona, ejecutar su accion
        LaunchedEffect(pointer.down) {
            if (!pointer.down) {
                val px = Offset(pointer.xNorm * rootSize.width, pointer.yNorm * rootSize.height)
                val zone = isInside(px)
                if (zone != null) {
                    if (zone.startsWith("startMenu_")) {
                        val index = zone.removePrefix("startMenu_").toIntOrNull() ?: -1
                        if (index in apps.indices) {
                            onLaunchApp(apps[index])
                            startMenuOpen = false
                        }
                    } else {
                        when (zone) {
                            "startMenu" -> startMenuOpen = !startMenuOpen
                            "windowClose" -> windowOpen = false
                            "windowMaximize" -> {
                                windowMaximized = !windowMaximized
                                if (windowMaximized) {
                                    windowOffsetX = 0f
                                    windowOffsetY = 0f
                                    windowWidthDp = 900.dp
                                    windowHeightDp = 620.dp
                                }
                            }
                            "windowMinimize" -> windowOpen = false
                            "appIcon0" -> desktopApps.getOrNull(0)?.let { onLaunchApp(it.first) }
                            "appIcon1" -> desktopApps.getOrNull(1)?.let { onLaunchApp(it.first) }
                            "appIcon2" -> desktopApps.getOrNull(2)?.let { onLaunchApp(it.first) }
                        }
                    }
                }
            }
        }
    }
}

/** Puntero de flecha simple dibujado en pantalla. */
@Composable
private fun VirtualPointerCursor(position: Offset, pressed: Boolean) {
    Canvas(Modifier.fillMaxSize().zIndex(10f)) {
        // Evita que el cursor se dibuje fuera si aun no hay layout
        if (size.width == 0f || size.height == 0f) return@Canvas
        val p = Offset(
            position.x.coerceIn(0f, size.width),
            position.y.coerceIn(0f, size.height)
        )
        val path = Path()
        if (pressed) {
            // Flecha "cerrada" al presionar
            path.moveTo(p.x, p.y)
            path.lineTo(p.x + 12f, p.y + 12f)
            path.lineTo(p.x + 6f, p.y + 16f)
            path.lineTo(p.x + 16f, p.y + 22f)
            path.lineTo(p.x + 12f, p.y + 26f)
            path.lineTo(p.x + 2f, p.y + 18f)
            path.lineTo(p.x - 2f, p.y + 24f)
            path.close()
        } else {
            path.moveTo(p.x, p.y)
            path.lineTo(p.x + 14f, p.y + 10f)
            path.lineTo(p.x + 8f, p.y + 16f)
            path.lineTo(p.x + 20f, p.y + 28f)
            path.lineTo(p.x + 16f, p.y + 32f)
            path.lineTo(p.x + 4f, p.y + 20f)
            path.lineTo(p.x - 2f, p.y + 26f)
            path.close()
        }
        drawPath(path, color = Color.Black)
        drawPath(path, color = Color.White, style = Stroke(width = 1.6f))
    }
}

@Composable
private fun DesktopIcon(
    icon: ImageVector,
    label: String,
    onHit: (Rect) -> Unit,
    onLaunch: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .onGloballyPositioned { onHit(it.boundsInRoot()) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFF2D3038), RoundedCornerShape(12.dp))
                .clickable(onClick = onLaunch),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun WindowButton(color: Color, isClickable: Boolean = false, onHit: (Rect) -> Unit = {}) {
    Box(
        Modifier
            .size(12.dp)
            .clip(CircleShape)
            .onGloballyPositioned { if (isClickable) onHit(it.boundsInRoot()) }
            .background(color)
    )
}

@Composable
private fun DesktopTaskbar(
    context: Context,
    startMenuOpen: Boolean,
    onToggleStartMenu: () -> Unit,
    onHitStartMenu: (Rect) -> Unit,
    onHitChrome: (Rect) -> Unit,
    onHitFiles: (Rect) -> Unit,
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
        TaskbarButton(
            Icons.Default.Home, "Inicio", active = startMenuOpen,
            onClick = onToggleStartMenu,
            onHit = onHitStartMenu
        )
        Spacer(Modifier.width(6.dp))
        TaskbarButton(Icons.Default.Web, "Chrome", active = true, onClick = {}, onHit = onHitChrome)
        Spacer(Modifier.width(6.dp))
        TaskbarButton(Icons.Default.Folder, "Files", active = false, onClick = {}, onHit = onHitFiles)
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
private fun TaskbarButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    onHit: (Rect) -> Unit
) {
    Box(
        modifier = Modifier
            .onGloballyPositioned { onHit(it.boundsInRoot()) }
            .background(if (active) Color(0xFF2A2F3D) else Color.Transparent, RoundedCornerShape(6.dp))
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
private fun StartMenu(
    apps: List<LaunchableApp>,
    icons: Map<String, ImageVector>,
    modifier: Modifier,
    onHit: (Int, Rect) -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = modifier
            .width(220.dp)
            .background(Color(0xFF171A24), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF2A2F3D), RoundedCornerShape(10.dp))
    ) {
        Column(Modifier.padding(8.dp)) {
            Text(
                "Aplicaciones",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
            apps.take(15).forEachIndexed { index, app ->
                StartMenuItem(
                    icon = icons[app.label] ?: Icons.Default.Web,
                    label = app.label,
                    onHit = { onHit(index, it) },
                    onLaunch = { onLaunch(app) },
                    onClose = onClose
                )
            }
        }
    }
}

@Composable
private fun StartMenuItem(
    icon: ImageVector,
    label: String,
    onHit: (Rect) -> Unit,
    onLaunch: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onHit(it.boundsInRoot()) }
            .background(Color.Transparent, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White)
        Spacer(Modifier.width(10.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium)
    }
}