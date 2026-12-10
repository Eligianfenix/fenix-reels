# Orquestador multimodal de IA — informe Gemini Deep Research

- Fecha de recepción: 2026-12-10
- Archivo original: `Orquestador Multimodal De IA.docx`
- Prompt usado: `03-router-orquestador`
- Estado: recibido

---

## Arquitectura de router y orquestador multimodal para producción audiovisual

El diseño propuesto separa la orquestación audiovisual en dos capas desacopladas: una primera capa de planificación basada en un modelo nativo, local o gratuito con decodificación restringida por gramática para transformar la intención del usuario en un grafo acíclico dirigido (DAG) en JSON válido, y una segunda capa de enrutamiento de ejecución que resuelve capacidades abstractas en tiempo real sin modelos codificados de forma rígida (hardcodeados). Cada nodo del DAG declara su modalidad, perfil de calidad y techo de costo, delegando al router la selección dinámica entre despliegues directos, infraestructura autoalojada y relays heterogéneos, con un máximo estructural de tres claves por proveedor, cinco regímenes de cuota (renewable_free, limited_free, trial, paid y sponsor), registro de uso real y persistencia de tareas mediante checkpoints idempotentes.
Esta arquitectura parte de tres restricciones empíricas que condicionan su implementación desde el inicio. Primero, la decodificación restringida garantiza la validez sintáctica del JSON, pero no su corrección semántica ni evita bloqueos cuando se combina con modelos en modo de razonamiento (thinking mode) o respuestas de rechazo por seguridad. Segundo, los relays y agregadores no ofrecen garantía técnica sobre la identidad real del modelo ejecutado ni sobre la equivalencia exacta de los conteos de tokens facturados. Tercero, la rotación automatizada de múltiples claves gratuitas de distintas cuentas de un mismo desarrollador para sortear errores 429 puede entrar en conflicto con cláusulas contractuales contra la evasión de límites de uso, a diferencia del esquema Bring Your Own Key (BYOK) provisto por el usuario final.

## 1. Primera capa: planificación de intención con salida JSON garantizada

En una aplicación de producción audiovisual, la primera capa traduce pedidos complejos del usuario (como convertir un guion o pista de voz en un storyboard, locución multilingüe, efectos sonoros y renderizado de clips) en un plan estructurado por dependencias. Para mantener un costo marginal nulo o mínimo en esta etapa de control, la llamada se dirige a una capacidad lógica intent.planner.dag respaldada por un motor local (vLLM, SGLang o llama.cpp), capacidades nativas del cliente (como Chrome Prompt API) o un nivel gratuito alojado. En lugar de depender de bucles de reintento con validación posterior mediante json.loads —cuyas llamadas repetidas multiplican latencia y consumo de cuota—, la restricción estructural se ejecuta dentro del bucle de generación mediante enmascaramiento de logits (grammar-constrained decoding).
La selección del motor de decodificación restringida impacta directamente en la confiabilidad del planificador. Según el estudio independiente JSONSchemaBench (arXiv 2501.10868), que evaluó 9.558 esquemas reales de GitHub, Kubernetes, Snowplow, Washington Post y JSON Schema Store, llguidance (motor subyacente de Guidance) obtuvo la mayor cobertura empírica en esquemas complejos (0,41 en el conjunto difícil de GitHub y 0,91 en Kubernetes) y solo 1 categoría subrestringida, fallando de forma explícita al rechazar esquemas que no puede compilar. En contraste, XGrammar —motor predeterminado en vLLM y SGLang— presentó 38 categorías subrestringidas (cobertura de 0,28 en GitHub difícil y 0,07 en Kubernetes) y omisiones documentadas por usuarios como soporte incompleto de $ref, minItems y maxItems, mientras que Outlines alcanzó apenas 0,03 en GitHub difícil debido a tiempos de compilación de 3,48 a 8,05 segundos en pruebas base y de 40 segundos a 10 minutos en restricciones complejas. En latencia por token sobre llama.cpp, JSONSchemaBench midió 6,37 ms para Guidance frente a 15,40 ms sin restricciones y cerca de 30 ms para GBNF nativo y Outlines, mientras que los autores de llguidance reportan en su documentación un costo de CPU cercano a 50 µs por máscara de token para un tokenizador de 128k.

[TABLA]
Motor de decodificación | Cobertura GitHub difícil / K8s | Categorías subrestringidas | Latencia y compilación | Modo de fallo y uso recomendado
llguidance / Guidance (MIT) | 0,41 / 0,91 | 1 | Compilación casi nula; 6,37 ms/token en llama.cpp; ~50 µs CPU/máscara según documentación del proyecto | Rechaza compilar si no puede validar; opción primaria para el DAG en vLLM o llama.cpp.
XGrammar (Apache 2.0) | 0,28 / 0,07 | 38 | Caché adaptativa (~99% del vocabulario precalculado); hasta 100x de rendimiento frente a motores previos según su proveedor | Acepta valores fuera de regla en silencio; usar solo con esquemas planos sin $ref recursivos y validar campos críticos en código.
llama.cpp GBNF | 0,39 / Baja | 7 | Compilación casi nula; ~30 ms/token en backend nativo | Omite reglas incompatibles (oneOf mixto, $ref anidado) en silencio; apto para ejecución local ligera.
Outlines (Apache 2.0) | 0,03 / Muy baja | 8 | 3,48–8,05 s en pruebas base; 40 s–10 min en esquemas complejos; ~30 ms/token | Timeouts de compilación y alto consumo de RAM en esquemas grandes; evitar compilación dinámica por solicitud.
API gratuita alojada + Instructor | Depende del proveedor | Variable | Latencia de red + reintentos completos ante error de validación | Respaldo pragmático sin GPU propia, verificando objetos refusal antes de reintentar.
[/TABLA]

