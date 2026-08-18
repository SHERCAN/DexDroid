# Plan de desarrollo — Android Desktop Experience para Android 16+

## 1. Objetivo del proyecto

Desarrollar una única aplicación APK para Android 16+ capaz de transformar un teléfono Android compatible en una experiencia de escritorio similar a Samsung DeX, utilizando el propio teléfono como unidad de procesamiento y un monitor externo como pantalla principal.

El objetivo **no es crear una ROM ni modificar el sistema operativo**, sino desarrollar un **Desktop Shell** que aproveche las capacidades nativas de Android 16 para:

- Pantallas externas.
- Ventanas múltiples.
- Teclado y mouse.
- Aplicaciones Android.
- Gestión de archivos.
- Multitarea.
- Notificaciones.
- Gestión de sesiones de escritorio.
- Interacción con periféricos.

### Objetivo conceptual

```text
                 TELÉFONO ANDROID
        ┌─────────────────────────────┐
        │          Android 16         │
        │                             │
        │       ┌──────────────┐      │
        │       │   Nuestra    │      │
        │       │     APK      │      │
        │       │ Desktop Shell│      │
        │       └──────┬───────┘      │
        │              │              │
        │        Aplicaciones         │
        └──────────────┼──────────────┘
                       │
                  USB-C / DP
                       │
                       ▼
                ┌──────────────┐
                │    Monitor   │
                └──────────────┘
                       │
                 Mouse / Keyboard
```

El teléfono debe ser el computador. No debe depender de un PC Windows, macOS o Linux para ejecutar la experiencia.

---

# 2. Definición del producto

El producto debe considerarse como:

> **Un entorno de escritorio Android independiente del fabricante, ejecutado desde una única APK y diseñado para dispositivos Android 16+ compatibles con pantalla externa.**

No debe plantearse inicialmente como:

> "Samsung DeX para cualquier Android".

La compatibilidad dependerá de las capacidades reales de cada dispositivo y del nivel de integración que permita Android y el fabricante.

---

# 3. Alcance

## Incluido

- Android 16+.
- Una única APK.
- Escritorio gráfico.
- Launcher.
- Barra de tareas.
- Menú de aplicaciones.
- Ventanas.
- Multitarea.
- Mouse.
- Teclado.
- Pantalla externa.
- Administrador de archivos.
- Notificaciones.
- Portapapeles.
- Configuración básica.
- Gestión de aplicaciones.
- Soporte multi-display.
- Detección de capacidades del dispositivo.
- Optimización para uso prolongado.

## No incluido inicialmente

- Desarrollo de una ROM.
- Modificación del kernel.
- Root.
- Drivers propios.
- Modificación de Android Framework.
- Sustitución completa de SystemUI.
- Compatibilidad garantizada con todos los fabricantes.
- Emulación de Windows.
- Ejecución de aplicaciones Windows.

---

# 4. Arquitectura propuesta

```text
                         USUARIO
                            │
                            ▼
                  ┌──────────────────┐
                  │    MONITOR       │
                  │   EXTERNO        │
                  └────────┬─────────┘
                           │
                       USB-C / DP
                           │
                           ▼
             ┌────────────────────────────┐
             │        ANDROID 16          │
             │                            │
             │ ┌────────────────────────┐ │
             │ │     Desktop Shell      │ │
             │ │                        │ │
             │ │ Desktop                │ │
             │ │ Taskbar                │ │
             │ │ Launcher               │ │
             │ │ Window Manager         │ │
             │ │ File Manager           │ │
             │ │ Notifications          │ │
             │ └───────────┬────────────┘ │
             │             │              │
             │       Android APIs         │
             │             │              │
             │ ┌───────────┴────────────┐ │
             │ │ Display Manager        │ │
             │ │ Window Manager         │ │
             │ │ Activity Manager       │ │
             │ │ Input Manager          │ │
             │ │ Storage APIs           │ │
             │ └────────────────────────┘ │
             │                            │
             │       Aplicaciones         │
             │         Android            │
             └────────────────────────────┘
```

