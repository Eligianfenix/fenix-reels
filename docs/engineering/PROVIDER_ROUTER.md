# Router y orquestador de proveedores

## 1. Objetivo

Que el sistema reciba un pedido en lenguaje natural, entienda la intención, arme un plan de trabajo y ejecute cada paso con el mejor proveedor/modelo/clave disponible, respetando cuotas, salud, costo y configuración del usuario.

## 2. Dos capas

### 2.1 Orquestador de intención

Responsabilidades:

- Interpretar el pedido.
- Detectar la línea editorial: noticias, política, humor, reacción.
- Detectar formato y duración.
- Armar un plan JSON con pasos y skills.
- Detectar datos faltantes y pedir aclaración.
- Mostrar el plan al usuario antes de ejecutar.

Modelo:

- LLM nativa/local en Android o desktop si está disponible.
- LLM free rápida como respaldo.
- Si no hay modelo, usar un planificador determinista por reglas.

Salida esperada:

```json
{
  "vertical": "news",
  "title": "Aumento de tarifas en San Juan",
  "duration_sec": 90,
  "format": "9:16",
  "steps": [
    {"id": "research", "skill": "research", "required": ["text"]},
    {"id": "script", "skill": "script", "required": ["text"]},
    {"id": "voice", "skill": "tts", "required": ["audio"]},
    {"id": "assets", "skill": "assets", "required": ["image", "video"]},
    {"id": "render", "skill": "video_render", "required": ["video"]}
  ],
  "clarifications": []
}
```

### 2.2 Router de ejecución

Responsabilidades:

- Para cada paso, elegir modelo/proveedor/clave.
- Verificar capacidad, cuota, salud, costo y preferencia.
- Ejecutar con timeout.
- Registrar uso.
- Si falla, rotar.
- Guardar checkpoint.
- Reanudar.

## 3. Tipos de proveedor

| Tipo | Descripción | Ejemplo |
|---|---|---|
| `direct` | Proveedor con modelos propios | Gemini, Groq |
| `relay` | No tiene modelos propios; usa otros | Numes, Crawle, relays |
| `aggregator` | Catálogo de varios proveedores | OpenRouter |
| `local` | Modelo local | Ollama, SLM on-device |

Los relays se aceptan. Se marcan y se monitorean. No se asume la identidad del modelo subyacente.

## 4. Tipos de cuota

| Tipo | Descripción | Entra al pool |
|---|---|---|
| `renewable_free` | Cuota gratuita renovable conocida (diaria/mensual) | Sí |
| `limited_free` | Gratis por tiempo desconocido (Numes, Crawle, etc.) | Sí, con monitoreo |
| `trial` | Créditos de una sola vez que se agotan rápido | No por defecto |
| `paid` | Pago | No por defecto |
| `sponsor` | Clave de sponsor | Opcional |

### Reglas

- `renewable_free` y `limited_free` son los únicos que entran al pool de producción.
- `limited_free` se usa mientras esté saludable; se registra `last_verified` y se monitorea.
- `trial` se puede cargar, pero queda desactivado.
- `paid` se puede cargar, pero queda desactivado hasta que el usuario lo habilite.
- `sponsor` se puede cargar y usar si el usuario lo autoriza.
- El router aprende de `429`, `Retry-After`, `x-ratelimit-*`.
- Si una cuota se agota, rota.
- Si todas se agotan, pausa y notifica.

## 5. Claves

- Hasta 3 claves por proveedor por defecto.
- Cada clave tiene prioridad, estado, cooldown, uso diario/mensual y errores.
- Rotación por salud y cuota.
- Cifradas con Keystore/libsecret/vault.
- Nunca se loguea el valor.
- El usuario puede agregar, etiquetar, desactivar y priorizar.

### Algoritmo de selección de clave

1. Filtrar claves activas del proveedor.
2. Descartar claves en cooldown o agotadas.
3. Ordenar por prioridad, luego por menor uso, luego por menor error.
4. Elegir la primera.
5. Si falla, marcarla y pasar a la siguiente.
6. Si todas fallan, pasar a otro proveedor.

## 6. Selección de modelo/proveedor

### Criterios

1. Capacidad requerida (texto, imagen, video, visión, audio).
2. Calidad: `draft`, `standard`, `final`.
3. Cuota disponible.
4. Salud.
5. Costo (si es paid, solo si está habilitado).
6. Preferencia del usuario.
7. Latencia.

### Puntuación sugerida

```
score = capacidad_ok * 100
      + calidad_ok * 40
      + cuota_disponible * 30
      + salud_ok * 20
      + preferencia * 10
      - costo_normalizado * 5
      - latencia_normalizada * 3
```

La fórmula es orientativa. Se implementa con pesos configurables.

## 7. Registro real de uso

Cada llamada registra:

- job_id
- provider_id
- model_id
- key_id
- tokens_in/out
- latency_ms
- cost
- success
- error
- timestamp

El dashboard muestra:

- Uso por proveedor.
- Uso por clave.
- Cuota restante.
- Errores.
- Latencia.
- Costo.

## 8. Fallback y reactivación

### Etapas

Cada job tiene etapas con checkpoint:

- research
- script
- voice
- assets
- render
- qa
- publish

### Si falla una llamada

1. Reintentar con la misma clave una vez si es error transitorio.
2. Rotar a otra clave del mismo proveedor.
3. Rotar a otro modelo del mismo proveedor.
4. Rotar a otro proveedor.
5. Si todo falla, pausar el job y notificar.