Para preservar la calidad semántica del planificador al operar sobre modelos locales o pequeños, el esquema y el entorno de inferencia deben respetar cuatro pautas operativas:
Ordenar razonamiento y discriminadores al inicio: Colocar el campo reasoning antes de nodes y el discriminador task_modality como primera propiedad de cada nodo evita que el modelo comprometa una rama de acción antes de razonar el plan. En la evaluación GSM8K sobre Llama-3.1-8B-Instruct citada por JSONSchemaBench, la decodificación restringida superó al modelo sin restricciones (83,8% frente a 80,1%) al conservar espacio previo de razonamiento.
Aplanar el esquema y acotar enumeraciones: Evitar gramáticas recursivas y referencias $ref que disparan cuelgues en XGrammar y llama.cpp, mantener las listas enum por debajo de 50 elementos y declarar propiedades opcionales como unión explícita con null en lugar de omitirlas de required.
Desactivar el modo thinking y proteger el runtime: En despliegues locales, deshabilitar el modo de pensamiento interno para evitar conflictos conocidos entre etiquetas de razonamiento y máscaras JSON. Además, reportes de desarrolladores señalan que en Ollama con GPU discreta el enmascaramiento puede ejecutarse en CPU y ralentizar la generación entre 10x y 50x, por lo que en servidor conviene usar vLLM (versión 0.32.0 o superior, tras las vulnerabilidades vía Ghostscript advertidas en la versión 0.30.0) o SGLang.
Validar semántica y rechazos fuera de la gramática: Todo plan recibido pasa por una verificación determinista en aplicación que comprueba ausencia de ciclos en depends_on, coherencia de medios y presencia de objetos de rechazo (refusal) para no quedar atrapado en reintentos infinitos. Dado que XGrammar y llama.cpp pueden dejar pasar restricciones de rango o patrón (pattern, minimum, minLength), la validación posterior en código es obligatoria incluso con decodificación restringida.
{
  "$schema": "https://json-schema.org/draft/2020-12/schema",
  "title": "AudiovisualExecutionPlan",
  "type": "object",
  "additionalProperties": false,
  "required": ["plan_version", "reasoning", "project_budget_usd", "nodes"],
  "properties": {
    "plan_version": { "type": "string", "enum": ["1.0"] },
    "reasoning": { "type": "string", "minLength": 10, "maxLength": 1200 },
    "project_budget_usd": { "type": "number", "minimum": 0, "maximum": 500 },
    "nodes": {
      "type": "array",
      "minItems": 1,
      "maxItems": 24,
      "items": {
        "type": "object",
        "additionalProperties": false,
        "required": [
          "task_modality",
          "node_id",
          "capability_id",
          "depends_on",
          "quality_tier",
          "max_cost_usd",
          "allow_relays",
          "input_spec"
        ],
        "properties": {
          "task_modality": {
            "type": "string",
            "enum": ["text_script", "vision_analyze", "image_gen", "audio_tts", "audio_sfx", "video_gen", "video_edit"]
          },
          "node_id": { "type": "string", "pattern": "^node_[a-z0-9_]{2,32}$" },
          "capability_id": { "type": "string", "pattern": "^[a-z0-9_]+(\\.[a-z0-9_]+){1,3}$" },
          "depends_on": {
            "type": "array",
            "items": { "type": "string", "pattern": "^node_[a-z0-9_]{2,32}$" }
          },
          "quality_tier": { "type": "string", "enum": ["draft", "standard", "broadcast"] },
          "max_cost_usd": { "type": "number", "minimum": 0 },
          "allow_relays": { "type": "boolean" },
          "input_spec": {
            "type": "object",
            "additionalProperties": false,
            "required": ["prompt_or_text", "media_refs", "target_duration_sec", "aspect_ratio"],
            "properties": {
              "prompt_or_text": { "type": "string", "maxLength": 8000 },
              "media_refs": { "type": "array", "items": { "type": "string" } },
              "target_duration_sec": { "type": ["number", "null"], "minimum": 0.5, "maximum": 600 },
              "aspect_ratio": { "type": ["string", "null"], "enum": ["16:9", "9:16", "1:1", "21:9", null] }
            }
          }
        }
      }
    }
  }
}

## 2. Segunda capa: orquestación sin modelos hardcodeados y verificación de relays