---

# 5. Stack tecnológico

## Lenguaje

**Kotlin**

Razones:

- Lenguaje principal del ecosistema Android.
- Integración directa con Android SDK.
- Acceso a APIs modernas.
- Mejor integración con Jetpack.
- Buen soporte para aplicaciones modernas.

## UI

**Jetpack Compose**

Para:

- Desktop.
- Taskbar.
- Launcher.
- Menús.
- Ventanas propias.
- Configuración.
- File Manager.

## Android SDK

Objetivo:

**Android API 36 / Android 16**

Se debe evaluar posteriormente compatibilidad con versiones posteriores.

## APIs principales a investigar

- DisplayManager.
- WindowManager.
- ActivityManager.
- Input APIs.
- PackageManager.
- Storage Access Framework.
- Multi-window.
- Connected Displays.
- Desktop Windowing.
- Intent APIs.
- Notification APIs.

---

# 6. Fase 0 — Investigación y viabilidad

## Duración

**3–5 días**

## Objetivo

Determinar qué puede hacer una APK normal sobre Android 16 sin permisos de sistema.

## Validaciones

- [ ] Detectar pantalla externa.
- [ ] Detectar múltiples displays.
- [ ] Crear una Activity para el display externo.
- [ ] Determinar resolución disponible.
- [ ] Determinar densidad.
- [ ] Detectar orientación.
- [ ] Detectar teclado.
- [ ] Detectar mouse.
- [ ] Detectar touch.
- [ ] Ejecutar aplicaciones externas.
- [ ] Evaluar comportamiento de aplicaciones redimensionables.
- [ ] Evaluar ventanas múltiples.
- [ ] Evaluar aplicaciones que fuerzan pantalla completa.
- [ ] Evaluar aplicaciones que bloquean orientación.
- [ ] Evaluar aplicaciones que no soportan resize.

## Entregable

### Matriz de compatibilidad Android 16

| Fabricante | Modelo | Android | Display externo | Multi-window | Mouse | Keyboard | Resultado |
|---|---|---|---|---|---|---|---|
| Google | TBD | 16 | TBD | TBD | TBD | TBD | TBD |
| Motorola | TBD | 16 | TBD | TBD | TBD | TBD | TBD |
| Xiaomi | TBD | 16 | TBD | TBD | TBD | TBD | TBD |
| OnePlus | TBD | 16 | TBD | TBD | TBD | TBD | TBD |
| Samsung | TBD | 16 | TBD | TBD | TBD | TBD | Referencia |

---

# 7. GATE 1 — Pantalla externa

Antes de continuar se debe demostrar:

```text
Teléfono
   │
   ├── Android 16
   │
   └── APK
        │
        ▼
     Monitor
```

La APK debe:

1. Detectar la pantalla externa.
2. Crear la interfaz de escritorio.
3. Mostrarla en el monitor.
4. Mantener el teléfono operativo.

## Criterio de éxito

El monitor debe mostrar un escritorio independiente mientras el teléfono continúa funcionando.

### Decisión

**GO:** continuar.

**NO-GO:** investigar limitaciones del fabricante/API antes de continuar.

---

# 8. Fase 1 — Desktop Shell

## Duración

**2 semanas**

## Componentes

### Desktop

- Fondo.
- Iconos.
- Menú contextual.
- Área de trabajo.

### Taskbar

- Inicio.
- Aplicaciones abiertas.
- Aplicaciones favoritas.
- Hora.
- Batería.
- Wi-Fi.
- Bluetooth.
- Notificaciones.

### Launcher

Mostrar aplicaciones instaladas.

Ejemplo:

```text
Aplicaciones

Chrome
Files
YouTube
Spotify
WhatsApp
Telegram
Settings
...
```

## Hito H1

> El dispositivo conectado a un monitor presenta una interfaz de escritorio funcional.

---

# 9. Fase 2 — Application Launcher

## Duración

**1 semana**

Implementar:

