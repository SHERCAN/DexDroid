# PLAN V2 — DexDroid como estación de escritorio Linux embebida

Basado en: PLAN_DE_TRABAJO.md (V1), GATE2_Investigacion.md y GATE3_Root.md.
Metodología: pasos pequeños e incrementales. Cada paso produce un entregable verificable antes de continuar.

## Convención

- [x] = completado
- [ ] = pendiente
- Cada paso tiene criterio de verificación explícito.

---

## Contexto y decisión

### Lo que quedó demostrado (GATEs anteriores)

| Hallazgo | Evidencia |
|---|---|
| AVF/pKVM imposible en este dispositivo | No existe `/dev/kvm`; `android.software.virtualization_framework=false`; kernel arranca en EL1 sin pvmfw; no hay kernel custom para mt6897 |
| DisplayLink = solo espejo | El display virtual de DisplayLink reporta `canHostTasks=false`: apps de terceros NO pueden abrirse ahí; mouse muere al perder foco |
| Windowing APK-puro inviable como producto | Sin `force_desktop_mode_on_external_displays`; freeform limitado a lo que el OEM permite |

### Lo que quedó funcionando (stack actual)

```
Teléfono: Xiaomi POCO X6 Pro 2311DRK48G "duchamp" · Android 16 SDK 36 · HyperOS OS3.0.8.0
ADB PC:   C:\android\platform-tools\adb.exe   (device Y5U8SB6U8ZLRSMZ7D)

Termux v0.118.3 (build GitHub DEBUG → run-as disponible)
 └─ proot-distro debian (Debian 13 trixie)
     ├─ XFCE4 + dbus-x11 + xvfb + x11vnc instalados
     └─ /root/start-desktop.sh:
          Xvfb :99 -screen 0 1920x1080x24 -extension MIT-SHM
          dbus-launch startxfce4  (DISPLAY=:99)
          x11vnc -nopw -listen 127.0.0.1 -rfbport 5900 -noshm -noxdamage -forever
          wait                    ← CRÍTICO: proot mata hijos al salir del script
     └─ logs: /root/{xvfb,vnc,xfce}.log
 └─ ~/start-desktop.sh  (wrapper de usuario; log: ~/desktop.log)

Cliente: AVNC 3.2.2 conecta vía intent: am start -a android.intent.action.VIEW -d 'vnc://127.0.0.1:5900'
Monitor externo: DisplayLink SOLO ESPEJO del teléfono → se ve el escritorio Linux a pantalla completa.
Teclado/mouse BT van a la app con foco (AVNC reenvía al VNC).
```

### Decisión (pivot)

**DexDroid 2.0** = app que embebe el cliente VNC (reemplaza a AVNC) + gestiona el escritorio remoto
(start/stop/resolución/apps) vía `RunCommandService` de Termux. Configuración manual (presets), sin detección automática.

Licencia: MultiVNC es GPL-3 → el código vendido hereda GPL-3. OK para proyecto personal.

---

## PARTE 1 — Escritorio Linux (lado Termux/Debian)

### FASE L0 — Control headless y parametrización

#### L0.1 Habilitar control externo de Termux ✅ prerequisito de todo DexDroid 2.0
- [ ] Escribir `allow-external-apps=true` en `/data/data/com.termux/files/home/.termux/termux.properties`
      (vía `adb shell run-as com.termux` o `echo` desde sesión termux).
- [ ] Ejecutar `termux-reload-settings` (o reiniciar Termux) para que las properties apliquen.
- [ ] Verificar: `am startservice --user 0 -n com.termux/.app.RunCommandService ...` ejecuta un comando real.
- Criterio: comando de prueba crea archivo visible en `$HOME`.

#### L0.2 Parametrizar resolución
- [ ] Crear `/root/desktop.conf` con `RES=1920x1080x24`.
- [ ] Modificar `/root/start-desktop.sh` para leer `$RES` de ese archivo.
- [ ] Crear `/root/stop-desktop.sh` (patrón `[s]tart-desktop` + pkill Xvfb/x11vnc — ver truco corchetes en Riesgos).
- Criterio: cambiar RES → stop → start → conectar VNC y ver la nueva resolución aplicada.

### FASE L1 — Tematizar XFCE (OPCIÓN ELEGIDA)

#### L1.1 Paquete base de apariencia
- [ ] `apt install materia-gtk-theme papirus-icon-theme fonts-noto` (+ cursor opcional).
- [ ] Aplicar vía `xfconf-query`:
      `-c xsettings -p /Net/ThemeName -s Materia-dark`,
      `-p /Net/IconThemeName -s Papirus-Dark`,
      `-c xfwm4 -p /general/theme -s Materia-dark`.
- Criterio: screenshot dentro de Xvfb (`apt install scrot; DISPLAY=:99 scrot /root/t.png`) muestra tema oscuro + iconos nuevos.