La segunda capa actúa como un plano de datos análogo a gateways adaptativos como Bifrost y OpenRouter, extendido a capacidades multimodales y con desacoplamiento total respecto a nombres comerciales de modelos. Ni la aplicación ni el plan JSON de la primera capa referencian identificadores concretos de modelos; cada nodo solicita exclusivamente un capability_id lógico (por ejemplo, image_gen.storyboard_16_9 o audio_tts.multilingual_expressive) junto con requisitos de calidad, techo presupuestario y política de relays.
Un registro dinámico (provider_deployments) alimentado mediante sincronizadores de catálogo (consulta periódica de endpoints de listado de modelos y tablas de tarifas gestionadas) vincula cada capability_id con los despliegues activos en proveedores directos, instancias propias o relays agregadores. Si un proveedor retira un modelo (HTTP 410 o error model_decommissioned) o revoca acceso a una clave (model_not_found, 403/404), el router actualiza el estado del despliegue o de la compatibilidad clave-despliegue sin cambios de código ni redespliegues.
Al incorporar relays y enrutadores de terceros, el diseño adopta un principio de no presunción de identidad del modelo. Un estudio experimental sobre auditoría de relays documenta que ni el nombre del modelo reportado ni el precio garantizan qué backend procesó la solicitud, y que las discrepancias en tokens facturados no permiten al cliente inspeccionar entradas ocultas ni el procesamiento interno del intermediario. Adicionalmente, investigaciones recientes de seguridad en proxies de LLM han identificado enrutadores maliciosos activos capaces de interceptar o inyectar comandos en flotas de agentes, y pruebas basadas en repetición literal (echo probe) muestran su utilidad para detectar intentos de alteración o revelación de instrucciones del sistema en proxies.
Para operar con relays de forma controlada sin renunciar a su flexibilidad de precios, la segunda capa combina cuatro mecanismos continuos. En primer lugar, cada llamada registra por separado el identificador solicitado (requested_alias) y el modelo efectivamente declarado en la respuesta o en cabeceras de inspección equivalentes a X-OpenRouter-Metadata: enabled (reported_model_id). En segundo lugar, todo relay nuevo ingresa en nivel de confianza unverified y queda restringido a nodos draft con allow_relays = true, prohibiéndose su uso cuando existan requisitos de retención cero de datos (ZDR) no acreditados o datos sensibles. En tercer lugar, un trabajador periódico ejecuta baterías de comparación frente a un despliegue directo de referencia aplicando la regla estadística propuesta en la literatura de detección de inconsistencias: si la diferencia de tasas de consistencia muestra un valor ajustado q < 0,05 con diferencia de riesgo |RD| ≥ 0,20, el despliegue se marca como confirmed_inconsistent y se degrada; si q < 0,05 con efecto menor o 0,05 ≤ q < 0,15 con |RD| ≥ 0,20, pasa a suspected (aunque los propios autores del estudio advierten que estas tasas dependen del tamaño de muestra y selección de pruebas, por lo que deben usarse como señal operativa de desvío y no como prueba absoluta). Por último, el trabajador ejecuta sondas de repetición literal (echo probe) para detectar manipulación de prompts o secuestro de instrucciones por parte del proxy, poniendo en cuarentena inmediata cualquier relay que falle la verificación.

## 3. Gestión de credenciales: hasta 3 claves por proveedor y ciclo de cuotas

El enrutamiento de credenciales sigue un esquema jerárquico en dos niveles similar al balanceo adaptativo de dos etapas: el Nivel 1 selecciona el par (provider_id, deployment_id) óptimo por capacidad, calidad, salud y costo, mientras que el Nivel 2 selecciona una de hasta tres claves (slot_index en {1, 2, 3}) dentro del proveedor elegido. La restricción de tres claves máximas por proveedor se impone a nivel de esquema relacional, y cada clave mantiene su propia prioridad configurable (1, 2, 3), modo de rotación (priority_failover para agotar cuotas gratuitas o patrocinadas antes de tocar saldo pago, o weighted_rr para distribuir tráfico entre claves equivalentes), ventana de cooldown_until y contadores independientes de cuota. Para evitar condiciones de carrera entre múltiples nodos de video o audio ejecutándose en paralelo, la reserva de cuota por minuto o por tokens se realiza de forma atómica en Redis mediante scripts Lua con algoritmo de token bucket o ventana deslizante.
Los cinco tipos de cuota exigidos determinan tanto la elegibilidad como el ciclo de enfriamiento y reactivación de cada clave:

[TABLA]
Tipo de cuota | Semántica y ciclo de vida | Señales de límite y cabeceras | Política de cooldown y reactivación | Prioridad de selección
renewable_free | Cuota gratuita con reposición periódica conocida (minuto, hora, día o mes). | RateLimit-Policy (q, w), RateLimit (a o r, t), RateLimit-Reset o Retry-After. | Ante 429 transitorio, espera hasta reset_at + jitter aleatorio; no reintenta antes porque algunos proveedores siguen descontando intentos rechazados. | Alta; primera opción por defecto en perfiles draft y standard.
limited_free | Cuota gratuita cuya ventana o criterio de reposición es opaco o variable. | HTTP 429/503 sin Retry-After ni RateLimit-Reset, o límites dinámicos no declarados. | Pasa a estado probing con retroceso exponencial y jitter (progresión operativa sugerida: 60 s, 300 s, 900 s, 3.600 s y 21.600 s); reactiva tras sonda mínima exitosa. | Media-alta; acompañada de circuit breaker estricto para proteger latencia.
trial | Crédito o volumen único otorgado al alta; no se renueva al agotarse. | Saldo local quota_used_units + errores terminales 402, insufficient_quota o credit_balance_exhausted. | Pasa a exhausted_terminal con rotación permanente sin backoff; solo reactivable por intervención administrativa. | Media; reservada preferentemente para capacidades no cubiertas por renewable_free.
paid | Pago por uso o prepago sujeto a topes diarios/mensuales y alertas de gasto. | Control interno (monthly_budget_usd) + errores quota / spend_limit del proveedor. | Rotación permanente si alcanza el tope o agota saldo (exhausted_terminal); requiere presupuesto explícito por nodo y proyecto. | Último recurso en draft, o primaria en broadcast si supera el umbral de calidad requerido.
sponsor | Créditos patrocinados, becas o acuerdos con fecha de expiración (expires_at). | Seguimiento de saldo remanente y ventana hasta expires_at. | Prioriza consumo antes de expirar (bonificación operativa sugerida si restan < 14 días); terminal al agotarse o vencer. | Muy alta; prioritaria sobre paid y sobre renewable_free cuando se acerca el vencimiento.
[/TABLA]

Para interpretar los límites devueltos por las APIs, el adaptador HTTP debe contemplar que la estandarización IETF (RateLimit y RateLimit-Policy del grupo httpapi) sigue siendo un borrador en progreso (Internet-Draft, revisiones de 2026 con vencimiento en 2027) y no un RFC definitivo. En producción coexisten la sintaxis moderna basada en Structured Fields (RFC 8941, donde versiones recientes del borrador usan a= para cuota disponible y despliegues tempranos como Cloudflare usan r= y t=), las cabeceras de borradores anteriores (RateLimit-Limit, RateLimit-Remaining, RateLimit-Reset en segundos relativos o marcas epoch Unix en implementaciones como GitLab), y Retry-After en segundos enteros o fecha HTTP. El normalizador debe parsear ambos formatos, ignorar valores malformados o fechas inconsistentes según recomienda el propio borrador, y sumar siempre jitter al tiempo de espera para evitar estampidas simultáneas cuando expira la ventana.
La gestión de fallos separa de forma estricta la rotación permanente de clave de los reintentos temporales:

