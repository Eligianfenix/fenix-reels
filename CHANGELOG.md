# Changelog

Todos los cambios importantes de este proyecto se documentan aquí.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y el versionado sigue [SemVer](https://semver.org/lang/es/).

## [Unreleased]

## [0.7.0] - 2026-12-11

### Added
- `POST /links/ingest`: descarga, extrae, guarda snapshot y registra el enlace.
- `GET /snapshots`.
- `GET /artifacts` y `POST /artifacts` con validación de rutas dentro de `data/`.
- `GET /artifacts/{id}/download` con `Content-Disposition`.
- `StoredSnapshot` y `StoredArtifact` serializables para la API.

### Verified
- Ingesta de example.com (título y hash).
- Registro y descarga de un `.md` (200).
- Path traversal rechazado (400).

## [0.6.0] - 2026-12-11

### Added
- Ingesta real de enlaces: descarga HTML con Ktor y extracción de título,
  descripción, medio, autor, fecha, canonical, imagen y video.
- Snapshot en disco (`data/snapshots/<hash>/`) con `page.html`, `content.md` y `meta.json`.
- Hash SHA-256 propio, sin dependencias, con vector de prueba.
- Tabla `link_snapshot` y `LinkSnapshotRepository`.
- La app procesa el enlace en segundo plano y muestra resumen, hash y accesos a HTML/texto.
- Tests de parser, entidades, SHA-256 y snapshot.

### Limitations
- No ejecuta JavaScript ni descarga video/audio todavía.

## [0.5.0] - 2026-12-11

### Added
- Persistencia de sesiones y mensajes (`chat_session`, `chat_message`).
- Persistencia de tareas con estados (`waiting_authorization`, `queued`, `done`, `failed`).
- Persistencia de artefactos con ruta en disco.
- Ajustes persistentes; el modelo elegido sobrevive al reinicio.
- Historial y Cola de tareas leen de SQLite.
- Token opcional del servidor (`FENIX_SERVER_TOKEN`).
- CI de GitHub Actions: tests y compilación.
- Documento `PERSISTENCE.md`.

### Verified
- Tests de repositorios: sesiones, tareas, artefactos y ajustes.

## [0.4.0] - 2026-12-10

### Added
- Menú `+` con Fotos, Cámara, Archivos y Audio.
- Modos de creación: guión, plan, build, imágenes, video, música, canvas, deep research y tarea.
- Autorización explícita antes de crear; el chat normal no envía trabajo al servidor.
- Selector de modelo sobre la caja de chat con prioridad en el router.
- Skills por intención detectada, además de `@`.
- Fichas técnicas de categoría (guía de razonamiento, checklist, fuentes) y selección múltiple.
- Artefactos de documento reales en `data/artifacts/` con Ver, Descargar y Compartir.
- Panel de uso arriba a la derecha: servidores con interruptor y APIs con agregar proveedor, cambiar clave y probar conexión.
- Seeds `models.json` e `infra.json`.
- Documentos `SKILLS.md`, `MODELS.md` y `ARTIFACTS.md`.

### Changed
- La barra lateral ya no incluye el Panel de uso; quedan Historial, Cola de tareas y Ajustes.
- El menú `+` ya no mezcla categorías: las categorías se eligen con `@`.
- El selector de modelo reemplaza al comportamiento implícito del router.

## [0.3.0] - 2026-12-10

### Added
- Chat-first: `@` con sugerencias inline que no bloquean la escritura.
- Comandos `@crear_categoria`, `@investigar`, `@analizar_enlace`, `@generar_video`, `@replicar`, `@contradecir`, `@analizar`, `@reaccionar`.
- Menú `+` con categorías, comandos, adjuntos, ajustes y panel de uso.
- Adjuntos de imágenes, videos, audios, `.md`, `.docx`, `.pdf` y `.html`.
- Enlaces compartidos directamente en el chat, con modo y categoría.
- Intención y plan con duración, plataforma, enlace, modo y comandos.
- Barra lateral: Historial, Tareas (en proceso/terminadas/fallidas), Ajustes y Panel de uso.
- Panel de uso: esqueleto de Oracle, Modal, Kaggle, APIs y workers.
- Documentación `CHAT_UX.md` y `USAGE_MONITOR.md`.
- Roadmap actualizado con chat-first, adjuntos y monitoreo de infraestructura.

### Changed
- La duración de categoría es opcional y se puede fijar en el pedido (`45 segundos`, `2 minutos`).
- El alias `@categoria` se genera solo; el usuario no completa “slug”.
- El botón “Nueva categoría” y el botón “Enlace” salieron de la barra superior.

### Fixed
- Escribir `@` ya no bloquea el campo de texto.
- La categoría mencionada con `@` tiene prioridad sobre la activa.

## [0.2.2] - 2026-12-10

### Added
- Repositorios SQLDelight: categorías, enlaces y cola de render.
- Persistencia compartida entre app y servidor en `data/fenix-reels.db`.
- La app lee y escribe categorías persistidas.
- El servidor siembra la base si está vacía.

### Verified
- Crear una categoría, reiniciar el servidor y seguir viéndola.
- `PATCH` parcial y `DELETE` lógico.
- Tests de core, router y base de datos.

## [0.2.1] - 2026-12-10

### Added
- Chat con selector de categoría colapsable.
- Mención `@categoría` en el chat.
- Alta de categoría desde el chat.
- Diálogo de enlace con todas las categorías.
- Tests de slug/semilla, router y base de datos.
- Revisión técnica documentada en `docs/engineering/REVIEW_2026-12-10.md`.

### Fixed
- Categorías iniciales movidas a datos (`data/seed/categories.json`).
- Slugs con acentos normalizados.
- `POST /categories` con DTO de creación.
- `PATCH /categories` con actualización parcial.
- Validación de duplicados y slugs vacíos.
- Borrado lógico de categorías.
- Thread safety del servidor.
- WAL, foreign keys y busy timeout en SQLite.
- Warnings de Compose Desktop.
- Timeouts de Ktor.

## [0.2.0] - 2026-12-10

### Added
- Fundación Gradle/KMP con wrapper 9.7.1.
- `shared:core`, `shared:security`, `shared:network`, `shared:media`, `shared:skills`, `shared:router`.
- `shared:database` con SQLDelight: categorías, cola de render y enlaces.
- `desktop:app` con pantalla de categorías y envío de enlaces.
- `desktop:server` con `/health` y `/categories`.
- `desktop:worker` con loop de cola.
- `docs/engineering/BUILD.md`.
- Semilla de categorías en `data/seed/categories.json` (datos, no código).
- Servidor verificado con `/health` y `/categories`.

### Verified
- Compilan `shared:core`, `security`, `network`, `media`, `skills`, `router`, `database`, `desktop:app`, `desktop:server` y `desktop:worker`.

## [0.1.3] - 2026-12-10

### Added
- Ingesta de enlaces y contenido de terceros.
- Modos `replicar`, `contradecir`, `analizar`, `reaccionar` y `guardar`.
- Snapshot, hash, transcripción y análisis de fuente.
- Categorías dinámicas creables desde la app.
- Perfil de categoría con formato, duración, voz, plantilla, prompt, CTA y hashtags.
- CRUD de categorías, duplicado, orden y archivo.
- Sincronización offline de categorías.

### Changed
- `MASTER_PLAN.md`, `MILESTONES.md`, `DATA_MODEL.md`, `CHANNELS.md`, `LINK_INGESTION.md` y `AGENTS.md` actualizados.

## [0.1.2] - 2026-12-10

### Added
- Informe de skills de video vertical.
- Informe de noticias y humor.
- Informe de reacción split-screen.
- Informe de arquitectura KMP Linux/Android.
- Análisis de los seis informes en `2026-12-10_ANALISIS.md`.
- Árbol KMP de 11 módulos + build-logic.
- `render_queue`, sequences, tracks y clips en el modelo de datos.
- Recomendación de skills: ffmpeg-skill + video-use + HyperFrames/herk-edit-kit.
- Pipeline de reacción con WhisperX y OpenTimelineIO.
- Duraciones y plantillas de noticias/humor.
- CI `ci-verify.yml` y `release-linux-android.yml`.

### Changed
- `SKILLS.md`, `VIDEO_PIPELINE.md`, `ANDROID.md`, `DESKTOP.md`, `DATA_MODEL.md`, `TESTING.md` y `MASTER_PLAN.md` actualizados.

## [0.1.1] - 2026-12-10

### Added
- Informe de router/orquestador multimodal (Gemini Deep Research).
- Informe de motor de deep research (Gemini Deep Research).
- Análisis de ambos informes en `docs/deep-research/reports/2026-12-10_ANALISIS.md`.
- Esquema extendido: capacidades, despliegues, claves, checkpoints, usage ledger, artefactos y clusters.
- Sección de aportes en `PROVIDER_ROUTER.md` y `RESEARCH_ENGINE.md`.

### Changed
- El Hito 2 se ejecuta Python-first para el motor de investigación.
- El backend local usa SQLite WAL; PostgreSQL/Redis/Temporal quedan para servidor.

## [0.1.0] - 2026-12-10

### Added
- Estructura inicial del repositorio.
- Plan maestro, hitos, riesgos y costos.
- Documentación de arquitectura, datos, router, investigación, video, medios, seguridad, desktop y Android.
- ADRs iniciales.
- Carpeta y prompts para Gemini Deep Research.
- Política de versionado y releases.
- Fundación documental del proyecto Fénix Reels.
- Definición de stack: Kotlin Multiplatform + Compose Multiplatform.
- Definición de arquitectura: Linux desktop + Android + worker remoto + media server HLS.
- Definición de router/orquestador con hasta 3 claves por proveedor.
- Definición de los cuatro frentes de contenido.