### Si falla el worker

1. Detectar heartbeat perdido.
2. Reencolar el job.
3. Reanudar desde el último checkpoint.
4. No duplicar artefactos.

## 9. Sin hardcodeo

- No se incluyen nombres de modelos en el código.
- El catálogo se descubre con `/v1/models` o configuración.
- La app selecciona por capacidad.
- El usuario puede fijar un modelo, pero no es obligatorio.
- Si un modelo desaparece, el router sigue funcionando.

## 10. Relays

- Se aceptan.
- Se marcan como `relay`.
- Se registra `base_url` y `models` descubiertos.
- Se mide salud y latencia.
- Se usan para borrador, fallback o tareas no críticas.
- Para piezas finales, el usuario puede exigir proveedores directos.

## 11. Pagos y sponsors

- `paid` desactivado por defecto.
- Presupuesto por proveedor/mes.
- El router nunca usa paid sin autorización.
- `sponsor` se carga como clave; se mide uso y costo.
- Si un sponsor se agota, se notifica.

## 12. Seguridad

- Las claves no se loguean.
- Las claves no se envían al cliente.
- El servidor valida permisos por job.
- El worker recibe solo lo necesario.
- Los relays no reciben más datos de los necesarios.
- Los datos sensibles pueden excluirse de proveedores free.

## 13. Aportes del informe de orquestador (2026-12-10)

El informe `2026-12-10_orquestador-multimodal.md` propone y confirma:

### 13.1 Planificación en DAG

La primera capa no devuelve una lista de pasos, sino un **grafo acíclico dirigido** (DAG) en JSON. Cada nodo declara:

- `capability_id` (ej. `video_gen.clip_720p`).
- modalidad (texto, visión, imagen, audio, video).
- perfil de calidad (`draft`, `standard`, `broadcast`).
- techo de costo (`max_cost_usd`).
- si permite relays.

Esto permite ejecutar ramas en paralelo y reanudar por nodo.

### 13.2 Catálogo de capacidades

No se enruta por nombre de modelo, sino por capacidad. El registro tiene:

- `capabilities`.
- `providers`.
- `provider_deployments`.
- `provider_api_keys`.
- `key_deployment_blocks`.
- `workflow_jobs`.
- `workflow_checkpoints`.
- `usage_ledger`.
- `relay_audit_samples`.

La implementación local puede usar SQLite; el servidor puede migrar a PostgreSQL/Redis.

### 13.3 Selección en dos niveles

1. Elegir `(provider, deployment)` por capacidad, calidad, salud y costo.
2. Elegir una de las 3 claves por prioridad, cuota y cooldown.

Filtro duro antes de puntuar:

- `model_gone`.
- `quarantined`.
- bloqueo clave-despliegue.
- contexto insuficiente.
- costo mayor al techo del nodo o al presupuesto del job.

Puntuación:

```
S = w_q*calidad + w_h*salud + w_u*cuota + w_c*costo + w_p*tier + jitter
```

### 13.4 Checkpoints idempotentes

Cada nodo tiene:

- `idempotency_key`.
- `node_state`: pending, running, paused_waiting_quota, completed, failed_terminal.
- `artifact_uris`.
- `affinity_provider`.
- `wake_up_after`.

Si el worker cae, se reanuda sin repetir llamadas ya completadas.

### 13.5 Registro de uso

`usage_ledger` registra:

- `trace_id`, `job_id`, `node_id`.
- proveedor, deployment, clave.
- `requested_alias` y `reported_model_id` (para detectar relays que mienten).
- tokens de entrada/salida, cacheados.
- TTFT, latencia total.
- costo estimado y facturado.
- HTTP status, finish reason, failure class.

### 13.6 Relays y confianza

- `trust_tier`: trusted, monitored, unverified, quarantined.
- Todo relay empieza en `unverified`.
- Se audita con muestras y se degrada si hay inconsistencias.
- Para contenido confidencial, `allow_relays=false`.

### 13.7 Claves: BYOK y límites

El informe advierte que rotar claves gratuitas de distintas cuentas para evadir 429 puede violar términos de uso. Por eso:

- El pool de 3 claves se limita a **claves aportadas por el usuario**.
- No se automatiza la creación de cuentas.
- No se crean cuentas gratuitas en masa.
- Cada clave pertenece a una cuenta/proyecto autorizado.
- El usuario es responsable de sus claves y del cumplimiento de los términos.

### 13.8 Validación semántica

La decodificación restringida garantiza JSON válido, no contenido correcto. Por eso:

- Se valida el esquema.
- Se valida la semántica del plan.
- Se detectan rechazos.
- Se revisa el plan antes de ejecutar.

### 13.9 Backend

- Local: SQLite WAL + archivos.
- Servidor: PostgreSQL + Redis + (opcional) Temporal.
- Redis se usa para reservas atómicas de cuota y cola de reactivación.
- La migración se hace cuando el volumen lo justifique.

## 14. Pendientes

- Definir el catálogo inicial de proveedores.
- Verificar cuotas reales de cada uno.
- Implementar el editor de cuotas.
- Implementar el dashboard.
- Implementar el aprendizaje de headers.
- Implementar el DAG.
- Implementar `trust_tier`.
- Implementar `usage_ledger`.
- Implementar checkpoints idempotentes.

