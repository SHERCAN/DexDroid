# GATE 3 — Veredicto empírico y plan Ruta Root

Fecha: 2026-08-18
Estado: investigación documentada, no implementada.

---

## 1. Resumen

GATE 2 concluyó (teoría): con APIs públicas se puede presentar UI propia en el monitor y, si el
display es público, lanzar apps de terceros en él. La prueba en hardware real con el módulo
DisplayLink arrojó dos limitaciones concretas que la APK pura **no puede** sortear:

1. **Las apps se abren en el móvil, no en el monitor.**
2. **El mouse virtual deja de funcionar cuando otra app pasa a primer plano.**

Este documento registra la evidencia, qué causa cada fallo a nivel de framework, qué desbloquea
root para cada uno, y la decisión de no implementarlo aún.

---

## 2. Evidencia en hardware (prueba real, 2026-08-18)

Setup: teléfono Android (API 36) + adaptador/módulo DisplayLink + monitor externo.

### 2.1 El display externo es un display virtual del sistema
- El monitor es creado por el módulo DisplayLink (`com.displaylink.presenter`) como
  `DisplayInfo` con `type VIRTUAL`.
- `canHostTasks=false`, lo que confirma que **el sistema no permite alojar tareas
  (activities) en ese display**. Solo `Presentation` (nuestro escritorio) puede dibujar ahí.

### 2.2 Comportamiento observado
| Prueba | Resultado |
|---|---|
| Presentar DesktopShell en el monitor (Presentation) | OK, se ve el escritorio |
| Clic en una app del escritorio → `setLaunchDisplayId(display)` | La app abre **en el móvil** (display 0) |
| Mouse en el escritorio | Funciona mientras DexDroid está en primer plano |
| Tras abrir la app, mouse en pantalla secundaria | Deja de responder |

---

## 3. Causa raíz de cada fallo

### 3.1 Las apps no abren en el monitor
`ActivityManager.isActivityStartAllowedOnDisplay(context, displayId, intent)` devuelve `false`
para displays `VIRTUAL` no públicos / sin `canHostTasks`. `setLaunchDisplayId` entonces es
ignorado silenciosamente (o lanza `SecurityException`) y la activity cae al display 0.
Según GATE 2 §2.1-2.2, la condición es triple:
- `PackageManager.FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS`, y
- display **público** con `canHostTasks=true`, y
- `isActivityStartAllowedOnDisplay() == true`.

Con DisplayLink esto no se cumple → el sistema "obliga" a abrir en el display principal.

### 3.2 El mouse se pierde
Nuestra inyección de puntero se implementa como `dispatchTouchEvent` en `MainActivity`.
Un Activity de Android solo recibe eventos de input mientras está en primer plano (focused).
Al abrir la app de terceros, DexDroid pierde el foco y deja de recibir los `MotionEvent` del
mouse → el escritorio queda "mudo".

---

## 4. Qué cambia con root

Con root, DexDroid ya no es una APK que "pide permiso al framework": es un cliente de un
servicio del sistema que se controla directamente. Los dos fallos se atacan así:

### 4.1 Apps en el monitor — con root
- **Relanzar la actividad en otro display**, saltando la validación
  `isActivityStartAllowedOnDisplay`, vía:
  - `am start --display <id>` (comando shell con privilegios), o
  - `service call activity` / binder interno
    (`ActivityTaskManager.moveTaskToDisplay / setLaunchDisplayId`) invocado con permisos de
    plataforma.
- **Mover la task ya creada al display externo**: equivalente a
  `ActivityManager.moveTaskToDisplay(taskId, displayId)` (API oculta del sistema disponible con
  privilegios de firma/root).
- Alternativa sin cambiar el lanzamiento "a posteriori":
  `wm stack move` / `am task lock` (herramientas de shell que root permite invocar).

Esto replica lo que hacen los fabricantes con su "modo escritorio" (Samsung DeX) internamente.

### 4.2 Mouse en segundo plano — con root
- Otorgar a DexDroid el permiso de firma `android.permission.INJECT_EVENTS`.
  - No se concede con `pm grant` (es permiso `signature|privileged`).
  - Con root: instalar la APK en la partición `/system/priv-app` (o `appops`/`pm install
    --privileged`), o firmar con la plataforma.
- Con `INJECT_EVENTS`, un **servicio en segundo plano** puede inyectar `MotionEvent` y
  `KeyEvent` en cualquier display usando `InputManager.injectInputEvent()` — sin importar qué
  app esté enfocada. Así el mouse funciona aunque la app del usuario esté en primer plano.
- Es el mismo mecanismo de AppMgr/scrcpy en modo root.

---

## 5. Costos / riesgos de root

| Ítem | Impacto |
|---|---|
| Play Integrity | Se pierde (Play Store, GPay, banca, algunas apps fallan) |
| Bootloader desbloqueado | El módulo DisplayLink u otras apps pueden negarse en algunos firmwares (verificar) |
| Garantía | Se anula según fabricante |
| Seguridad | Se reduce (cualquier proceso con root controla el dispositivo) |
| Mantenimiento | Cada OTA/update del firmware puede romper el desbloqueo |
| Firma de plataforma vs root | Firmar como plataforma requiere tener el `.pk8/.x509` de la ROM; root instala como priv-app sin re-firmar el sistema |

---

## 6. Alternativa sin root (parcial)

Un **AccessibilityService** (`TYPE_TOUCH_EXPLORATION` / dispatching gestures) puede inyectar
taps/swipes en segundo plano **sin root**, pero:
- Cubre el problema 2 (mouse en segundo plano) de forma limitada.
- **No** cubre el problema 1 (lanzar apps en un display virtual sin `canHostTasks`).

Por tanto: AccessibilityService es una mejora intermedia, no un reemplazo de la ruta root.

---

## 7. Decisión (2026-08-18)

- **No** rootear ni implementar la ruta root en esta iteración.
- Continuar con GATE 2 "superado de forma parcial" dentro del alcance APK pura:
  DexDroid = desktop launcher que presenta su propio escritorio (Presentation) y abre apps
  **en el móvil** con navegación al sistema, documentando la limitación del display virtual.
- Dejar este documento como plan de contingencia si el proyecto decide perseguir
  la experiencia DeX completa.

---

## 8. Próximos pasos sugeridos (si se retoma root)
1. Investigar método de desbloqueo para este dispositivo/ROM exacto (costos, OTA).
2. Verificar que el módulo DisplayLink funciona con bootloader desbloqueado.
3. Prueba A: `am start --display <id>` desde shell root → confirmar que Chrome abre en el monitor.
4. Prueba B: instalar DexDroid en `/system/priv-app` y probar `injectInputEvent` desde un
   servicio en segundo plano.
5. Si A y B pasan: re-evaluar el alcance del proyecto (DexDroid como "window manager" de
   sistema con gestión completa de ventanas vía API ocultas).