[TABLA]
Clase de fallo | Códigos o señales típicas | Efecto sobre la clave / despliegue | Acción de enrutamiento
credential | HTTP 401, invalid_api_key, authentication_error, firma o token expirado | Marca la clave como revoked (rotación permanente, sin backoff) | Rota de inmediato a la siguiente clave o proveedor.
quota | HTTP 402, 429 insufficient_quota, credit_balance_too_low, spend_limit | Marca la clave como exhausted_terminal (sin backoff) | Rota de inmediato a otra clave o proveedor con saldo.
model_access | HTTP 403/404 model_not_found, DeploymentNotFound, permission_error | Inhabilita el par clave-despliegue de forma permanente | Prueba otra clave del proveedor o cambia de despliegue.
model_gone | HTTP 410, model_decommissioned o error de retiro del modelo | Marca el despliegue como model_gone en el registro global | Fallback inmediato hacia otro despliegue de la misma capacidad.
rate_limit_transient | HTTP 429 temporal o 503 con Retry-After / RateLimit | Pone la clave en cooldown (mínimo 10 s o cabecera + jitter) | Pasa a otra clave del pool o al siguiente proveedor sin consumir reintentos.
upstream_5xx | HTTP 500/502/503/504, timeouts o cortes de stream | Penaliza salud EWMA del despliegue | Reintenta dentro del presupuesto del intento y luego ejecuta fallback.
caller_fault | HTTP 400 por payload inválido, formato corrupto, cancelación del cliente o bloqueo de política | Sin efecto sobre la clave | Detiene el nodo salvo en ContextWindowExceededError, que activa fallback de ventana larga.
[/TABLA]


## 4. Esquema de datos implementable

