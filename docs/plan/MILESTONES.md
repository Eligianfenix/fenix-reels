# Hitos y entregables

> No hay MVP desechable. Cada hito es producción real, con interfaces definitivas y sin rehacer.

## Hito 0 — Fundaciones (2–3 semanas)

### Objetivo

Tener la base definitiva del proyecto: repo, app KMP, núcleo, vault, cola, media server, bot y CI.

### Entregables

- Repo `fenix-reels` con estructura KMP.
- `shared:core`, `shared:network`, `shared:database`, `shared:security`, `shared:media`, `shared:skills`, `shared:router`.
- Modelos de datos iniciales: canales, categorías, proyectos, jobs, proveedores, claves, assets.
- Esquema `categories` + seed de datos + repositorio.
- Vault Linux (libsecret) y Android (Keystore).
- Cola SQLite WAL + worker local.
- Media server mínimo con HLS.
- Bot nuevo de Telegram y notificación de prueba.
- CI mínimo.
- Documentación: arquitectura, datos, proveedores, medios, seguridad.

### Criterio de aceptación

- La app Linux crea un job, genera un video de prueba con FFmpeg, lo publica en HLS y se reproduce en Android.
- No hay secretos en el repo.
- No hay modelos hardcodeados.
- El job se reanuda desde checkpoint.

## Hito 1 — Router y orquestador (3–4 semanas)

### Objetivo

Que el sistema entienda un pedido en lenguaje natural y elija proveedores, modelos y claves.

### Entregables

- Orquestador de intención con LLM nativa/free.
- Plan JSON visible en la app.
- Registro de proveedores: directo, relay, agregador, local.
- Tipos de cuota: `renewable_free`, `limited_free`, `trial`, `paid`, `sponsor`.
- Hasta 3 claves por proveedor.
- Salud, cuota, cooldown, rotación.
- Fallback y reactivación.
- Dashboard de uso.
- CRUD de categorías desde la app.
- Sincronización offline de categorías.
- Perfil de categoría: formato, duración por defecto, voz, plantilla, prompt, CTA y hashtags.
- Chat-first UX: `@` no modal, comandos `@`, menú `+`.
- Adjuntos de imágenes, videos, audios, `.md`, `.docx`, `.pdf` y `.html`.
- Barra lateral: Historial, Cola de tareas y Ajustes.
- Panel de uso como acceso rápido arriba a la derecha.
- Menú `+` con Fotos, Cámara, Archivos, Audio y modos de creación.
- Modos: crear guión, plan, build, imágenes, video, música, canvas, deep research y tarea.
- Autorización explícita para crear; chat normal sin envío al servidor.
- Selector de modelo con prioridad en el router.
- Skills por intención, no solo por `@`.
- Fichas técnicas de categoría y selección múltiple.
- Artefactos visibles, descargables y compartibles desde el chat.
- Panel de uso: servidores con interruptor, APIs con alta de proveedor, cambio de clave y prueba de conexión.
- Duración configurable en el pedido.
- Alias de categoría sin exponer “slug”.

### Criterio de aceptación

- “@economia usá el enlace X y generá un video de 45 s para Instagram con intención de contradecir” produce un plan con duración, plataforma, enlace, modo y pasos.
- Escribir `@` no bloquea el campo de texto.
- “Hacé un video de noticias sobre X” sin modo pide autorización; con modo elegido produce un plan y elige proveedores.
- El menú `+` muestra medios y modos como en la referencia.
- Elegir un modelo lo pone primero en el router.
- Si una clave falla, rota a otra.
- Si un proveedor falla, cambia de proveedor.
- Si todo falla, pausa y notifica.
- No hay modelos hardcodeados.

## Hito 2 — Investigación (3–4 semanas)

### Objetivo

Investigar con fuentes, ledger y claims.

### Entregables

- Planificador y subpreguntas.
- Búsqueda y crawl.
- Ledger persistente.
- Deduplicación y corroboración.
- Claims y contradicciones.
- Informe MD/PDF/JSON/CSV.
- Benchmark.
- Integración de informes de Gemini Deep Research.

### Criterio de aceptación

- Una investigación produce un informe con ledger y claims.
- Las afirmaciones tienen fuentes.
- Se detectan vacíos y contradicciones.
- El informe se exporta en al menos dos formatos.

## Hito 3 — Noticias y humor (4–5 semanas)

### Objetivo

Producir dos verticales de punta a punta.

### Entregables

- Plantillas de noticias.
- Plantillas de humor.
- Guion, storyboard, assets.
- Voz, subtítulos, timing.
- Render 60–90 s.
- QA.

### Criterio de aceptación

- Un tema de noticias produce un video de 60–90 s.
- Una premisa de humor produce un video con timing y subtítulos.
- QA pasa sin errores críticos.

## Hito 4 — Video avanzado (4–6 semanas)

### Objetivo

Elevar la calidad y la duración.

### Entregables

- Remotion.
- FFmpeg.
- video-use.
- video-shotcraft.
- Transiciones, audio, color.
- HLS y miniaturas.
- Revisión y aprobación.

### Criterio de aceptación

- Video 60–180 s, 1080p.
- Subtítulos sincronizados.
- Loudness −14 LUFS.
- Sin frames negros ni assets faltantes.
- Revisión humana en la app.

## Hito 5 — Política y reacción (4–6 semanas)

### Objetivo

Completar los cuatro frentes.

### Entregables

- Perfil político.
- Clips y quotes.
- Split-screen.
- Transcripción.
- Cámara/voz.
- Sincronización.
- Plantillas de reacción.

### Criterio de aceptación

- Un video político se produce con el tono del canal.
- Un video de reacción se produce con split-screen y subtítulos.
- La sincronización audio/video es correcta.

## Hito 6 — Android (4–6 semanas)

### Objetivo

App Android completa.

### Entregables

- UI Compose.
- Reproductor HLS.
- Descargas WorkManager.
- Notificaciones.
- Keystore.
- Conexión al servidor.
- Pruebas en Moto G77.

### Criterio de aceptación

- La app se conecta al servidor.
- Reproduce HLS.
- Descarga en segundo plano.
- Guarda claves con Keystore.
- Funciona en 8 GB de RAM.

## Hito 7 — Workers remotos y automatización (3–4 semanas)

### Objetivo

Operar con mínima intervención.

### Entregables

- Worker OCI/Modal/Kaggle.
- Registro y heartbeat.
- Cola remota.
- Backups.
- Healthchecks.
- Alertas.
- CI/CD.
- Runbook.
- Colectores de uso: Oracle, Modal, Kaggle, APIs y workers.
- Alertas de cuota y riesgo de reclamo.
- Prueba real de claves y persistencia segura de secretos.
- Encendido y apagado real de servidores desde el panel.

### Criterio de aceptación

- El sistema corre 7 días sin intervención.
- El Panel de uso muestra cuotas y alertas de Oracle/Modal/Kaggle/APIs.
- Si un worker falla, el job se reanuda.
- Hay alertas y backups.

## Hito 8 — Productización (3–4 semanas)

### Objetivo

Preparar el producto para terceros.

### Entregables

- Onboarding.
- Roles.
- Branding.
- Multi-canal.
- Multi-cliente.
- Documentación.
- Licencia/activación opcional.

### Criterio de aceptación

- Un usuario nuevo configura sus claves y produce un video.
- Un cliente puede tener su canal.
- La configuración se exporta/importa.
