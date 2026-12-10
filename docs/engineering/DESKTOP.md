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

## 7. Pendientes

- Definir diseño visual.
- Definir navegación.
- Implementar modo headless.
- Implementar instalador.