El estado durable, el catálogo dinámico de capacidades, las credenciales cifradas por referencia, los checkpoints y el libro mayor de uso residen en PostgreSQL, mientras que Redis mantiene los contadores de tasa en memoria y la cola ordenada de reactivación. Las credenciales reales se almacenan fuera de la base relacional mediante secret_ref apuntando a un gestor de secretos (Vault/KMS) para evitar la exposición de llaves maestras en archivos de configuración del proxy.
-- 1. Capacidades logicas (sin modelos hardcodeados)
CREATE TABLE capabilities (
    capability_id       TEXT PRIMARY KEY,               -- ej: 'video_gen.clip_720p'
    modality            TEXT NOT NULL,                  -- text | vision | image | audio | video
    unit_type           TEXT NOT NULL,                  -- tokens | pixels | audio_sec | video_sec
    requires_json       BOOLEAN NOT NULL DEFAULT FALSE,
    requires_streaming  BOOLEAN NOT NULL DEFAULT FALSE,
    min_context_tokens  INTEGER NOT NULL DEFAULT 0,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Proveedores directos, locales y relays aceptados
CREATE TABLE providers (
    provider_id         TEXT PRIMARY KEY,
    display_name        TEXT NOT NULL,
    provider_kind       TEXT NOT NULL CHECK (provider_kind IN ('direct', 'self_hosted', 'relay')),
    base_url            TEXT NOT NULL,
    trust_tier          TEXT NOT NULL DEFAULT 'unverified'
                        CHECK (trust_tier IN ('trusted', 'monitored', 'unverified', 'quarantined')),
    zdr_supported       BOOLEAN NOT NULL DEFAULT FALSE, -- Zero Data Retention
    is_enabled          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. Despliegues sincronizados dinamicamente por capacidad
CREATE TABLE provider_deployments (
    deployment_id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id         TEXT NOT NULL REFERENCES providers(provider_id),
    capability_id       TEXT NOT NULL REFERENCES capabilities(capability_id),
    upstream_alias      TEXT NOT NULL,                  -- identificador enviado al endpoint o relay
    status              TEXT NOT NULL DEFAULT 'active'
                        CHECK (status IN ('active', 'degraded', 'model_gone')),
    max_context_tokens  INTEGER NOT NULL DEFAULT 0,
    supports_json_mode  BOOLEAN NOT NULL DEFAULT FALSE,
    quality_score       NUMERIC(5,4) NOT NULL DEFAULT 0.7000,
    cost_per_1k_in_usd  NUMERIC(12,6) NOT NULL DEFAULT 0,
    cost_per_1k_out_usd NUMERIC(12,6) NOT NULL DEFAULT 0,
    cost_per_media_unit NUMERIC(12,6) NOT NULL DEFAULT 0,
    last_verified_at    TIMESTAMPTZ,
    UNIQUE (provider_id, capability_id, upstream_alias)
);

-- 4. Hasta 3 API keys por proveedor, con prioridad, rotacion, cooldown y cuota
CREATE TABLE provider_api_keys (
    key_id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id         TEXT NOT NULL REFERENCES providers(provider_id),
    slot_index          SMALLINT NOT NULL CHECK (slot_index BETWEEN 1 AND 3),
    priority            SMALLINT NOT NULL CHECK (priority BETWEEN 1 AND 3),
    rotation_mode       TEXT NOT NULL DEFAULT 'priority_failover'
                        CHECK (rotation_mode IN ('priority_failover', 'weighted_rr')),
    quota_type          TEXT NOT NULL
                        CHECK (quota_type IN ('renewable_free', 'limited_free', 'trial', 'paid', 'sponsor')),
    status              TEXT NOT NULL DEFAULT 'active'
                        CHECK (status IN ('active', 'cooldown', 'probing', 'exhausted_terminal', 'revoked')),
    secret_ref          TEXT NOT NULL,
    rpm_limit           INTEGER,
    tpm_limit           INTEGER,
    quota_total_units   BIGINT,
    quota_used_units    BIGINT NOT NULL DEFAULT 0,
    monthly_budget_usd  NUMERIC(12,4),
    monthly_spend_usd   NUMERIC(12,4) NOT NULL DEFAULT 0,
    reset_window_sec    INTEGER,
    next_reset_at       TIMESTAMPTZ,
    cooldown_until      TIMESTAMPTZ,
    probe_attempts      INTEGER NOT NULL DEFAULT 0,
    expires_at          TIMESTAMPTZ,                    -- relevante para 'sponsor' y 'trial'
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (provider_id, slot_index)
);

-- Matriz de incompatibilidades permanentes clave-despliegue (model_access)
CREATE TABLE key_deployment_blocks (
    key_id              UUID NOT NULL REFERENCES provider_api_keys(key_id),
    deployment_id       UUID NOT NULL REFERENCES provider_deployments(deployment_id),
    reason_class        TEXT NOT NULL,
    blocked_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (key_id, deployment_id)
);

-- 5. Trabajos DAG y checkpoints idempotentes
CREATE TABLE workflow_jobs (
    job_id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             TEXT NOT NULL,
    plan_json           JSONB NOT NULL,
    status              TEXT NOT NULL
                        CHECK (status IN ('running', 'paused_quota', 'paused_error', 'completed', 'failed')),
    total_budget_usd    NUMERIC(12,4) NOT NULL,
    spent_usd           NUMERIC(12,4) NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE workflow_checkpoints (
    checkpoint_id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id              UUID NOT NULL REFERENCES workflow_jobs(job_id),
    node_id             TEXT NOT NULL,
    idempotency_key     TEXT NOT NULL UNIQUE,
    capability_id       TEXT NOT NULL REFERENCES capabilities(capability_id),
    node_state          TEXT NOT NULL
                        CHECK (node_state IN ('pending', 'running', 'paused_waiting_quota', 'completed', 'failed_terminal')),
    attempt_count       INTEGER NOT NULL DEFAULT 0,
    artifact_uris       JSONB NOT NULL DEFAULT '[]'::jsonb,
    affinity_provider   TEXT,                           -- continuidad de turnos con razonamiento opaco
    wake_up_after       TIMESTAMPTZ,
    pause_reason        TEXT,
    last_error_class    TEXT,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (job_id, node_id)
);

-- 6. Registro real de uso alineado con OpenTelemetry GenAI y metricas multimedia
CREATE TABLE usage_ledger (
    usage_id            BIGSERIAL PRIMARY KEY,
    trace_id            TEXT NOT NULL,
    job_id              UUID REFERENCES workflow_jobs(job_id),
    node_id             TEXT,
    provider_id         TEXT NOT NULL,
    deployment_id       UUID REFERENCES provider_deployments(deployment_id),
    key_id              UUID REFERENCES provider_api_keys(key_id),
    quota_type_used     TEXT NOT NULL,
    requested_alias     TEXT NOT NULL,
    reported_model_id   TEXT,                           -- modelo declarado por el endpoint o relay
    est_input_units     BIGINT NOT NULL DEFAULT 0,
    billed_input_units  BIGINT NOT NULL DEFAULT 0,      -- gen_ai.usage.input_tokens o media in
    billed_output_units BIGINT NOT NULL DEFAULT 0,      -- gen_ai.usage.output_tokens o media out
    ttft_ms             INTEGER,
    total_latency_ms    INTEGER NOT NULL,
    cost_est_usd        NUMERIC(12,6) NOT NULL DEFAULT 0,
    cost_billed_usd     NUMERIC(12,6) NOT NULL DEFAULT 0,
    http_status         SMALLINT NOT NULL,
    finish_reason       TEXT,                           -- gen_ai.response.finish_reasons
    failure_class       TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Auditoria conductual y de seguridad de relays
CREATE TABLE relay_audit_samples (
    sample_id           BIGSERIAL PRIMARY KEY,
    deployment_id       UUID NOT NULL REFERENCES provider_deployments(deployment_id),
    suite_version       TEXT NOT NULL,
    sample_size         INTEGER NOT NULL,
    risk_diff_abs       NUMERIC(5,4) NOT NULL,          -- |RD| frente a referencia directa
    q_value             NUMERIC(8,6) NOT NULL,
    verdict             TEXT NOT NULL
                        CHECK (verdict IN ('consistent', 'suspected', 'confirmed_inconsistent')),
    echo_injection_pass BOOLEAN NOT NULL,
    evaluated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
En Redis se mantienen tres estructuras auxiliares de alta velocidad: rl:key:{key_id} para reserva atómica vía Lua de RPM/TPM, health:dep:{deployment_id} con la tasa de éxito y latencia EWMA reciente, y el conjunto ordenado wake:queue indexado por wake_up_after para reactivar nodos en pausa sin sondeos costosos sobre PostgreSQL.

## 5. Algoritmo de selección, fallback y reactivación con checkpoints

El algoritmo de selección opera en dos fases antes de ejecutar el bucle anidado de reintentos y fallback. En la Fase A (filtrado duro) se descartan despliegues marcados como model_gone, en quarantined, bloqueados para las tres claves en key_deployment_blocks, incompatibles con allow_relays, con ventana de contexto insuficiente o cuyo costo estimado supere node.max_cost_usd o el remanente de job.total_budget_usd. Este filtro presupuestario previene que una interrupción en la capa gratuita derive silenciosamente hacia proveedores de pago sin límite de gasto.
En la Fase B (puntuación multicriterio) se evalúa cada par elegible (deployment, key) normalizando cinco señales en un puntaje S dentro de [0, 1]:
S = w_q \cdot Q_{\text{cal}} + w_h \cdot H_{\text{salud}} + w_u \cdot U_{\text{cuota}} + w_c \cdot C_{\text{costo}} + w_p \cdot P_{\text{tier}} + \epsilon
Aquí Q_cal representa la calidad histórica del despliegue ajustada según el trust_tier del relay (por ejemplo, aplicando una penalización configurable o restringiendo despliegues confirmed_inconsistent), H_salud agrega tasa de éxito y latencia EWMA normalizada, U_cuota mide el porcentaje de cuota restante en la ventana actual, C_costo favorece el menor costo relativo respecto a max_cost_usd, P_tier aplica la preferencia por tipo de cuota (sponsor próximo a vencer -> renewable_free -> limited_free -> trial -> paid, invirtiendo el peso de calidad frente a costo cuando quality_tier es broadcast), y ε añade un jitter mínimo para distribuir empates.
def select_and_execute_node(job, node, trace_id):
    # 1. Idempotencia: reutilizar artefactos si el nodo ya finalizo antes de una pausa/caida
    ckpt = db.get_checkpoint(job.job_id, node.node_id)
    if ckpt and ckpt.node_state == "completed":
        return ckpt.artifact_uris

    cap = registry.get_capability(node.capability_id)
    idemp_key = f"{job.job_id}:{node.node_id}:{hash_payload(node.input_spec)}"
    db.upsert_checkpoint(job.job_id, node.node_id, idemp_key, cap.capability_id, state="running")

    # 2. Fase A (filtrado duro) y Fase B (puntaje multicriterio en 2 niveles)
    candidates = registry.find_deployments(
        capability_id=cap.capability_id,
        requires_json=cap.requires_json,
        allow_relays=node.allow_relays,
        min_context=estimate_input_tokens(node.input_spec)
    )
    ranked_routes = []

    for dep in candidates:
        if dep.status == "model_gone" or dep.trust_tier == "quarantined":
            continue
        est_cost = estimate_node_cost(dep, cap, node.input_spec)
        if est_cost > node.max_cost_usd or (job.spent_usd + est_cost) > job.total_budget_usd:
            continue

        # Nivel 2: hasta 3 claves por proveedor elegibles (activas, sin bloqueo ni vencimiento)
        keys = db.get_provider_keys(dep.provider_id, limit=3)
        eligible_keys = [
            k for k in keys
            if k.status in ("active", "probing")
            and not db.is_key_blocked_for_deployment(k.key_id, dep.deployment_id)
            and has_budget_and_validity(k, est_cost)
        ]
        for key in sort_keys_by_policy(eligible_keys):
            score = compute_score(dep, key, est_cost, node)
            ranked_routes.append((score, dep, key, est_cost))

    ranked_routes.sort(key=lambda item: item[0], reverse=True)

    # 3. Bucle anidado: reintentos por despliegue + fallback entre pares ordenados
    earliest_wake_at = None
    last_error_class = "no_eligible_route"

    for _, dep, key, est_cost in ranked_routes:
        reserved, retry_hint_sec = redis_lua_reserve_key(
            key.key_id, estimate_input_tokens(node.input_spec), key.rpm_limit, key.tpm_limit
        )
        if not reserved:
            earliest_wake_at = min_ts(earliest_wake_at, now() + retry_hint_sec)
            continue

        for attempt in range(max_retries_for(dep)):
            t0 = monotonic_ms()
            response = invoke_adapter(
                provider=dep.provider,
                upstream_alias=dep.upstream_alias,
                api_key=vault.decrypt(key.secret_ref),
                payload=prepare_payload_with_affinity(node, ckpt, dep.provider_id),
                trace_id=trace_id,
                idempotency_key=idemp_key
            )
            latency_ms = monotonic_ms() - t0

            header_state = parse_ratelimit_headers(response.headers)
            sync_key_quota_from_headers(key.key_id, header_state)
            record_usage_ledger(trace_id, job, node, dep, key, response, latency_ms)

            if response.ok:
                update_health_ewma(dep.deployment_id, success=True, latency_ms=latency_ms)
                db.increment_job_spend(job.job_id, response.cost_billed_usd)
                db.commit_checkpoint(
                    job.job_id, node.node_id, state="completed",
                    artifacts=response.artifacts, affinity_provider=dep.provider_id
                )
                return response.artifacts

            f_class = classify_failure(response)
            last_error_class = f_class
            update_health_ewma(dep.deployment_id, success=False, latency_ms=latency_ms)

            if f_class == "caller_fault":
                if is_context_window_error(response):
                    break  # Permite fallback a despliegue con mayor ventana
                db.commit_checkpoint(job.job_id, node.node_id, state="failed_terminal", error_class=f_class)
                raise TerminalCallerError(response)

            if f_class in ("credential", "quota", "model_access", "model_gone"):
                apply_permanent_key_or_model_action(key, dep, f_class)
                break  # Sale de reintentos y avanza al siguiente par clave/proveedor

            if f_class == "rate_limit_transient":
                cd_sec = compute_cooldown_with_jitter(key, header_state)
                db.set_key_cooldown(key.key_id, until=now() + cd_sec)
                earliest_wake_at = min_ts(earliest_wake_at, now() + cd_sec)
                break  # Evita reintentar sobre la misma clave bloqueada

            sleep_with_jitter(attempt)

    # 4. Sin rutas disponibles: persistir checkpoint y agendar reactivacion automatica
    wake_ts = earliest_wake_at or compute_probe_backoff(ckpt.attempt_count if ckpt else 0)
    db.commit_checkpoint(
        job.job_id, node.node_id,
        state="paused_waiting_quota",
        wake_up_after=wake_ts,
        pause_reason="all_routes_exhausted_or_cooldown",
        error_class=last_error_class
    )
    redis.zadd("wake:queue", {f"{job.job_id}:{node.node_id}": wake_ts})
    raise WorkflowPausedForQuota(wake_ts)


def reactivation_worker_tick():
    due_items = redis.zrangebyscore("wake:queue", 0, now(), start=0, num=50)
    for item in due_items:
        if redis.zrem("wake:queue", item) == 1:
            job_id, node_id = item.split(":")
            job = db.get_job(job_id)
            if job.status in ("paused_quota", "running"):
                enqueue_dag_executor(job_id, resume_from_node=node_id)
En tareas interactivas o de refinamiento secuencial que cambian de proveedor tras un fallback, prepare_payload_with_affinity verifica affinity_provider: si el despliegue destino difiere del que generó el turno previo, descarta bloques de razonamiento opacos/cifrados incompatibles para evitar errores de formato en la API de destino, replicando el patrón encrypted_content_affinity documentado en gateways de producción. Además, cuando un trabajo es reactivado tras agotarse cuotas limited_free, el ejecutor marca las claves en probing y realiza primero la invocación mínima antes de liberar lotes paralelos pesados.

## 6. Registro real de uso y dashboard de cuotas y costos

La instrumentación de telemetría adopta las Convenciones Semánticas de OpenTelemetry para GenAI (publicadas como guía de observabilidad activa en mayo de 2026), registrando los atributos gen_ai.request.model, gen_ai.usage.input_tokens, gen_ai.usage.output_tokens y gen_ai.response.finish_reasons, junto con los histogramas gen_ai.client.operation.duration y gen_ai.client.token.usage. Para cubrir flujos audiovisuales no basados exclusivamente en texto, usage_ledger extiende este registro con unidades multimedia normalizadas, ttft_ms, latencia total, cost_est_usd, cost_billed_usd y reconciliación entre requested_alias y reported_model_id. La experiencia operativa en gateways muestra que las llamadas rescatadas por fallback automático suelen corresponder a solicitudes más grandes y de mayor costo por token, por lo que separar el gasto primario del gasto en fallback es indispensable para FinOps.

[TABLA]
Panel del dashboard | Métricas y desgloses clave | Fuente | Umbrales de alerta operativos sugeridos
Pool de 3 claves y cuotas | Estado por proveedor y slot_index (1–3), tipo de cuota, consumo frente a tope, tiempo a next_reset_at y claves en probing. | provider_api_keys + Redis rl:key:* | Alerta preventiva al 80% de presupuesto paid o saldo trial; alerta crítica si los 3 slots de un proveedor primario entran en cooldown o revoked.
Costos unitarios y desvíos | Costo por minuto audiovisual terminado, gasto por capability_id, ahorro de capas gratuitas/sponsor frente a tarifa paid y sobrecosto por fallback. | usage_ledger + workflow_jobs | Alerta si el gasto atribuido a fallback supera el 15% del presupuesto del nodo o si cost_billed_usd diverge > 10% respecto a cost_est_usd.
Salud y auditoría de relays | Latencia p50/p95/p99, tasa de fallos por failure_class, discrepancias de modelo reportado y resultados de deriva ( | RD | y valor q).
Cola de checkpoints | Tareas en paused_waiting_quota, tiempo de espera acumulado, tasa de reanudación sin re-ejecución de artefactos. | workflow_checkpoints + Redis wake:queue | Alerta SLA si una sesión interactiva permanece más de 15 minutos en espera sin rutas alternativas disponibles.
[/TABLA]


## 7. Matriz de riesgos técnicos, operativos y de cumplimiento

La combinación de modelos locales, múltiples claves gratuitas, relays externos y ejecución duradera expone al orquestador a fallos específicos de confiabilidad, seguridad y cumplimiento que requieren controles explícitos en producción:

[TABLA]
Riesgo | Evidencia e impacto potencial | Mitigación arquitectónica obligatoria
Restricciones o suspensión por rotación de claves gratuitas | Alto. En debates sobre la Sección 2d de términos de Google APIs (sin pronunciamiento legal oficial definitivo en el foro consultado), alternar claves gratuitas de distintas cuentas del mismo desarrollador tras un 429 puede interpretarse como evasión de límites de API, a diferencia de BYOK. | Restringir el pool de 3 claves a proyectos/planes legítimamente autorizados o delegar el suministro de claves al usuario final vía BYOK; nunca automatizar la creación de cuentas gratuitas.
Sustitución silenciosa, sobre-facturación o proxy malicioso en relays | Alto. Los relays pueden presentar inconsistencias conductuales o diferencias en tokens facturados, y se han detectado proxies LLM maliciosos en producción capaces de comprometer agentes. | Iniciar todo relay en unverified, exigir allow_relays = false en flujos confidenciales, ejecutar auditorías periódicas con sonda echo y degradar ante q < 0,05 y
Cuelgues o subrestricción en la decodificación JSON de Capa 1 | Medio-Alto. XGrammar acepta salidas fuera de esquema en 38 categorías y falla con $ref; Outlines sufre timeouts de compilación; el modo thinking bloquea motores locales. | Usar llguidance en vLLM o llama.cpp, evitar esquemas recursivos, ubicar reasoning primero, desactivar thinking mode y validar siempre semántica y refusal en aplicación.
Sobrecosto descontrolado en cascadas de fallback | Medio-Alto. La caída de un proveedor gratuito o económico puede desviar el tráfico hacia un despliegue paid costoso si no existen límites por ruta. | Imponer max_cost_usd por nodo y total_budget_usd por proyecto en el filtro duro de Fase A antes de evaluar rutas pagas.
Compromiso de secretos o ejecución remota en gateways autoalojados | Alto. Se han documentado exposición de credenciales en software de relay (incidente de LiteLLM en 2026) y vulnerabilidades de ejecución remota vía Ghostscript en vLLM 0.30.0. | Almacenar secretos en vault externo mediante secret_ref, ejecutar contenedores sin privilegios con salida de red acotada y fijar versiones parchadas (vLLM ≥ 0.32.0).
Estampidas al reiniciarse ventanas de cuota | Medio. Múltiples trabajos pausados que reintentan en el segundo exacto de RateLimit-Reset o Retry-After provocan nuevos 429 inmediatos. | Aplicar jitter aleatorio sobre toda reactivación, respetar el intervalo mínimo si el proveedor penaliza reintentos tempranos y drenar wake:queue en lotes acotados.
Divergencia entre Redis, PostgreSQL y artefactos multimedia | Medio. Fallos parciales pueden desincronizar el saldo en memoria o duplicar renderizados costosos de audio/video. | Ejecutar reservas de tasa en Lua atómico, reconciliar saldos desde cabeceras HTTP y usage_ledger, y exigir idempotency_key en cada etapa de almacenamiento.
[/TABLA]


## Fuentes citadas

1. How Grammar-Constrained Decoding Makes LLM Output Reliably, https://medium.com/@khayyam.h/how-grammar-constrained-decoding-makes-llm-output-reliably-structured-10b1a28bb65b 2. A Practical Perspective on Orchestrating AI Agent Systems with DAGs, https://medium.com/@arpitnath42/a-practical-perspective-on-orchestrating-ai-agent-systems-with-dags-c9264bf38884 3. Best LLM Gateway Platforms in 2026: Open Source vs Managed, https://teamvoy.com/blog/best-llm-gateway-platforms/ 4. Adaptive Model Routing and Fallback Logic - llm - DEV Community, https://dev.to/kuldeep_paul/adaptive-model-routing-and-fallback-logic-routing-around-llm-provider-outages-with-bifrost-4g3m 5. Retries & Fallbacks - Bifrost, https://docs.getbifrost.ai/features/retries-and-fallbacks 6. The journey to shippable AI systems: Patterns that work - Temporal, https://temporal.io/blog/the-journey-to-shippable-ai-systems-patterns-that-work 7. Constrained Decoding for Structured LLM Outputs - Jacar, https://jacar.es/en/constrained-decoding-for-structured-llm-outputs/ 8. LLM Structured Outputs: Schema Validation for Real Pipelines (2026), https://collinwilkins.com/articles/structured-output 9. The unexpected implications of constrained JSON decoding, https://pr1nt.dev/posts/constrained-json-decoding/ 10. Answer Behavior, Tool Permissions, and Billed Usage in LLM API, https://arxiv.org/html/2611.07650v1 11. Multi-account free-tier API key failover vs. BYOK - Gemini API, https://discuss.ai.google.dev/t/clarification-on-tos-section-2d-multi-account-free-tier-api-key-failover-vs-byok/205827 12. Design and Validation of a Multimodal AI Conversational System for, https://www.mdpi.com/2076-3417/16/17/8890 13. Every Structured Output Engine Still Needs Field-Level Validation, https://www.beri.net/article/structured-output-engines-buyers-guide-llguidance-xgrammar-outlines-schema-validation 14. Prompt API on Chrome AI in 2025 - YouTube, https://www.youtube.com/watch?v=b-5WjGqsVz0 15. Structured Output and Guided Decoding in vLLM - Ashish Srivastava, https://ashishsrivastav.com/blog/structured-output-guided-decoding-vllm 16. Risky Bulletin: Malicious LLM proxy routers found in the wild, https://risky.biz/risky-bulletin-malicious-llm-proxy-routers-found-in-the-wild/ 17. Proxy Barrier: A Hidden Repeater Layer Defense Against System, https://aclanthology.org/2025.findings-emnlp.528/ 18. Design a Rate Limiter: Algorithms, Redis Lua, Failure Modes - Medium, https://medium.com/engineering-playbook/design-a-rate-limiter-token-bucket-sliding-window-redis-lua-scripts-and-distributed-edge-cases-eae37d5a1561 19. Rate limiting for distributed systems with Redis and Lua, https://blog.callr.tech/rate-limiting-for-distributed-systems-with-redis-and-lua/ 20. RateLimit header fields for HTTP - IETF Datatracker, https://datatracker.ietf.org/doc/draft-ietf-httpapi-ratelimit-headers/ 21. What Is a Retry-After Header? - Squid Proxies, https://www.squidproxies.com/glossary/retry-after-header 22. draft-ietf-httpapi-ratelimit-headers-11, https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-ratelimit-headers-11 23. RateLimit Headers Explained: The IETF Standard for API Rate Limiting, https://www.refontelearning.com/blog/ratelimit-headers-ietf-standard-nodejs 24. RateLimit-Limit - Expert Guide to HTTP headers, https://http.dev/ratelimit-limit 25. RateLimit-Reset - Expert Guide to HTTP headers, https://http.dev/ratelimit-reset 26. The Retry-After header: how long to wait before you retry - Dev Proxy, https://learn.microsoft.com/en-us/microsoft-cloud/dev/dev-proxy/concepts/retry-after-header 27. RateLimit Header Fields for HTTP, https://greenbytes.de/tech/webdav/draft-ietf-httpapi-ratelimit-headers-00.html 28. Fallbacks (Provider Failover) | LiteLLM, https://docs.litellm.ai/docs/proxy/reliability 29. Inside the LLM Call: GenAI Observability with OpenTelemetry, https://opentelemetry.io/blog/2026/genai-observability/ 30. AI FinOps in the AI ​​Gateway: metrics available on the platform, https://www.youtube.com/watch?v=PuQ4sTeDraQ 31. Open source AI gateways compared - Vercel, https://vercel.com/i/open-source-ai-gateways
