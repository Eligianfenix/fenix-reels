# App Android

## 1. Objetivo

Cliente de control, revisión y reproducción para el Moto G77. También puede ejecutar tareas livianas.

## 2. Dispositivo objetivo

- Motorola Moto G77 5G.
- 8 GB RAM reales.
- 16 GB RAM boost (memoria virtual; no se usa como real).
- Almacenamiento suficiente para caché y descargas.
- zram opcional; no es requisito.

## 3. Pantallas

| Pantalla | Uso |
|---|---|
| Inicio | Canales, proyectos, jobs |
| Proyecto | Brief, estado, timeline |
| Investigación | Fuentes y claims |
| Revisión | Video, aprobar/rechazar |
| Reproductor | HLS/M3U/MP4 |
| Descargas | Cola, estado, espacio |
| Proveedores | Claves, cuotas, salud |
| Ajustes | Servidor, voz, formato, backups |

## 4. Componentes

- Compose.
- Media3/ExoPlayer.
- WorkManager.
- Room/SQLDelight.
- Ktor.
- Keystore.
- Notificaciones.

## 5. Flujo

1. La app se conecta al servidor.
2. Lista proyectos/jobs.
3. Permite revisar y aprobar.
4. Reproduce HLS.
5. Descarga en segundo plano.
6. Guarda claves con Keystore.
7. Envía comandos al servidor.

## 6. Límites

- No render pesado.
- No Remotion/Chromium.
- No investigación profunda local.
- No almacenamiento masivo.

## 7. Pruebas

- Moto G77 real.
- 8 GB RAM.
- Red lenta.
- Rotación.
- Segundo plano.
- Keystore.

## 8. Pendientes

- Definir diseño.
- Implementar reproductor.
- Implementar descargas.
- Implementar Keystore.
- Implementar conexión.
