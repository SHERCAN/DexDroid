# PLAN DE TRABAJO — Android Desktop Experience (AndroidDEX)

Basado en: "Plan de desarrollo — Android Desktop Experience para Android 16+.md"
Metodología: pasos pequeños e incrementales. Cada paso compila y queda verificado antes de continuar.

## Convención

- [x] = completado
- [ ] = pendiente
- Cada paso produce un entregable compilable y verificable.

---

## FASE A — Fundamentos y viabilidad (objetivo: GATE 1)

### A1. Inicializar el proyecto Gradle ✅
- [x] Crear estructura del proyecto (settings, build files, wrapper Gradle 8.14).
- [x] Configurar Kotlin 2.2.20 + Compose + AGP 8.13.1 + API 36.
- [x] Inicializar repositorio git con .gitignore.
- [x] Criterio: `gradlew assembleDebug` compila (`BUILD SUCCESSFUL in 3m 10s`, APK generada).

### A2. Fase 0 — Detección de capacidades (Viabilidad) ✅
- [x] Módulo `DeviceCapabilities`: enumerar displays, detectar pantalla externa, resolución, densidad, orientación, refresh rate.
- [x] Detectar dispositivos de entrada (mouse, teclado, touch) vía InputManager.
- [x] Suscripción a eventos de conexión/desconexión de displays (DisplayManager.DisplayListener).
- [x] UI en vivo que muestra las capacidades detectadas.
- [x] Criterio: la app muestra células de detección en tiempo real sin permisos de sistema (`BUILD SUCCESSFUL`).

### A3. GATE 1 — External Display (demo ejecutable) ✅
- [x] Botón "Probar pantalla externa" que lanza un Presentation de Compose en el display secundario.
- [x] El teléfono mantiene su UI operativa mientras el monitor muestra la ventana de prueba.
- [x] Presentación automática al conectar el monitor (DisplayListener + LaunchedEffect).
- [x] Criterio: GATE 1 demostrable en código (`BUILD SUCCESSFUL`; requiere hardware real para validación física).

---

## FASE B — Desktop Shell (Fases 1-2 del plan)

### B1. Launcher ✅
- [x] Enumerar aplicaciones instaladas con PackageManager (nombre, icono, categoría).
- [x] Grilla de apps en Compose + búsqueda.
- [x] Abrir apps con Intent launcher (`AppLauncher`).

### B2. Desktop UI básico ✅
- [x] Fondo + área de trabajo + ventana de ejemplo redimensionable (arrastrable por título).
- [x] Taskbar: botón inicio (menú), apps abiertas, hora en vivo, batería real, wi-fi, volumen.
- [x] Hito H2: "El dispositivo conectado a un monitor presenta una interfaz de escritorio funcional" (código listo, validación física pendiente).

---

## FASE C — Ventanas y apps de terceros (Fase 3 del plan)

### C1. Window management
- [ ] Investigar las APIs disponibles para APK normal (multi-window, resize, freeform).
- [ ] Abrir/cerrar/minimizar/maximizar/restaurar/mover/redimensionar.
- [ ] Alt+Tab + apps recientes (por capacidad del dispositivo).
- [ ] GATE 2: decidir si las APIs de una APK alcanzan para apps de terceros.

---

## FASE D — Mouse, teclado y File Manager (Fases 4-5 del plan)

- [ ] Atajos de teclado (Ctrl+C/V/X, Alt+Tab, ESC, Enter).
- [ ] Mouse: click, drag, scroll, hover en el escritorio.
- [ ] File Manager con Storage Access Framework: listar, abrir, copiar, mover, renombrar, eliminar, buscar.

---

## FASE E — Integración con Android (Fase 6 del plan)

- [ ] Notificaciones (NotificationListener si el fabricante lo permite).
- [ ] Batería, Wi-Fi, Bluetooth, volumen, brillo, fecha/hora.
- [ ] Portapapeles.

---

## FASE F — Multi-display y compatibilidad (Fases 7-8 del plan)

- [ ] Teléfono en modo normal + monitor con escritorio simultáneos.
- [ ] Matriz de compatibilidad (fabricantes, funciones).
- [ ] Detección de capacidades reales en vez de `if Samsung/Xiaomi/...`.

---

## FASE G — Calidad (Fases 9-11 del plan)

- [ ] Rendimiento (RAM, CPU, FPS, batería).
- [ ] Seguridad (permisos mínimos, sin root).
- [ ] UX: theming (dark/light), resoluciones 1080p/1440p/4K, animaciones ligeras.

---

## Decisiones técnicas ya tomadas

| Decisión | Valor | Fuente |
|---|---|---|
| Lenguaje | Kotlin | Plan §5 |
| UI | Jetpack Compose (Material 3) | Plan §5 |
| compileSdk / targetSdk | 36 (Android 16) | Plan §5 |
| minSdk | 36 (Android 16+) | Plan §3 |
| AGP | 8.13.1 | Compatible Gradle 8.14 |
| Kotlin / Compose plugin | 2.2.20 | Caché local |
| Gradle Wrapper | 8.14 | Caché local |
| Package | com.androiddex.desktop | — |
