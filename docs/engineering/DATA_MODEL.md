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

## 4.1 Categorías dinámicas

### `categories`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| slug | TEXT | Único |
| name | TEXT | |
| description | TEXT | |
| kind | TEXT | editorial, format, topic, tag |
| parent_id | TEXT | Opcional |
| channel_id | TEXT | Opcional |
| color | TEXT | |
| icon | TEXT | |
| sort_order | INTEGER | |
| profile_json | TEXT | Perfil de producción |
| active | BOOLEAN | |
| version | INTEGER | Concurrencia optimista |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### Relaciones

- `projects.category_id`
- `link_intakes.category_id`
- `assets.category_ids` (JSON)
- `channels.category_ids` (JSON, opcional)

Las categorías se crean y editan desde la app. No se hardcodean en el código.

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

## 9. Extensiones adoptadas de los informes Deep Research

Los informes proponen un esquema más completo. Se adopta el modelo; la implementación local puede usar SQLite y migrar a PostgreSQL en el servidor.

### 9.1 Capacidades

`capabilities`

- `capability_id`
- `modality`
- `unit_type`
- `requires_json`
- `requires_streaming`
- `min_context_tokens`
- `updated_at`

### 9.2 Proveedores y despliegues

`providers`

- `provider_id`
- `display_name`
- `provider_kind`: direct, self_hosted, relay
- `base_url`
- `trust_tier`: trusted, monitored, unverified, quarantined
- `zdr_supported`
- `is_enabled`

`provider_deployments`

- `deployment_id`
- `provider_id`
- `capability_id`
- `upstream_alias`
- `status`: active, degraded, model_gone
- `max_context_tokens`
- `supports_json_mode`
- `quality_score`
- `cost_per_1k_in_usd`
- `cost_per_1k_out_usd`
- `cost_per_media_unit`
- `last_verified_at`

### 9.3 Claves

`provider_api_keys`

- `key_id`
- `provider_id`
- `slot_index` 1–3
- `priority` 1–3
- `rotation_mode`: priority_failover, weighted_rr
- `quota_type`: renewable_free, limited_free, trial, paid, sponsor
- `status`: active, cooldown, probing, exhausted_terminal, revoked
- `secret_ref`
- `rpm_limit`, `tpm_limit`
- `quota_total_units`, `quota_used_units`
- `monthly_budget_usd`, `monthly_spend_usd`
- `reset_window_sec`, `next_reset_at`
- `cooldown_until`
- `probe_attempts`
- `expires_at`

`key_deployment_blocks`

- `key_id`
- `deployment_id`
- `reason_class`
- `blocked_at`

### 9.4 Workflows y checkpoints

`workflow_jobs`

- `job_id`
- `user_id`
- `plan_json`
- `status`: running, paused_quota, paused_error, completed, failed
- `total_budget_usd`
- `spent_usd`
- `created_at`
- `updated_at`

`workflow_checkpoints`

- `checkpoint_id`
- `job_id`
- `node_id`
- `idempotency_key`
- `capability_id`
- `node_state`: pending, running, paused_waiting_quota, completed, failed_terminal
- `attempt_count`
- `artifact_uris`
- `affinity_provider`
- `wake_up_after`
- `pause_reason`
- `last_error_class`
- `updated_at`

### 9.5 Uso y auditoría

`usage_ledger`

- `usage_id`
- `trace_id`
- `job_id`
- `node_id`
- `provider_id`
- `deployment_id`
- `key_id`
- `quota_type_used`
- `requested_alias`
- `reported_model_id`
- `est_input_units`
- `billed_input_units`
- `billed_output_units`
- `ttft_ms`
- `total_latency_ms`
- `cost_est_usd`
- `cost_billed_usd`
- `http_status`
- `finish_reason`
- `failure_class`
- `created_at`

`relay_audit_samples`

- `sample_id`
- `deployment_id`
- `suite_version`
- `sample_size`
- `risk_diff_abs`
- `q_value`
- `verdict`: consistent, suspected, confirmed_inconsistent
- `echo_injection_pass`
- `evaluated_at`

### 9.6 Artefactos y clusters

`artifacts`

- `artifact_id`
- `job_id`
- `artifact_type`: raw_html, clean_md, pdf, chart_png, final_report, eval_trace
- `content_sha256`
- `storage_uri`
- `byte_size`
- `mime_type`
- `extractor_meta`
- `created_at`

`sources` (extendido)

- `source_id`
- `job_id`
- `canonical_cluster_id`
- `is_cluster_representative`
- `raw_url`
- `canonical_url`
- `domain`
- `authority_tier`
- `minhash_sig`
- `simhash_64`
- `raw_artifact_id`
- `clean_artifact_id`
- `http_status`
- `fetch_method`
- `published_at`
- `fetched_at`

`claims` (extendido)

- `claim_id`
- `job_id`
- `subquestion_id`
- `atomic_text`
- `subject_entity`
- `claim_type`
- `verification_status`
- `confidence_score`
- `independent_cluster_count`
- `supporting_evidence`
- `contradicting_evidence`
- `contradiction_group_id`
- `verifier_model`
- `created_at`

## 10. Cola de render y timeline (KMP)

El informe `2026-12-10_kmp-arquitectura.md` recomienda una cola local en SQLDelight y un modelo de timeline por secuencias, pistas y clips. Se adopta una versión compatible con el modelo actual.

### `render_queue`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| job_id | TEXT | FK |
| skill_id | TEXT | Skill que ejecuta |
| payload_json | TEXT | Entrada serializada |
| status | TEXT | queued, running, done, failed, paused |
| priority | INTEGER | |
| attempts | INTEGER | |
| lease_until | TIMESTAMP | Reserva para worker |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### `sequences`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| project_id | TEXT | FK |
| name | TEXT | |
| format | TEXT | 9:16, 1:1, 16:9 |
| fps | INTEGER | |
| duration_sec | REAL | |

### `tracks`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| sequence_id | TEXT | FK |
| kind | TEXT | video, audio, captions, overlays |
| ordinal | INTEGER | |

### `clips`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| track_id | TEXT | FK |
| asset_id | TEXT | FK |
| start_sec | REAL | |
| end_sec | REAL | |
| source_in_sec | REAL | |
| source_out_sec | REAL | |
| params_json | TEXT | |

### `export_profiles`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT | PK |
| name | TEXT | |
| width | INTEGER | |
| height | INTEGER | |
| fps | INTEGER | |
| video_codec | TEXT | |
| audio_codec | TEXT | |
| loudness_lufs | REAL | |
| format | TEXT | mp4, hls |

## 11. Portabilidad

- SQLite WAL para desktop y pruebas.
- PostgreSQL para servidor.
- Redis para cuotas y cola de reactivación.
- S3/MinIO para artefactos si el volumen lo justifica.
- Las claves primarias y campos se mantienen compatibles.