- Enumeración de aplicaciones.
- Iconos.
- Nombre.
- Categorías.
- Favoritos.
- Búsqueda.
- Inicio de aplicaciones.

Utilizar:

- PackageManager.
- Intent.
- Launcher APIs disponibles.

## Validaciones

- [ ] Abrir aplicación.
- [ ] Cerrar aplicación.
- [ ] Volver al escritorio.
- [ ] Cambiar entre aplicaciones.
- [ ] Detectar aplicaciones instaladas.
- [ ] Detectar aplicaciones incompatibles.

---

# 10. Fase 3 — Window Management

## Duración

**2–3 semanas**

Esta es la fase de mayor riesgo técnico.

## Funciones deseadas

```text
┌───────────────────────────────┐
│ Chrome                 ─ □ X  │
├───────────────────────────────┤
│                               │
│                               │
│                               │
└───────────────────────────────┘
```

Implementar:

- Abrir.
- Cerrar.
- Minimizar.
- Maximizar.
- Restaurar.
- Mover.
- Redimensionar.
- Cambiar foco.
- Orden de ventanas.
- Alt+Tab.
- Aplicaciones recientes.

## Validación crítica

Probar:

- Chrome.
- Firefox.
- YouTube.
- WhatsApp.
- Telegram.
- Office.
- Files.
- Terminal.
- Aplicaciones de terceros.

## GATE 2

La pregunta fundamental:

> ¿Podemos obtener un comportamiento de ventanas suficientemente bueno con aplicaciones de terceros utilizando exclusivamente las APIs disponibles para una APK?

Si la respuesta es sí, continuar.

Si la respuesta es no, definir qué funciones requieren soporte del sistema.

---

# 11. Fase 4 — Mouse y teclado

## Duración

**1 semana**

### Mouse

- Click.
- Double click.
- Right click.
- Scroll.
- Drag.
- Hover.
- Focus.

### Teclado

- Ctrl+C.
- Ctrl+V.
- Ctrl+X.
- Alt+Tab.
- ESC.
- Enter.
- F1–F12.
- Teclas de dirección.
- Atajos del sistema.

## Hito

> El usuario puede utilizar el teléfono conectado al monitor como un computador utilizando mouse y teclado.

---

# 12. Fase 5 — File Manager

## Duración

**1 semana**

Funciones:

- Explorar archivos.
- Abrir.
- Copiar.
- Mover.
- Renombrar.
- Eliminar.
- Compartir.
- Crear carpetas.
- Buscar.

Utilizar Storage Access Framework y las APIs de almacenamiento modernas de Android.

No intentar acceder arbitrariamente a áreas protegidas de Android.

---

# 13. Fase 6 — Integración con Android

## Duración

**1–2 semanas**

Implementar:

- Notificaciones.
- Batería.
- Wi-Fi.
- Bluetooth.
- Volumen.
- Brillo.
- Fecha.
- Hora.
- Portapapeles.
- Dispositivos conectados.
- Configuración.

Ejemplo:

```text
┌─────────────────────────────────────────┐
│ Apps                    WiFi 🔊 🔋 10:30│
└─────────────────────────────────────────┘
```

---

# 14. Fase 7 — Multi-display

## Duración

**1 semana**

Objetivo:

```text
TELÉFONO
┌──────────────────┐
│ Android normal   │
│                  │
│ WhatsApp         │
└──────────────────┘

        │
        │ USB-C
        ▼

MONITOR
┌────────────────────────────┐
│ Desktop                    │
│                            │
│ Chrome   Files   YouTube   │
│                            │
└────────────────────────────┘
```

El teléfono debe poder continuar utilizando su interfaz normal mientras el monitor presenta el escritorio.

---

# 15. Fase 8 — Compatibilidad

## Duración

**2 semanas**

Probar múltiples fabricantes.

## Clasificación

### 🟢 Compatible

Experiencia completa.

### 🟡 Parcial

Funciona pero presenta limitaciones.

### 🔴 No compatible

El hardware o el sistema operativo impide alguna función fundamental.

---

# 16. Matriz de compatibilidad