#### L1.2 Dock y panel
- [ ] Instalar `plank`, autostart en `~/.config/autostart/plank.desktop`.
- [ ] Panel superior delgado: transparencia, menú Whisker con icono, reloj compacto, quitar switcher de workspaces.
- Criterio: dock visible y fijo abajo; panel limpio arriba; sobrevive restart del desktop.

#### L1.3 Fondo de pantalla
- [ ] Wallpaper 1920x1080 copiado a `/usr/share/backgrounds/`, fijado con `xfconf-query -c xfce4-desktop -p /backdrop/screen0/monitorVirtual1/workspace0/last-image -s <ruta>`.
- Criterio: persiste tras reiniciar el escritorio.

### FASE L2 — Apps modernas (estética GNOME sin Shell)

- [ ] `apt install nautilus gnome-text-editor gnome-calculator evince eog gnome-system-monitor file-roller`
- [ ] Nautilus como gestor por defecto (`xdg-mime default org.gnome.Nautilus.desktop inode/directory`).
- [ ] Accesos directos en dock (Plank: abrir app → "Keep in dock").
- Criterio: cada app abre sobre DISPLAY=:99 sin crash (pgrep + screenshot); Nautilus abre carpetas.

### FASE L3 — QoL y rendimiento VNC

- [ ] Desactivar salvapantallas/bloqueo: xfconf power manager off (evita pantalla negra en VNC).
- [ ] `gtk-enable-animations=false` en gtk-3.0/settings.ini → menos tráfico VNC, más fluidez.
- [ ] `apt install flameshot htop btop` + atajo PrtSc→flameshot en settings de teclado de XFCE.
- [ ] (Opcional) Audio: `pulseaudio module-native-protocol-tcp` + cliente PulseAudio en Android — dejar para después, no bloquea.
- Criterio: sesión VNC sin cortes por ahorro de energía; capturas funcionan.

### FASE L4 — Reproducibilidad

- [ ] Consolidar TODO lo anterior en `/root/setup-theming.sh` idempotente (re-ejecutable sin romper).
- [ ] Copiar el script + `desktop.conf` a este repo en `docs/device/` (fuente de verdad versionada).
- Criterio: `proot-distro login debian -- /root/setup-theming.sh` en una instalación limpia deja el escritorio idéntico.

---

## PARTE 2 — DexDroid 2.0 (lado app)

### FASE D0 — Prerrequisitos

- [ ] Mantener build GitHub debug de Termux (run-as depende de firma debug).
- [ ] Confirmar whitelist batería activa: `dumpsys deviceidle whitelist | grep com.termux`.

### FASE D1 — DesktopManager (control del escritorio)

> Código base ya escrito en el repo (`desktop/DesktopManager.kt` + tab "Desktop");
> los ítems quedan abiertos hasta verificar en el teléfono.

- [ ] Manifest: `<uses-permission android:name="com.termux.permission.RUN_COMMAND"/>`,
      `<uses-permission android:name="android.permission.INTERNET"/>` (el probe TCP y el futuro
      socket VNC van por loopback) y `<queries><package android:name="com.termux"/></queries>`
      (visibilidad de paquete, Android 11+). ✅ ya aplicado al manifiesto.
- [ ] Lanzar el servicio con `startForegroundService` (válido siempre; necesario si la app llegara a
      enviar comandos desde segundo plano en Android 12+).
- [ ] `DesktopManager.kt`: envío de comandos vía Intent a `com.termux/.app.RunCommandService`
      con extras `RUN_COMMAND_PATH=/data/data/com.termux/files/usr/bin/bash`,
      `RUN_COMMAND_ARGUMENTS=[-c, <cmd>]`, `RUN_COMMAND_WORKDIR`, `RUN_COMMAND_BACKGROUND=true`.
- [ ] Comandos: **start** (`setsid nohup proot-distro login debian -- /root/start-desktop.sh &`),
      **stop** (`/root/stop-desktop.sh`), cambio de resolución (editar conf + stop + start).
- [ ] Estado SIN depender de output del comando: probe TCP a `127.0.0.1:5900` leyendo banner `RFB 003.008` (timeout 500 ms).
- [ ] UI mínima: tarjeta estado + botones Iniciar/Detener en tab nuevo "Desktop".
- Criterio: desde DexDroid, iniciar → probe OK; detener → probe falla. Verificado con app cerrada/reabierta.

### FASE D2 — Cliente VNC embebido (MultiVNC vendored)

- [ ] Vendoring de clases core de MultiVNC (RFB protocol + canvas) → paquete interno; nota GPL-3 en README + About.
- Nota V2.1: el cliente Android de MultiVNC depende de NDK/JNI (libvncclient). Alternativa evaluada:
  cliente RFB mínimo en Kotlin puro (RAW/Hextile basta sobre localhost para XFCE) — sin NDK y sin
  heredar GPL fuera del módulo. Decidir al iniciar D2; el contrato con DesktopManager no cambia.
