# Modelo de datos

> Borrador de trabajo. Se implementa con SQLDelight (cliente) y SQLite WAL / PostgreSQL (servidor).

## 1. Identidad y canales

### `social_accounts`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| network | TEXT | instagram, facebook, x, youtube |
| handle | TEXT | Usuario o página |
| display_name | TEXT | Nombre visible |
| status | TEXT | active, expired, disabled |
| credentials_ref | TEXT | Referencia al vault; nunca la clave |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### `channels`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| name | TEXT | Fénix News, Fénix Política, etc. |
| vertical | TEXT | news, politics, humor, reaction |
| brand_json | TEXT | Colores, logo, fuentes |
| voice_profile | TEXT | Voz y tono |
| template_set | TEXT | Plantillas |
| status | TEXT | active, paused |
| created_at | TIMESTAMP | |

### `channel_accounts`

| Campo | Tipo | Descripción |
|---|---|---|
| channel_id | TEXT | FK |
| social_account_id | TEXT | FK |
| is_default | BOOLEAN | |

## 2. Proyectos y jobs

### `projects`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| channel_id | TEXT | FK |
| title | TEXT | |
| brief | TEXT | |
| vertical | TEXT | |
| status | TEXT | draft, planning, running, review, done, failed |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### `jobs`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| type | TEXT | research, script, voice, video, publish |
| status | TEXT | queued, running, paused, done, failed, cancelled |
| step | TEXT | Etapa actual |
| input_json | TEXT | |
| output_json | TEXT | |
| attempts | INTEGER | |
| error | TEXT | |
| cost_estimate | REAL | |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### `job_events`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| job_id | TEXT | FK |
| state | TEXT | |
| message | TEXT | |
| provider | TEXT | |
| model | TEXT | |
| key_label | TEXT | Sin valor de clave |
| tokens | INTEGER | |
| latency_ms | INTEGER | |
| cost | REAL | |
| created_at | TIMESTAMP | |

### `artifacts`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| job_id | TEXT | FK |
| kind | TEXT | research, script, audio, video, hls, thumbnail, subtitle |
| path | TEXT | Ruta local o URL |
| sha256 | TEXT | |
| bytes | INTEGER | |
| mime | TEXT | |
| created_at | TIMESTAMP | |

## 3. Investigación

### `sources`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| job_id | TEXT | FK |
| original_url | TEXT | |
| canonical_url | TEXT | |
| final_url | TEXT | |
| domain | TEXT | |
| title | TEXT | |
| publisher | TEXT | |
| status | TEXT | discovered, open_attempted, opened, useful, discarded, inaccessible |
| dedup_key | TEXT | |
| upstream_source_id | TEXT | |
| evidence_note | TEXT | |
| retrieved_at | TIMESTAMP | |

### `claims`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| job_id | TEXT | FK |
| text | TEXT | |
| source_ids | TEXT | JSON array |
| confidence | TEXT | confirmed, raw, hypothesis, contested, unknown |
| contradictions | TEXT | |
| gap | TEXT | |
| created_at | TIMESTAMP | |

## 4. Guion y video

### `scenes`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| ordinal | INTEGER | |
| title | TEXT | |
| script | TEXT | |
| duration_sec | REAL | |
| shot_list | TEXT | JSON |
| status | TEXT | draft, ready, rendered |

### `timeline_items`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| scene_id | TEXT | FK |
| kind | TEXT | video, image, text, audio, transition |
| asset_id | TEXT | FK opcional |
| start_sec | REAL | |
| end_sec | REAL | |
| params_json | TEXT | |

### `assets`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| kind | TEXT | stock, generated, uploaded, music, sfx, logo |
| path | TEXT | |
| source_url | TEXT | |
| license | TEXT | |
| license_note | TEXT | |
| sha256 | TEXT | |
| metadata_json | TEXT | |

## 5. Proveedores y cuotas

### `providers`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT | PK |
| name | TEXT | |
| type | TEXT | direct, relay, aggregator, local |
| base_url | TEXT | |
| tier | TEXT | free, paid, sponsor |
| quota_type | TEXT | renewable_free, limited_free, trial, paid, sponsor |
| renewal | TEXT | hour, day, month, unknown |
| limits_json | TEXT | RPM, RPD, TPM, TPD |
| capabilities | TEXT | text, image, video, vision, audio |
| health | TEXT | ok, cooldown, auth_fail, quota_exhausted |
| last_verified | TIMESTAMP | |
| enabled | BOOLEAN | |

### `provider_keys`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| provider_id | TEXT | FK |
| label | TEXT | |
| secret_ref | TEXT | Referencia al vault |
| priority | INTEGER | |
| status | TEXT | active, cooldown, disabled, exhausted |
| cooldown_until | TIMESTAMP | |
| usage_today | INTEGER | |
| usage_month | INTEGER | |
| error_count | INTEGER | |
| last_used | TIMESTAMP | |

> Máximo 3 claves por proveedor por defecto. Configurable.

### `models`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT | PK |
| provider_id | TEXT | FK |
| name | TEXT | |
| capabilities | TEXT | |
| context | INTEGER | |
| quality_tier | TEXT | draft, standard, final |
| cost_json | TEXT | |
| enabled | BOOLEAN | |

### `usage_events`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| job_id | TEXT | FK |
| provider_id | TEXT | |
| model_id | TEXT | |
| key_id | TEXT | |
| tokens_in | INTEGER | |
| tokens_out | INTEGER | |
| latency_ms | INTEGER | |
| cost | REAL | |
| success | BOOLEAN | |
| error | TEXT | |
| created_at | TIMESTAMP | |

### `quotas`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| provider_id | TEXT | |
| key_id | TEXT | |
| period | TEXT | hour, day, month |
| limit_value | INTEGER | |
| used_value | INTEGER | |
| reset_at | TIMESTAMP | |
| source | TEXT | docs, manual, headers |

## 6. Workers

### `workers`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| name | TEXT | local, oci, modal, kaggle |
| endpoint | TEXT | |
| capabilities | TEXT | cpu, ram_gb, gpu, disk_gb, ffmpeg, remotion, tts |
| status | TEXT | online, offline, busy |
| last_heartbeat | TIMESTAMP | |

## 7. Aprobaciones y auditoría

### `approvals`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| stage | TEXT | script, video, publish |
| approved_by | TEXT | |
| notes | TEXT | |
| created_at | TIMESTAMP | |

### `audit_log`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| actor | TEXT | |
| action | TEXT | |
| entity | TEXT | |
| entity_id | TEXT | |
| detail_json | TEXT | |
| created_at | TIMESTAMP | |

## 8. Configuración

### `settings`

| Campo | Tipo | Descripción |
|---|---|---|
| key | TEXT | PK |
| value_json | TEXT | |
| updated_at | TIMESTAMP | |

Claves iniciales:

- `server.url`
- `media.root`
- `render.default_duration`
- `render.default_format`
- `voice.default`
- `budget.monthly_usd`
- `telegram.bot_ref`
- `telegram.allowed_chats`
