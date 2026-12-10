# App Desktop (Linux)

## 1. Objetivo

Ser el centro de control y, opcionalmente, el servidor local. Debe permitir crear, investigar, editar, renderizar y entregar contenido.

## 2. Pantallas

| Pantalla | Uso |
|---|---|
| Dashboard | Estado, jobs, alertas, cuotas |
| Canales | Marcas, líneas editoriales, cuentas |
| Proyectos | Lista, estado, filtros |
| Nuevo proyecto | Brief, vertical, formato, duración |
| Investigación | Preguntas, fuentes, ledger, claims |
| Guion | Bloques, escenas, textos |
| Storyboard | Escenas, shots, assets |
| Timeline | Cortes, audio, subtítulos, transiciones |
| Render | Cola, progreso, logs, preview |
| Reproductor | HLS, MP4, revisión |
| Proveedores | Proveedores, claves, cuotas, salud |
| Skills | Instaladas, estado, requisitos |
| Ajustes | Servidor, almacenamiento, backups |
| Auditoría | Jobs, uso, errores, aprobaciones |

## 3. Modos

### GUI

- Uso normal.
- Debug.
- Revisión.

### Headless

- Servidor.
- Worker.
- Media server.
- Bot.

## 4. Build

- Gradle.
- Compose Desktop.
- JDK 17+.
- AppImage/deb.

## 5. Requisitos

- Linux Debian/Ubuntu.
- 4 GB RAM para pruebas.
- 8 GB+ recomendado para render local.
- FFmpeg.
- Node 22+ para Remotion.

## 6. Pruebas

- UI tests.
- Integración con servidor.
- HLS.
- Jobs.
- Vault.

## 7. Aportes del informe KMP (2026-12-10)

- Tres procesos:
  - `desktop:app` UI y visor.
  - `desktop:server` Ktor + Unix socket.
  - `desktop:worker` cola y render.
- `desktop:app` y `desktop:worker` se comunican con `desktop:server` por socket Unix (Ktor CIO), sin abrir TCP en loopback.
- `desktop:server` expone HTTP/2 y WebSocket a Android.
- SQLDelight con `foreign_keys=ON`, `journal_mode=WAL`, `busy_timeout=5000`.
- `render_queue` en la base local.
- `shared:media`:
  - Android: Media3.
  - Linux: libmpv sobre Skia.
  - Evitar `SwingPanel`.
- JBR 25+ para Wayland nativo; X11 como respaldo.
- `build-logic` con plugins de convención.
- `Navigation 3` + `adaptive-navigation3`.
- Empaquetado: AppImage/deb con `jpackage`.

## 8. Pendientes

- Definir diseño visual.
- Definir navegación.
- Implementar modo headless.
- Implementar instalador.
- Probar libmpv/Skia.
- Probar Wayland.
- Crear `build-logic`.
