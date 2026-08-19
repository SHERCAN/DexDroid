# GATE 2 — Investigación: ¿puede una APK normal lanzar apps de terceros como ventanas en un display externo?

Fecha de investigación: 2026-08-18
Fuente principal: documentación oficial de Android developers (verificada en línea hoy).

---

## 1. La pregunta de GATE 2

> ¿Podemos obtener un comportamiento de ventanas suficientemente bueno con aplicaciones de
> terceros utilizando exclusivamente las APIs disponibles para una APK normal (sin root, sin
> firmar como sistema)?

Si NO, hay que identificar qué partes requieren soporte del sistema (OEM/ROM) y decidir si
DexDroid puede lograr un "escritorio funcional" solo con APIs públicas.

## 2. APIs oficiales existentes (verificadas)

### 2.1 `ActivityOptions.setLaunchDisplayId(int)` — API 26
`android.app.ActivityOptions#setLaunchDisplayId`

- "Sets the id of the display where the activity should be launched."
- **Restricción 1:** "An app can launch activities on **public displays** or displays where the
  app already has activities."
- **Restricción 2:** si `ActivityManager.isActivityStartAllowedOnDisplay(context, displayId,
  intent)` devuelve `false` (display privado, virtual o propiedad del sistema), el lanzamiento
  lanza una `SecurityException`.
- **Restricción 3:** "Setting launch display id will be **ignored** on devices that don't have
  `PackageManager.FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS`."

→ Para lanzar apps de terceros en el monitor, el dispositivo debe exponer el feature
`android.software.activities_on_secondary_displays` y el display debe ser **público**.

### 2.2 `ActivityManager.isActivityStartAllowedOnDisplay` — API 29
`android.app.ActivityManager#isActivityStartAllowedOnDisplay`

- "Check if the context is allowed to start an activity on specified display. Some launch
  restrictions may apply to secondary displays that are **private, virtual, or owned by the
  system**."