- [ ] `DesktopActivity`: fullscreen inmersivo, conecta a `127.0.0.1:5900`, estados carga/error/reconectando.
- [ ] Input: teclado BT (KeyEvent→keysym RFB incl. Ctrl/Esc/F-keys), puntero (MotionEvent→PointerEvent), scroll rueda.
- [ ] Reconexión: si cae socket → retry con backoff; si murió el X completo → ofrecer botón "Reiniciar escritorio" (usa DesktopManager).
- Criterio: escritorio usable 100% desde DexDroid (sin AVNC): abrir apps, escribir, hacer click, scroll.

### FASE D3 — Toolbar flotante + configuración

- [ ] Toolbar auto-hide (tap en borde): botones = teclado virtual, resolución, launcher apps Linux, desconectar.
- [ ] Presets de resolución: 1920x1080 / 1920x1200 / 2560x1600 / nativa → escriben `desktop.conf` + restart + auto-reconexión (mostrar progreso).
- [ ] Launcher: lista editable de shortcuts que ejecutan `proot-distro login debian -- bash -lc 'DISPLAY=:99 <app> &'`.
- [ ] DataStore: puerto, resolución elegida, autostart-al-abrir, contraseña VNC opcional (flag `-rfbauth`).
- Criterio: cambio de resolución desde toolbar reconecta solo; shortcuts abren apps Linux visibles en el canvas.

### FASE D4 — Pulido y GATE V2

- [ ] Autostart completo: abrir DexDroid → (si config activa) iniciar desktop → conectar canvas automáticamente.
- [ ] Limpiar tabs legacy: Capabilities queda como diagnóstico; quitar Presentation/display externo de V1.
- [ ] Manejo de errores con mensajes accionables (Termux no instalado / allow-external-apps off / Debian sin instalar).
- [ ] **GATE V2**: demo completa — abrir DexDroid → iniciar escritorio → usarlo con teclado/mouse BT en monitor espejo, cambiar resolución en caliente, lanzar app Linux desde toolbar.
- Criterio: demo de punta a punta sin tocar Termux ni AVNC.

---

## PISTAS OPCIONALES (evaluadas, documentadas para el futuro)

| Pista | Qué es | Cuándo tomarla |
|---|---|---|
| A. MATE/LXQt | Escritorios alternativos ligeros: `apt install mate-desktop-environment` o `lxqt-core`; elegir sesión en `desktop.conf` | Si XFCE cansa visualmente pero se quiere seguir ligero |
| B. KDE Plasma X11 | Ubuntu 25.10 en segundo proot-distro + Plasma con render software | Experimento timebox 1 sesión; expectativa: lento en animaciones |
| C. Wayland moderna | sway/labwc headless (pixman) + wayvnc en puerto 5901 | Si se acepta flujo tiling; compositor moderno real sin GPU |

Notas: ninguna habilita GNOME Shell (requiere GPU/EGL — inviable sin root). Las pistas conviven con el stack actual.

---

## Riesgos y lecciones aprendidas (aplicar durante TODAS las fases)

1. **proot mata procesos hijos** al salir del script → todo daemon termina en `wait`.
2. **SysV shm bloqueado por Android** → x11vnc SIEMPRE con `-noshm`; Xvfb con `-extension MIT-SHM`.
3. **LD_PRELOAD rompe proot** ("expected absolute path: --shm-helper") → nunca exportar LD_PRELOAD en las sesiones que lanzan el desktop.
4. **pkill se auto-machea** si el patrón aparece en su propia cmdline → usar corchetes: `pkill -f '[s]tart-desktop'` y llamarlo en proceso aislado.
5. **Quoting anidado PS→adb→bash→proot corrompe args** → pasar scripts como base64 verificado por stdin, nunca inline largos.
   (La vía DexDroid→Intent usa extras tipados sin shells intermedios: este riesgo solo aplica depurando con adb.)
6. **MIUI bloquea logcat de apps** → verificar por canales TCP/archivos, no por logcat.
7. **run-as solo existe en el build debug de GitHub** → no actualizar Termux desde Play/F-Droid ni firmar la app distinta.
8. **DisplayLink es espejo** → toda la propuesta asume mirror; no invertir más tiempo en displays separados.

---

## Orden de ejecución sugerido

L0 → L1 → L2 → L3 → L4 (resultados visuales rápidos, riesgo bajo)
→ D0 → D1 → D2 → D3 → D4 (la app crece sobre un escritorio ya estable).

Pistas A/B/C: después del GATE V2, una a la vez, timeboxed.