Se debe crear una matriz como:

| Función | Pixel | Motorola | Xiaomi | OnePlus | Samsung |
|---|---:|---:|---:|---:|---:|
| Android 16 | | | | | |
| Display externo | | | | | |
| Desktop windowing | | | | | |
| Multi-window | | | | | |
| Mouse | | | | | |
| Keyboard | | | | | |
| Aplicaciones externas | | | | | |
| Redimensionamiento | | | | | |
| Multi-display | | | | | |
| Notificaciones | | | | | |
| Portapapeles | | | | | |
| File Manager | | | | | |

---

# 17. Fase 9 — Rendimiento

## Duración

**1 semana**

Medir:

- RAM.
- CPU.
- GPU.
- Temperatura.
- Batería.
- FPS.
- Latencia.
- Tiempo de lanzamiento.
- Tiempo de respuesta.
- Consumo energético.

## Objetivo

La aplicación debe consumir pocos recursos.

El teléfono debe dedicar la mayor cantidad posible de recursos a las aplicaciones del usuario.

---

# 18. Fase 10 — Seguridad

Validar:

- Permisos mínimos.
- No solicitar root.
- No almacenar información innecesaria.
- No acceder a archivos sin autorización.
- Protección de preferencias.
- Protección del portapapeles.
- Manejo seguro de intents.
- Validación de aplicaciones externas.
- No ejecutar código arbitrario.

---

# 19. Fase 11 — UX

## Duración

**1 semana**

Definir una identidad visual propia.

Elementos:

- Diseño moderno.
- Animaciones ligeras.
- Dark Mode.
- Light Mode.
- Accesibilidad.
- Escalado.
- Diferentes resoluciones.
- Soporte para 1080p.
- Soporte para 1440p.
- Soporte para 4K.

---

# 20. Hitos principales

| Hito | Resultado | Tiempo |
|---|---|---:|
| H0 | Viabilidad técnica | 3–5 días |
| H1 | Pantalla externa | 1 semana |
| H2 | Desktop Shell | 2 semanas |
| H3 | Launcher | 1 semana |
| H4 | Window Manager | 2–3 semanas |
| H5 | Mouse + Keyboard | 1 semana |
| H6 | File Manager | 1 semana |
| H7 | Integración Android | 1–2 semanas |
| H8 | Multi-display | 1 semana |
| H9 | Compatibilidad | 2 semanas |
| H10 | Optimización | 1 semana |

## Tiempo estimado

### Una persona

**10–14 semanas para MVP.**

### Dos desarrolladores

**6–9 semanas para MVP.**

### Producto maduro

**6–12 meses**, dependiendo del número de fabricantes y dispositivos soportados.

---

# 21. Nivel de dificultad

| Componente | Complejidad |
|---|---|
| UI | 🟢 Baja |
| Launcher | 🟢 Baja |
| Taskbar | 🟢 Media |
| File Manager | 🟡 Media |
| Mouse | 🟡 Media |
| Keyboard | 🟡 Media |
| External Display | 🟡 Media |
| Multi-display | 🟠 Alta |
| Window Manager | 🔴 Muy alta |
| Aplicaciones externas | 🔴 Muy alta |
| Compatibilidad OEM | 🔴 Muy alta |
| Rendimiento | 🟠 Alta |

---

# 22. Principales riesgos

## Riesgo 1 — APIs insuficientes

Una APK normal no tiene el mismo nivel de acceso que SystemUI o una aplicación privilegiada del fabricante.

### Mitigación

Validar las APIs antes de implementar el Window Manager.

---

## Riesgo 2 — Aplicaciones no redimensionables

Algunas aplicaciones pueden no comportarse correctamente en ventanas.

### Mitigación

Crear una capa de compatibilidad y clasificar aplicaciones.

---

## Riesgo 3 — Diferencias entre fabricantes

Dos teléfonos Android 16 pueden tener comportamientos diferentes.

### Mitigación

Detectar capacidades reales del dispositivo.

No depender exclusivamente de:

