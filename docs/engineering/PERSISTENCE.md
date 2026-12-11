# Persistencia

## 1. Base

SQLDelight sobre SQLite, archivo compartido `data/fenix-reels.db`.

PRAGMAs en `JvmDatabaseFactory`:

- `journal_mode = WAL`
- `foreign_keys = ON`
- `busy_timeout = 5000`

## 2. Tablas

### Categorías

`category` con `profile_json` (ficha técnica incluida).

### Enlaces

`link_intake`.

### Cola de render

`render_queue`.

### Sesiones

- `chat_session(id, title, created_at, updated_at)`
- `chat_message(id, session_id, role, body, category_name, plan_json, attachments_json, artifacts_json, pending_request, created_at)`

Los adjuntos y artefactos se guardan como JSON embebido en el mensaje; el plan como JSON completo.

### Tareas

`task(id, session_id, request, intent, mode, status, steps_json, error, created_at, updated_at)`

Estados usados por la app:

- `waiting_authorization`
- `queued`
- `done`
- `failed`

### Artefactos

`artifact(id, task_id, session_id, kind, name, path, mime, created_at)`

El archivo vive en disco (`data/artifacts/`); la base guarda la ruta.

### Snapshots de enlaces

`link_snapshot(id, intake_id, url, final_url, title, author, published_at, site_name, hash, html_path, text_path, video_path, audio_path, created_at)`

El HTML, el texto y los metadatos viven en `data/snapshots/<hash>/`.

### Ajustes

`setting(setting_key, setting_value, updated_at)`

Ejemplo: `chat.model = deepseek-v4-flash`.

## 3. Repositorios

- `CategoryRepository`
- `LinkRepository`
- `RenderQueueRepository`
- `SessionRepository`
- `TaskRepository`
- `ArtifactRepository`
- `LinkSnapshotRepository`
- `SettingsRepository`

## 4. Flujo

1. Al enviar un mensaje, se crea la sesión si no existe y se guardan los mensajes.
2. Si el plan requiere autorización, la tarea queda en `waiting_authorization`.
3. Al autorizar, la tarea pasa a `queued`.
4. Si no hay pasos pendientes, queda `done`.
5. El artefacto se registra con su ruta.
6. El historial y la cola leen de la base; sobreviven al reinicio.

## 5. Tests

`shared/database/src/jvmTest`:

- Esquema y lectura de categorías.
- Sesiones y mensajes.
- Tareas por estado.
- Artefactos.
- Ajustes.

## 6. Pendiente

- Ejecución real de tareas (Hito 1).
- Sincronización app/servidor de sesiones y tareas (Hito 1).
- Artefactos servidos por HTTP (Hito 2).
- Migraciones versionadas (cuando el esquema deje de ser inicial).