- Es la API de **comprobación previa** que DexDroid debe llamar antes de intentar el lanzamiento
  (http://yes, para no depender de probar y capturar la excepción).

### 2.3 `ActivityOptions.setLaunchBounds(Rect)` — API 24
`android.app.ActivityOptions#setLaunchBounds`

- "Sets the bounds (window size and position) that the activity should be launched in."
- **Debe tenerse en cuenta:** "This value is **ignored** on devices that don't have
  `PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT` or `FEATURE_PICTURE_IN_PICTURE` enabled,
  and on displays that don't support freeform and PiP windows."

→ El redimensionado/posicionado inicial de la ventana solo funciona si el dispositivo declara
soporte freeform o PiP. Dato complementario: la guía oficial de multi-window indica que
`setLaunchBounds` "has no effect if the device is **not in desktop windowing mode**".

### 2.4 Features de dispositivo relevantes

| Feature | Constante | Significado |
|---|---|---|
| `android.software.activities_on_secondary_displays` | `FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS` (API 26) | "The device supports **running activities** on secondary displays" (físicos y virtuales) |
| freeform | `FEATURE_FREEFORM_WINDOW_MANAGEMENT` (API 24) | "The device supports freeform window management" |

Estos se consultan con `PackageManager.hasSystemFeature(...)` — **sin permisos**.

### 2.5 Desktop windowing mode ("modo escritorio")
Guía oficial de multi-window (developer.android.com/guide/topics/ui/multi-window):

- "Desktop windowing mode, in which users can **freely resize each activity**, can be **enabled
  by manufacturers of large screen devices**."

→ El modo que hace que las ventanas sean movibles/redimensionables por el usuario NO lo activa
una APK: lo habilita el sistema/fabricante (lo que hace Samsung DeX como feature del framework).
Una app normal no puede "poner" el sistema en modo escritorio.

### 2.6 Android 16 (API 36) — cambio de comportamiento clave
`developer.android.com/about/versions/16/behavior-changes-16` — "Device form factors":

- Para apps que apuntan a API level 36: **"orientation, resizability, and aspect ratio
  restrictions no longer apply on displays with smallest width >= 600dp"**.
- Se ignoran (en pantallas grandes, full-screen y multi-window): `screenOrientation`,
  `resizeableActivity`, `minAspectRatio`, `maxAspectRatio`, `setRequestedOrientation()`.

→ **Impacto directo en GATE 2:** el mayor obstáculo histórico para lanzar apps de terceros en
un monitor era que muchas apps (p. ej. Instagram, WhatsApp, juegos) están bloqueadas a portrait
y/o no redimensionables. En un display externo (>= 600dp eso es casi cualquier monitor), Android
16 **ignora esas restricciones**, haciendo que muchísimas más apps sean lanzables y
redimensionables que en versiones anteriores.

## 3. Análisis — qué es posible con una APK normal

### 3.1 Posible con APIs públicas
1. **Detectar el monitor** conectado (ya implementado, `DisplayCapabilitiesRepository`).
2. **Presentar UI propio en el monitor** (ya implementado, `Presentation` + Compose).
3. **Lanzar apps de terceros EN el monitor**, si:
   - el dispositivo tiene `FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS`, y
   - `isActivityStartAllowedOnDisplay()` devuelve `true` (display público), y
   - la app apunta a API 36 (ya apuntamos a 36) → se ignoran restricciones de orientación/
     resizability en pantallas grandes.
   Uso: `startActivity(intent, ActivityOptions.setLaunchDisplayId(displayId).toBundle())`.
4. **Especificar bounds iniciales** de la ventana con `setLaunchBounds` (solo si el dispositivo
   soporta freeform/PiP; en la práctica muchos no lo declaran).

### 3.2 NO posible con APIs públicas
1. **Controlar ventanas de apps ajenas después de lanzarlas** — mover, redimensionar,
   minimizar, maximizar, ordenar, cambiar foco, Alt+Tab: eso requiere APIs ocultas del sistema
   (`ActivityTaskManager`/`WindowManagerService`, freeform de sistema, o permisos de firma de
   plataforma) que NO están disponibles para una APK normal.
2. **Activar el "desktop windowing mode"** del dispositivo desde la app.
3. **Crear displays privados y lanzar apps en ellos** (dispensa reservada al sistema).

### 3.3 Conclusión parcial
- DexDroid SÍ puede, con APIs públicas, **lanzar apps reales de terceros en el monitor** y
  darles un rectángulo inicial. Eso ya es un "escritorio" funcional a nivel usuario: abre
  Chrome, edita un documento, ve YouTube — cada app en el monitor.
- La **gestión completa de ventanas tipo DeX** (arrastrar/mover/redimensionar cualquier app ya
  abierta, minimizar, etc.) **no es factible sin soporte del sistema**. Depende totalmente del
  fabricante: si el dispositivo expone desktop windowing mode (o los flags de Android 16),
  el sistema lo provee; si no, DexDroid no puede imponerlo.

## 4. Plan de experimento empírico (GATE 2)

La documentación del fabricante importa más que la de Google: hay que verificar en el
**hardware real** (dispositivo con Android >= 16 conectado al monitor vía USB-C/HDMI):

1. Con el monitor conectado, comprobar (sin permisos):
   - `hasSystemFeature(FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS)`
   - `hasSystemFeature(FEATURE_FREEFORM_WINDOW_MANAGEMENT)`
   - `hasSystemFeature(FEATURE_PICTURE_IN_PICTURE)`
   - `WindowManager.getDisplays()` → ¿el monitor es público o privado?
2. Probar `isActivityStartAllowedOnDisplay(context, externalDisplayId, launcherIntent(CHROME))`.
3. Probar lanzar Chrome en el monitor con `setLaunchDisplayId`: ver si abre en el monitor y en
   qué modo (full-screen, freeform, o si lo ignora).
4. Probar `setLaunchBounds` para posicionar/redimensionar la ventana de Chrome.
5. Probar con apps problemáticas (WhatsApp/Instagram): ver si Android 16 las fuerza a
   landscape/redimensionable en el display grande.
6. Probar AdbManager/gestión de tareas disponibles: qué es alcanzable con `getRunningTasks`
   (requiere permiso restringido en Android 11+) y `resizeTask` (oculto).

> Paso 1 y 2 se pueden implementar ya en DexDroid como "prueba de GATE 2" en la pantalla de
> Capacidades: mostrar los features + resultado de `isActivityStartAllowedOnDisplay` en vivo.

## 5. Decisión GATE 2 — borrador

Dependiente de la prueba 3 y 4 del experimento:

- **Si las apps de terceros aparecen en el monitor y el sistema permite redimensionarlas**
  (desktop windowing mode activo): GATE 2 superado parcialmente → continuar Fase C centrando el
  desarrollo en el launcher/presentación de apps en el monitor y delegando la gestión de
  ventanas al sistema.
- **Si las apps solo abren a pantalla completa o fallan**: GATE 2 no se supera con APK pura.
  Opciones:
  A. Redefinir el alcance: DexDroid es un "desktop launcher" de apps en el monitor (abre cada
     app, navegación entre ellas via sistema), documentando que la gestión de ventanas es
     provista por el fabricante cuando la habilita.
  B. Evaluar necesidad de soporte del sistema (root / firma de plataforma / custom ROM) y
     documentar el costo.
  C. Enfoque tipo Android-Dex (scrcpy sobre la propia app): streaming del propio dispositivo,
     descartado porque depende de otro SO.

## 6. Referencias (verificadas hoy)
- https://developer.android.com/reference/android/app/ActivityOptions (setLaunchDisplayId,
  setLaunchBounds)
- https://developer.android.com/reference/android/app/ActivityManager#isActivityStartAllowedOnDisplay
- https://developer.android.com/reference/android/content/pm/PackageManager
  (FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS, FEATURE_FREEFORM_WINDOW_MANAGEMENT)
- https://developer.android.com/guide/topics/ui/multi-window
- https://developer.android.com/about/versions/16/behavior-changes-16 (Device form factors)