```text
if Samsung
if Xiaomi
if Motorola
```

Preferir:

```text
if device.supportsExternalDisplay
if device.supportsDesktopWindowing
if device.supportsMultiWindow
```

---

## Riesgo 4 — Pantalla externa no compatible

No todos los teléfonos tienen salida de vídeo por USB-C.

### Mitigación

Crear una matriz de hardware compatible.

---

## Riesgo 5 — Consumo energético

El teléfono será simultáneamente:

- CPU.
- GPU.
- servidor de aplicaciones.
- dispositivo de red.
- fuente del escritorio.

### Mitigación

Optimización de rendering, frecuencia de actualización y procesos en segundo plano.

---

# 23. Criterio de éxito del MVP

El MVP será considerado exitoso si un teléfono Android 16 compatible puede:

- [ ] Conectarse a un monitor.
- [ ] Detectar automáticamente la pantalla.
- [ ] Iniciar el Desktop Shell.
- [ ] Mostrar un escritorio.
- [ ] Mostrar aplicaciones instaladas.
- [ ] Ejecutar aplicaciones Android.
- [ ] Trabajar con mouse.
- [ ] Trabajar con teclado.
- [ ] Abrir varias aplicaciones.
- [ ] Cambiar entre aplicaciones.
- [ ] Minimizar/maximizar ventanas cuando las APIs lo permitan.
- [ ] Administrar archivos.
- [ ] Mostrar notificaciones.
- [ ] Mantener el teléfono funcional.
- [ ] No requerir PC.
- [ ] No requerir root.
- [ ] No modificar el firmware.

---

# 24. Criterio de éxito del producto final

El producto debería conseguir una experiencia como:

```text
                    ANDROID PHONE
                         │
                    USB-C / DP
                         │
                         ▼
              ┌──────────────────────┐
              │                      │
              │     DESKTOP          │
              │                      │
              │ Chrome   Files       │
              │                      │
              │ WhatsApp  YouTube    │
              │                      │
              ├──────────────────────┤
              │ Apps  Tasks  WiFi 🔋 │
              └──────────────────────┘
```

Sin:

- PC.
- Windows.
- macOS.
- Linux.
- Root.
- ROM personalizada.

---

# 25. Decisión tecnológica

La recomendación inicial es:

```text
Kotlin
   +
Android SDK 36
   +
Jetpack Compose
   +
Android WindowManager
   +
DisplayManager
   +
PackageManager
   +
Storage Access Framework
   +
Connected Displays
   +
Desktop Windowing
```

No utilizar Flutter para el núcleo del sistema.

La aplicación debe estar lo más integrada posible con las APIs nativas de Android.

---

# 26. Estrategia de desarrollo recomendada

No desarrollar primero toda la interfaz.

El orden recomendado es:

```text
          ┌─────────────────────┐
          │ 1. Viabilidad       │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 2. External Display │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 3. Third-party Apps │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 4. Window Management│
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 5. Desktop UI       │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 6. Integration      │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │ 7. Compatibility    │
          └──────────┬──────────┘
                     ▼
          ┌─────────────────────┐
          │       MVP           │
          └─────────────────────┘
```

La razón es sencilla:

**no tiene sentido invertir semanas en construir un escritorio visual si después descubrimos que una APK normal no puede proporcionar el nivel de gestión de ventanas necesario para aplicaciones de terceros.**

---

# 27. Objetivo final

El proyecto debe buscar convertirse en:

> **Una capa de escritorio universal para Android 16+, capaz de aprovechar el hardware del teléfono para proporcionar una experiencia de computación de escritorio cuando se conecta a una pantalla externa.**

La primera versión debe priorizar **viabilidad técnica y compatibilidad** antes que cantidad de funcionalidades.

El principal indicador de éxito no será que el escritorio se vea como Windows o Samsung DeX, sino que:

> **el teléfono pueda ejecutar aplicaciones Android reales en una pantalla externa, utilizando teclado y mouse, con una experiencia multitarea de escritorio, sin depender de otro computador.**