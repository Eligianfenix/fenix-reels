# Motor de deep research — informe Gemini Deep Research

- Fecha de recepción: 2026-12-10
- Archivo original: `Diseño de Motor Deep Research.docx`
- Prompt usado: `01-deep-research-engine`
- Estado: recibido

---

## Arquitectura de un motor de investigación profunda con ledger de evidencia, grafo de afirmaciones y benchmark reproducible

La arquitectura multiagente propuesta está diseñada para igualar o superar a Gemini Deep Research en trazabilidad, reproducibilidad y verificación de fuentes mediante el desacoplamiento estricto entre la exploración web y la síntesis final, articulado alrededor de un ledger inmutable de evidencia, un grafo normalizado de afirmaciones atómicas y un motor de ejecución durable sobre Temporal y LangGraph. Mientras Gemini Deep Research funciona como un servicio gestionado a través de la Interactions API —optimizado para latencia controlada, planificación colaborativa, acceso nativo a Google Search, servidores MCP y generación de visualizaciones—, el diseño aquí especificado persiste cada captura bruta, fragmento limpio y veredicto de inferencia con su hash criptográfico SHA-256, lo que permite auditar cualquier oración del informe hasta su instantánea original y reproducir corridas sobre evidencia congelada.
Esta ganancia en auditabilidad introduce un costo operativo concreto: exige mantener almacenamiento relacional y de objetos, un clúster de orquestación durable y pools de trabajadores especializados en renderizado web y verificación NLI. Asimismo, para prevenir el colapso de contexto y las alucinaciones durante la síntesis documentadas en agentes de largo alcance, la arquitectura limita el patrón multiagente a la fase de investigación paralela en ventanas aisladas y restringe la redacción a un único paso final alimentado exclusivamente por afirmaciones ya verificadas en el ledger.

## 1. Pipeline completo de extremo a extremo

El flujo de trabajo adapta la arquitectura de tres macrofases (alcance, investigación paralela y redacción) de LangChain Open Deep Research, añadiendo etapas obligatorias de preservación forense, agrupación de ecos mediáticos y verificación cruzada antes de redactar. Ningún fragmento web ingresa al contexto del modelo redactor sin haber superado la normalización canónica y la vinculación por rango a un artefacto almacenado.
Planificación y clarificación de alcance: Un nodo clasificador evalúa si la consulta presenta acrónimos, ambigüedades o alcance excesivo y ejecuta como máximo una ronda de clarificación estructurada antes de generar un Research Brief formal. Al igual que el modo collaborative_planning=True de Gemini Deep Research, el motor expone el plan propuesto y suspende la ejecución en una compuerta de aprobación humana sin retener memoria ni CPU activa hasta recibir confirmación.
Descomposición en subpreguntas y asignación de presupuesto: Un agente supervisor descompone el Research Brief en subpreguntas ortogonales —inspiradas en la exploración multiperspectiva de Stanford STORM— y decide cuándo paralelizar en subagentes con contexto aislado y cuándo mantener un hilo único para evitar sobrecarga de coordinación. Cada subpregunta recibe un tope de consultas, páginas y tokens.
Búsqueda multi-backend y expansión adaptativa: Los subagentes ejecutan búsquedas en paralelo sobre buscadores web (Google Search, Tavily) y fuentes privadas conectadas por Model Context Protocol (MCP). Si una subpregunta exige enumeraciones completas o tablas dispersas —donde fallan los agentes que se detienen en el primer resultado plausible, según muestra DeepSearchQA—, el subagente reformula consultas hasta agotar su presupuesto o cubrir las restricciones.
Apertura y renderizado escalonado: Un enrutador de captura intenta primero descarga HTTP ligera para páginas estáticas y escala a un navegador Chromium headless mediante Crawl4AI únicamente cuando detecta contenido dependiente de JavaScript o cuerpos truncados. La carga bruta (HTML, PDF o JSON) se guarda de forma inmutable antes del parseo para preservar evidencia frente a futuras modificaciones o caídas del sitio origen.
Extracción estructurada y puntuación de calidad: Un extractor de alto rendimiento basado en rs-trafilatura (o Trafilatura estándar) elimina navegación y bloques promocionales, clasifica el tipo de página (article, documentation, forum, product) y calcula una puntuación de confianza entre 0.0 y 1.0. Las páginas con puntuación inferior a 0.80 —cerca del 8% de las URLs según evaluaciones de los autores de rs-trafilatura sobre el benchmark WCXB— se derivan automáticamente a un extractor de respaldo neuronal o multimodal.
Deduplicación canónica y agrupación de ecos mediáticos: Los textos limpios atraviesan un embudo de normalización de URL, hash exacto SHA-256 y firmas MinHash con LSH (complementadas con SimHash) para agrupar republicaciones de agencias y espejos en un único clúster canónico, evitando contar diez copias de una misma nota como diez fuentes independientes.
Extracción de hallazgos y descomposición en afirmaciones atómicas: Siguiendo el enfoque de FActScore y SAFE, un modelo extractor transforma los hallazgos de cada subagente en afirmaciones atómicas autocontenidas (sin anáforas ni dependencias de párrafo), ancladas mediante desplazamientos de caracteres a su artefacto limpio exacto.
Corroboración cruzada y verificación NLI: Cada afirmación relevante se evalúa primero contra los documentos ya capturados usando un verificador compacto estilo MiniCheck; cuando la evidencia local es insuficiente o proviene de un único clúster de baja autoridad, se activa un bucle de búsqueda externa estilo SAFE hasta confirmar respaldo independiente o marcar la afirmación como no verificada.
Detección y resolución de contradicciones: Un verificador de inferencia de lenguaje natural (NLI) junto con comparadores deterministas de cifras y fechas agrupa afirmaciones que comparten entidad y atributo, detecta conflictos entre clústeres independientes y registra grupos de contradicción explícitos para que no queden promediados ni ocultos.
Redacción en un solo paso y anclaje estricto de citas: Adoptando la lección de Open Deep Research contra la redacción paralela incoherente, un único agente redactor sintetiza el informe completo leyendo exclusivamente el grafo de afirmaciones verificadas, sus representantes de clúster y la tabla de contradicciones, emitiendo citas enlazadas a identificadores claim_id.
Validación post-generación y exportación multimodal: Un validador automático verifica que toda aseveración fáctica del borrador remita a un claim_id respaldado antes de liberar el resultado. Finalmente, el sistema exporta el informe en Markdown con citas ancladas, JSON auditable del grafo completo, PDF y gráficos generados mediante ejecución aislada de código.

## 2. Modelo de datos para el ledger y la trazabilidad

Para soportar auditoría forense y evitar el límite de 2 MB por carga útil de Temporal (4 MB por petición gRPC), el estado autoritativo de negocio reside en cinco tablas de PostgreSQL (jobs, sources, artifacts, claims y usage) respaldadas por almacenamiento de objetos S3/MinIO para binarios y textos completos. Entre actividades de orquestación solo viajan identificadores UUID y hashes SHA-256.
CREATE TABLE jobs (
    job_id UUID PRIMARY KEY,
    parent_job_id UUID REFERENCES jobs(job_id),
    temporal_workflow_id TEXT NOT NULL,
    temporal_run_id TEXT NOT NULL,
    user_query TEXT NOT NULL,
    research_brief JSONB,
    plan_version INT NOT NULL DEFAULT 1,
    status TEXT NOT NULL,
    config_snapshot JSONB NOT NULL,
    budget_limits JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE artifacts (
    artifact_id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs(job_id),
    artifact_type TEXT NOT NULL, -- raw_html | clean_md | pdf | chart_png | final_report | eval_trace
    content_sha256 CHAR(64) NOT NULL,
    storage_uri TEXT NOT NULL,
    byte_size BIGINT NOT NULL,
    mime_type TEXT NOT NULL,
    extractor_meta JSONB, -- e.g. {"engine":"rs-trafilatura","quality":0.92,"page_type":"article"}
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (job_id, content_sha256, artifact_type)
);

CREATE TABLE sources (
    source_id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs(job_id),
    canonical_cluster_id UUID NOT NULL,
    is_cluster_representative BOOLEAN NOT NULL DEFAULT false,
    raw_url TEXT NOT NULL,
    canonical_url TEXT NOT NULL,
    domain TEXT NOT NULL,
    authority_tier TEXT NOT NULL, -- primary_official | peer_reviewed | wire_media | secondary_blog | unknown
    minhash_sig BYTEA, -- 126 x uint64 (1008 bytes)
    simhash_64 BIGINT,
    raw_artifact_id UUID REFERENCES artifacts(artifact_id),
    clean_artifact_id UUID REFERENCES artifacts(artifact_id),
    http_status INT,
    fetch_method TEXT NOT NULL, -- http_static | crawl4ai_js | mcp_private | file_upload
    published_at TIMESTAMPTZ,
    fetched_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (job_id, canonical_url)
);

CREATE TABLE claims (
    claim_id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs(job_id),
    subquestion_id TEXT NOT NULL,
    atomic_text TEXT NOT NULL,
    subject_entity TEXT NOT NULL,
    claim_type TEXT NOT NULL, -- quantitative | temporal | causal | attributive | normative
    verification_status TEXT NOT NULL, -- pending | supported | partially_supported | contradicted | unverified | irrelevant
    confidence_score DOUBLE PRECISION NOT NULL CHECK (confidence_score >= 0.0 AND confidence_score <= 1.0),
    independent_cluster_count INT NOT NULL DEFAULT 0,
    supporting_evidence JSONB NOT NULL, -- [{"source_id":...,"cluster_id":...,"artifact_id":...,"span":[s,e],"nli_score":0.97}]
    contradicting_evidence JSONB NOT NULL DEFAULT '[]'::jsonb,
    contradiction_group_id UUID,
    verifier_model TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE usage (
    usage_id BIGSERIAL PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs(job_id),
    idempotency_key TEXT NOT NULL UNIQUE,
    stage TEXT NOT NULL, -- planning | search | extract | verify | write | chart
    agent_role TEXT NOT NULL,
    provider TEXT NOT NULL,
    model_id TEXT NOT NULL,
    input_tokens INT NOT NULL DEFAULT 0,
    cached_input_tokens INT NOT NULL DEFAULT 0,
    output_tokens INT NOT NULL DEFAULT 0,
    search_queries_count INT NOT NULL DEFAULT 0,
    pages_rendered_js INT NOT NULL DEFAULT 0,
    latency_ms INT NOT NULL DEFAULT 0,
    estimated_cost_usd NUMERIC(10, 6) NOT NULL DEFAULT 0,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
La siguiente tabla detalla las invariantes de integridad y el rol operativo de cada entidad dentro del ledger:

[TABLA]
Entidad | Clave de idempotencia / integridad | Relación de trazabilidad | Propósito operativo
jobs | job_id, (temporal_workflow_id, temporal_run_id) | Raíz del grafo; fija config_snapshot (modelos, prompts, parámetros LSH) | Controla presupuestos, aprobaciones humanas y reproducción determinista de corridas
artifacts | (job_id, content_sha256, artifact_type) | Referenciada desde sources y claims vía UUID y storage_uri | Almacena HTML crudo, Markdown limpio, PDFs y gráficos fuera de la memoria de Temporal
sources | (job_id, canonical_url) y canonical_cluster_id | Apunta a raw_artifact_id y clean_artifact_id | Separa fuentes primarias de ecos sindicados y registra método de captura y calidad
claims | claim_id vinculado a (artifact_id, span) | Agrega múltiples cluster_id independientes y contradiction_group_id | Unidad mínima verificable para NLI, conflictos y anclaje estricto de citas
usage | idempotency_key única por intento de actividad | Indexada por (job_id, stage) | Contabiliza tokens en caché, búsquedas, renderizados JS y costo USD frente a techos
[/TABLA]

El ejemplo siguiente ilustra un registro serializado de claims donde se distingue el respaldo de un documento oficial frente a un medio técnico independiente:
{
  "claim_id": "9f3c1e2a-4b11-4d88-9c31-0a7b2e881102",
  "job_id": "4c2d8100-7e12-4a9b-8e21-112233445566",
  "subquestion_id": "sq_02_tpu_v5p_specs",
  "atomic_text": "La TPU v5p de Google escala hasta 8,960 chips en un solo pod mediante interconexión OCS de 4,800 Gbps por chip.",
  "subject_entity": "Google TPU v5p",
  "claim_type": "quantitative",
  "verification_status": "supported",
  "confidence_score": 0.96,
  "independent_cluster_count": 2,
  "supporting_evidence": [
    {
      "source_id": "a1100001-0000-0000-0000-000000000001",
      "cluster_id": "c7000001-0000-0000-0000-000000000001",
      "artifact_id": "f8810001-0000-0000-0000-000000000001",
      "span": [1420, 1615],
      "nli_score": 0.98
    },
    {
      "source_id": "b2200009-0000-0000-0000-000000000009",
      "cluster_id": "c7010002-0000-0000-0000-000000000002",
      "artifact_id": "e9120009-0000-0000-0000-000000000009",
      "span": [410, 588],
      "nli_score": 0.94
    }
  ],
  "contradicting_evidence": [],
  "verifier_model": "minicheck-ft5-v1 + safe-cross-search"
}

## 3. Estados y transiciones

El ciclo de vida se estructura como una máquina de estados jerárquica: el estado del job gobierna el presupuesto global y las compuertas humanas, mientras sources y claims avanzan en paralelo dentro de actividades independientes e idempotentes. De este modo, el bloqueo de un dominio web por anti-bots no invalida el progreso acumulado del trabajo.

[TABLA]
Entidad | Estado | Transición válida hacia | Disparador / Condición de guarda
job | CREATED | SCOPING, FAILED | Recepción de consulta y validación inicial de presupuesto
job | SCOPING | AWAITING_CLARIFICATION, AWAITING_PLAN_APPROVAL, RESEARCHING | El clasificador detecta ambigüedad o la planificación colaborativa está habilitada
job | AWAITING_CLARIFICATION | SCOPING, CANCELLED | Llegada de Temporal Signal con respuesta del usuario o expiración de espera
job | AWAITING_PLAN_APPROVAL | RESEARCHING, SCOPING, CANCELLED | Signal de aprobación del plan, solicitud de refinamiento o cancelación
job | RESEARCHING | VERIFYING, DEGRADED_SYNTHESIS, FAILED | Finalización de subagentes, alcance del techo de usage o timeout global
job | VERIFYING | WRITING, RESEARCHING, DEGRADED_SYNTHESIS | Cobertura mínima alcanzada; regresa a RESEARCHING si faltan evidencias críticas
job | WRITING | VALIDATING_CITATIONS, FAILED | Borrador completo emitido en un solo paso con referencias a claim_id
job | VALIDATING_CITATIONS | COMPLETED, WRITING, DEGRADED_SYNTHESIS | Validación de 100% de afirmaciones citadas o reescritura de frases sin soporte
job | DEGRADED_SYNTHESIS | COMPLETED | Síntesis parcial etiquetada cuando expira el tiempo límite o fallan fuentes de cierre
source | DISCOVERED | FETCHING, DEDUP_SKIPPED | URL canónica ausente en la tabla sources del job
source | FETCHING | EXTRACTED, NEEDS_JS_FALLBACK, FETCH_FAILED | Descarga HTTP válida, shell JS vacío (< 200 caracteres útiles) o error HTTP
source | NEEDS_JS_FALLBACK | EXTRACTED, FETCH_FAILED | Renderizado mediante Crawl4AI y re-extracción
source | EXTRACTED | CLUSTERED, NEEDS_NEURAL_FALLBACK | Si extraction_quality ≥ 0.80 pasa a agrupación; si < 0.80 escala a respaldo neuronal
claim | PENDING | SUPPORTED, PARTIALLY_SUPPORTED, CONTRADICTED, UNVERIFIED, IRRELEVANT | Veredicto combinado de MiniCheck local, búsqueda SAFE y detección de conflictos
[/TABLA]


## 4. Estrategia de deduplicación canónica y agrupación de ecos mediáticos

En consultas sobre actualidad, mercados o tecnología, una nota de agencia suele republicarse en múltiples portales con cambios menores de titular o barras laterales distintas. Tratar cada URL como evidencia independiente distorsiona el grado de consenso. Para neutralizar estos ecos mediáticos sin incurrir en el costo GPU de vectorizar cada página rastreada, el motor aplica un embudo de cuatro capas.
En la primera capa, el normalizador de URL elimina parámetros de seguimiento (utm_*, fbclid, gclid), estandariza el esquema y resuelve redirecciones HTTP, extrayendo <link rel="canonical"> cuando apunta al mismo dominio registrable o a un enlace sindicado explícito. En la segunda capa, el sistema calcula el hash SHA-256 sobre el cuerpo limpio normalizado en minúsculas; las colisiones exactas se descartan inmediatamente antes de ejecutar algoritmos aproximados.
En la tercera capa se combinan MinHash + LSH como detector principal de sindicación y solapamiento parcial, y SimHash de 64 bits para variaciones localizadas. La literatura sobre detección de duplicados documenta que SimHash falla cuando los párrafos se reordenan y exige ponderación de tokens para que el texto repetitivo de plantilla no provoque fusiones falsas, mientras que MinHash sobre conjuntos de k-shingles es insensible al orden de los párrafos y estima de manera insesgada la similitud de Jaccard:
J(A, B) = \frac{|A \cap B|}{|A \cup B|}
Cada documento limpio se representa con k-shingles de palabras (por ejemplo, k = 3 a 5 palabras) y se comprime en una firma MinHash de M = 126 permutaciones (uint64, ~1 KB por documento) dividida en b = 18 bandas de r = 7 filas (18x7), configuración reportada en calibraciones de producción sobre artículos periodísticos como el punto óptimo frente a 20x6 (15% de falsos positivos) y 15x8 (93% de recall). La probabilidad de colisión en al menos una banda LSH para una similitud de Jaccard real s responde a la curva en S:
P(\text{candidato}) = 1 - (1 - s^r)^b
Con b = 18 y r = 7, el umbral de inflexión se ubica cerca de s = 0.66, capturando artículos sindicados que mantienen al menos dos tercios del texto base aun con entradillas locales. Los pares candidatos se verifican calculando Jaccard exacto en CPU y se agrupan mediante una estructura Union-Find bajo un mismo canonical_cluster_id. De manera complementaria, la firma SimHash de 64 bits ponderada por TF-IDF se indexa en k + 1 = 4 bloques permutados para detectar variantes con distancia de Hamming ≤ 3 en tiempo sublineal (ediciones mínimas de cifras o fechas).
En la cuarta capa, cada clúster designa un único registro con is_cluster_representative = true según esta precedencia: primero, documento primario oficial o preprint original; segundo, agencia originadora citada explícitamente mediante enlace en el cuerpo; tercero, fuente con fecha published_at más temprana y mayor extraction_quality. Todos los ecos permanecen auditables en sources, pero independent_cluster_count solo suma una unidad por cada canonical_cluster_id distinto.

## 5. Verificación de afirmaciones y detección de contradicciones

La precisión de citas de Gemini 2.5 Pro Deep Research se ubicó entre 78.30% y 81.44% en las evaluaciones de DeepResearch Bench, lo que implica cerca de una cita imprecisa por cada cinco afirmaciones respaldadas. Para elevar esa precisión por encima del 90% a bajo costo computacional, el motor combina verificación local rápida tipo MiniCheck con verificación abierta asistida por búsqueda tipo SAFE (Search-Augmented Factuality Evaluator).
Descomposición atómica y filtrado de relevancia: Siguiendo la metodología de FActScore y SAFE, un modelo liviano divide las notas de los subagentes en proposiciones atómicas autocontenidas y descarta juicios subjetivos no verificables, evitando uno de los modos de fallo documentados de SAFE al intentar verificar opiniones como hechos.
Verificación rápida contra artefactos anclados (MiniCheck): Toda afirmación que ya referencia un documento descargado se evalúa con un modelo compacto tipo MiniCheck-FT5 o MiniCheck-DBTA (flan-t5-large o deberta-v3-large ajustados sobre datos sintéticos con conjuntos de contraste y ANLI). El veredicto local asigna soporte cuando la probabilidad máxima de implicación textual max_j M(D_{i,j}, c_i) supera el umbral fijado; en el benchmark LLM-AGGREFACT, MiniCheck igualó el desempeño de GPT-4 a un costo aproximado 400 veces menor.
Corroboración externa adaptativa (bucle SAFE): Si la verificación local resulta ambigua o la afirmación solo cuenta con un clúster de baja autoridad (secondary_blog), un agente verificador ejecuta un bucle SAFE generando hasta 5 consultas independientes (3 resultados por consulta según la configuración evaluada en el estudio original), extrae las páginas y reevalúa hasta alcanzar independent_cluster_count ≥ 2 o marcarla UNVERIFIED. En el estudio de DeepMind sobre 16,011 hechos, SAFE logró un 72.0% de acuerdo con evaluadores humanos (acertando el 76% de los desacuerdos frente al 19% humano) a ~$0.19 por respuesta frente a $4.00 en evaluación humana.
Para la detección de contradicciones, las afirmaciones verificadas que comparten subject_entity y claim_type (quantitative, temporal o causal) se comparan por pares mediante un clasificador NLI de tres clases (entailment, neutral, contradiction) acompañado de validadores deterministas de unidades y fechas. Estos validadores distinguen explícitamente entre discrepancia real (dos fuentes oficiales con cifras o fechas incompatibles para el mismo evento) y progresión temporal coherente (por ejemplo, una nota de abril de 2025 anticipando disponibilidad próxima frente a una fuente de 2026 confirmando despliegue general). Ante un conflicto real entre clústeres independientes, el motor asigna un contradiction_group_id y obliga al redactor a exponer ambas posturas diferenciadas por nivel de autoridad (authority_tier).

## 6. Benchmark contra Gemini Deep Research

Una evaluación rigurosa frente a Gemini Deep Research debe separar calidad del informe (RACE), precisión y densidad de citas (FACT) y persistencia en recuperación de listas o hechos difíciles (DeepSearchQA y BrowseComp), manteniendo estricta homogeneidad de juez. Los mantenedores de DeepResearch Bench advierten explícitamente no comparar puntuaciones entre el paper original, el tablero retirado juzgado con Gemini-2.5-Pro (cerrado el 1 de junio de 2026) y el tablero vigente juzgado con GPT-5.5.
Laguna de evidencia pública: Hasta diciembre de 2026, los tableros independientes de DeepResearch Bench y DeepResearch Bench II reportan puntuaciones oficiales para Gemini 2.5 Pro Deep Research, pero no publican todavía resultados independientes para las variantes en vista previa de abril de 2026 (deep-research-preview-04-2026 y deep-research-max-preview-04-2026, construidas sobre Gemini 3.1 Pro). Para estas últimas, los únicos datos disponibles corresponden a estimaciones de costo/uso de Google AI Studio, puntuaciones del modelo base Gemini 3.1 Pro en BrowseComp (ficha de Google DeepMind) y evaluaciones externas de terceros o vendedores sobre subconjuntos de DeepSearchQA y DRACO.

[TABLA]
Sistema / Referencia | DeepResearch Bench RACE (juez GPT-5.5, nov 2026) | DeepResearch Bench RACE / FACT (paper ICLR 2026 y prelim.) | DeepResearch Bench II (130 tareas activas, nov 2026) | DRACO (evaluaciones externas / vendor) | DeepSearchQA / BrowseComp | Costo y latencia reportados
Gemini 2.5 Pro Deep Research | 49.98 | 49.71 RACE; 78.30% acc. citas; 165.34 citas efectivas (anchor prelim. citado en 48.88 / 81.44%) | Sin entrada publicada en tablero GPT-5.5 | 59.0% (100 tareas, juez Gemini-3-Pro, paper Perplexity) | — | Sustituido en API preview por serie 04-2026
Gemini Deep Research / Max (04-2026) y base Gemini 3.1 Pro | No publicado en tablero oficial | No publicado en tablero oficial | No publicado en tablero oficial | 54.7% para Gemini Deep Research (subconjunto de 10 tareas, juez GPT-5.2, run Hyperresearch) | Modelo base Gemini 3.1 Pro: 77% en DeepSearchQA (100 preg., run Parallel) y 85.9% en BrowseComp (ficha DeepMind) | Preview est.: ~3 (Standard, ~80 búsquedas) o ~7 (Max, ~160 búsquedas); ≤20 min típico, 60 min máx
OpenAI Deep Research (o3) | 47.84 | 46.45 RACE; 75.01% acc. citas; 39.79 citas efectivas | 43.12 | 52.1% (paper Perplexity); 55.2% (ChatGPT DR en run 10 tareas Hyperresearch) | 51.5% en BrowseComp (paper OpenAI) | $3.84/tarea medido en DSE-246 (mediana 257 s)
Perplexity Deep Research | 43.05 | 90.24% acc. citas (versión paper citada en evaluaciones) | 33.57 (Perplexity Research) | 70.5% (Opus 4.6, paper propio Perplexity) | 68% en DeepSearchQA (run Parallel) | 5.6 min promedio en DRB2-20 (sonar-deep-research)
Open Deep Research (LangChain) | 43.44 (puesto #6 el 2 ago 2025) | Referencia open-source configurable | — | — | — | ~100 por 100 ejemplos (~1.00/tarea según LLM)
Líderes vigentes (nov 2026) | 56.72 (cellcog-max sobre Opus 5.5) | — | 61.91 (Xiaoyi DeepResearch 7.0) | 77.7% (Hyperresearch Deep en run propio de 10 tareas) | 85% en DeepSearchQA (GPT-5.6 Sol PTC y Parallel Ultra2x) | 1,047.8 por 1,000 tareas en DeepSearchQA (run Parallel)
[/TABLA]

Nota de atribución: Las cifras de DRACO de Perplexity (70.5%) y Hyperresearch (77.7%), así como las de Parallel en DeepSearchQA (85%), provienen de reportes publicados por los propios proveedores; además, las muestras de 10 tareas conllevan alta varianza estadística.
Para comparar de manera reproducible nuestro motor frente a deep-research-max-preview-04-2026, la suite de evaluación interna ejecutará las 100 tareas de DeepResearch Bench, las 130 tareas activas de DeepResearch Bench II y una muestra estratificada de DeepSearchQA bajo las métricas siguientes:

[TABLA]
Métrica de benchmark | Definición / Protocolo de cálculo | Ancla Gemini Deep Research | Meta de diseño del motor
RACE Score relativo | S_final = S_int(R_tgt) / (S_int(R_tgt) + S_int(R_ref)) con juez fijado GPT-5.5 (71.33% acuerdo con expertos) | 49.98 (v. 2.5 Pro en tablero GPT-5.5) | ≥ 52.0
FACT Citation Accuracy y Densidad | Acc_t = N_{s,t} / N_{u,t} y promedio de citas verificablemente respaldadas por tarea | 78.30%–81.44% acc.; 165.34 citas efectivas | ≥ 92.0% acc. citas; ≥ 120 citas efectivas
Long-form Factuality (F1@K) | Protocolo SAFE sobre proposiciones atómicas con K = 64 (mediana) y K = 178 (máximo) | Sin cifra pública uniforme para v. 04-2026 | ≥ 0.88 en F1@64
Auditoría de contradicciones y ecos | % de conflictos primarios expuestos explícitamente y tasa de inflación por sindicación | No auditado externamente | ≥ 90% detección; ≤ 2% inflación por ecos
Costo y reproducibilidad (Replay) | USD promedio por tarea y % de coincidencia estructural al re-ejecutar sobre artifacts congelados | ~7.00 en modo Max (est. preview) | ≤ $2.50/tarea; 100% determinismo en replay
[/TABLA]


## 7. Manejo de errores, reintentos y checkpoints

Las tareas de investigación profunda suelen tardar hasta 20 minutos (con topes comerciales de hasta 60 minutos). Aunque LangGraph incluye checkpointers hacia PostgreSQL para guardar el estado entre nodos, su ejecución depende de un único proceso Python: si el contenedor cae durante una bifurcación paralela, el trabajo muere y requiere recuperación manual. Por otro lado, usar Temporal de forma aislada carece de primitivos nativos para estado agéntico y observabilidad de prompts.
La solución óptima combina ambos mundos mediante el paquete oficial temporalio[langgraph] (Temporal Python SDK 1.27.0+, Python 3.11+): el grafo de LangGraph define el razonamiento y las ramas paralelas dentro de un Workflow de Temporal estrictamente determinista (prohibiendo llamadas directas a LLMs, relojes datetime o generación de UUIDs en la función del workflow), mientras cada llamada externa (LLM, búsqueda, Crawl4AI, MiniCheck, S3) se ejecuta como una Activity de Temporal. Si un worker muere en mitad de la investigación, otro worker reconstruye el estado exacto reproduciendo la historia de eventos sin repetir llamadas LLM previas.

[TABLA]
Tipo de fallo | Capa responsable | Política de reintento / Timeout | Mecanismo de recuperación y degradación
Error 429 / 5xx en LLM o Search API | Temporal Activity (llm_call, web_search) | Backoff exponencial (inicial 2 s, factor 2.0, máx 60 s, 5 intentos) con jitter | En el cuarto fallo conmuta a proveedor secundario configurado en config_snapshot
Página SPA sin contenido en HTML estático | Activity extract_source + enrutador | Sin reintento estático; transición inmediata a NEEDS_JS_FALLBACK | Escala a Crawl4AI con Chromium headless (start_to_close_timeout = 30 s)
Bloqueo WAF / Captcha / Timeout de red | Activity fetch_crawl4ai | Máximo 2 reintentos rápidos (timeout 25 s), luego FETCH_FAILED | Registra causa en sources, evita reintentar el dominio y busca fuentes alternativas
Caída o OOM en pod de navegador o NLI | Temporal Server + Task Queues | heartbeat_timeout = 15 s en actividades largas | Reasignación automática a otro pod; el replay preserva sources y claims ya guardados
Carga útil superior a 2 MB en Temporal | Contrato de Activities | Validación de tamaño antes de retornar | Guarda el contenido en S3/PostgreSQL artifacts y retorna solo {artifact_id, sha256}
Espera humana en planificación colaborativa | Temporal Workflow (Signal) | Espera asíncrona configurable (p. ej., 72 h con consumo nulo de CPU) | Reanuda con el plan refinado o aplica política cancel/auto_approve al expirar
Agotamiento de presupuesto o historial extenso | Supervisor + Ledger usage | Chequeo de techo antes de cada ronda; Continue-As-New si historia > 10,000 eventos | Fuerza transición a DEGRADED_SYNTHESIS emitiendo informe parcial etiquetado con lo verificado
[/TABLA]

Para evitar duplicación de costos o filas ante reintentos tras fallos de red después de completar una operación, toda inserción en usage y artifacts usa la clave idempotente (temporal_workflow_id, activity_id, attempt) o restricciones UNIQUE sobre content_sha256.

## 8. Riesgos y mitigaciones

Operar un agente autónomo sobre la web abierta y repositorios corporativos vía MCP introduce riesgos de seguridad, fiabilidad y costos que deben mitigarse por diseño.
| Riesgo | Impacto y evidencia | Mitigación arquitectónica concreta | | :--- | :--- | :--- | | Inyección indirecta de prompts (IPI) | Documentos maliciosos o páginas web pueden insertar instrucciones ocultas para manipular el flujo o exfiltrar datos vía herramientas (como ilustra la vulnerabilidad crítica CVE-2025-32711, CVSS 9.3). | Implementar el patrón CaMeL de Google DeepMind —separando un modelo planificador privilegiado que nunca lee texto web sin procesar de lectores en cuarentena con políticas de flujo de capacidades; alcanzó 77% de tareas resueltas con seguridad demostrable en AgentDojo frente al 84% sin defensa—, reforzado con Spotlighting (delimitación estructural de texto no confiable) y bloqueo de invocación MCP desde subagentes web. | | Colapso de contexto y pérdida de restricciones | Al leer decenas de fuentes en una misma ventana, los agentes pierden condiciones iniciales y mezclan atributos entre entidades. | Aislar cada subpregunta en un subagente con memoria efímera propia, comprimir salidas en afirmaciones atómicas y ejecutar la redacción final en un solo paso sobre el ledger. | | Alucinación en redacción o sesgo de autoverificación | Incluso agentes comerciales avanzados como Gemini Deep Research Max pueden alucinar en síntesis, y un único LLM juez puede validar sus propios sesgos. | Bloquear la liberación del informe si el validador post-redacción detecta afirmaciones sin claim_id; separar modelos usando MiniCheck (familia DeBERTa/T5) y un verificador de familia distinta al modelo redactor. | | Sobregasto por sobre-investigación | Consultas simples pueden disparar bucles excesivos, acercándose a los techos de ~160 búsquedas y ~900k tokens (~7.00/tarea). | Enrutador inicial de complejidad (Fast, Standard, Deep); asignación escalonada de modelos por rol (modelos ligeros para extracción/resumen y modelos frontera solo en planificación y redacción); corte estricto consultando usage. | | Sesgo de cobertura por WAF y muros de pago | Los rastreadores sin credenciales fallan ante Cloudflare Turnstile o sitios con registro, sesgando el corpus hacia sitios permisivos. | Escalonamiento rs-trafilatura -> Crawl4AI -> conectores oficiales vía MCP, reportando explícitamente en source_coverage_gaps los dominios primarios inaccesibles. | | Pérdida de verificabilidad por enlaces rotos | Fuentes web eliminadas o editadas invalidan auditorías posteriores y degradan conjuntos de prueba. | Persistencia inmutable de raw_html, PDF y clean_md con hash SHA-256 en S3/MinIO al momento de captura. |

## 9. Diagrama textual de componentes

La arquitectura se organiza en cinco planos funcionales desacoplados que intercambian únicamente contratos tipados y referencias de artefactos por UUID, evitando el acoplamiento directo entre la interfaz multiusuario, la orquestación durable y los workers intensivos en CPU/GPU.
Plano Cliente (Aplicación Kotlin Multiplatform): Abarca Android, iOS, Desktop y Web; consume API REST y flujos Server-Sent Events (SSE), sincroniza una base local reactiva en SQLDelight para consulta sin conexión y renderiza el plan colaborativo, el estado por subpregunta, el visor de citas verificadas y la matriz de contradicciones.
Plano de Entrada y Streaming (API Gateway en Python FastAPI): Autentica solicitudes, valida presupuestos iniciales, lanza workflows en Temporal, reenvía aprobaciones y refinamientos como Temporal Signals y transmite eventos de progreso del ledger por SSE.
Plano de Orquestación Durable (Temporal Cluster + LangGraph Supervisor): Ejecuta de forma determinista el grafo de estados (Scope -> Plan Gate -> Parallel Subagents -> Verify -> Single-Shot Writer), administrando colas de tareas, fan-out paralelo, temporizadores y recuperaciones ante caídas.
Plano de Ejecución Especializada (Pools de Workers Python): Compuesto por cuatro grupos aislados: (a) Search & MCP Pool para motores web y conectores MCP privados; (b) Fetch & Extract Pool combinando rs-trafilatura en CPU con Crawl4AI sobre Chromium headless; (c) Dedup & NLI Verify Pool para MinHash/LSH, inferencia MiniCheck y verificaciones SAFE; y (d) Sandbox Code Pool para cálculos y gráficos exportables.
Plano de Datos y Ledger (PostgreSQL + S3/MinIO + Redis): PostgreSQL resguarda jobs, sources, claims, metadatos de artifacts y usage; S3/MinIO aloja binarios y textos completos; Redis opera como índice rápido de bandas LSH por job y bus pub/sub de eventos SSE.

[TABLA]
Componente origen | Componente destino | Protocolo / Canal | Carga intercambiada | Garantía operativa
Cliente KMP (Ktor) | API Gateway (FastAPI) | HTTPS REST + SSE (text/event-stream) | CreateJob, PlanSignal, deltas ThinkingSummary y actualizaciones de claims | Reconexión SSE con Last-Event-ID y persistencia local en SQLDelight
API Gateway | Temporal Cluster | gRPC (temporalio) | StartWorkflow, Signal(plan_feedback), Query(status) | Durabilidad en Event History; payloads acotados a ≤ 2 MB
LangGraph Workflow | Search & MCP Worker | Temporal Queue (io-search) | Subpreguntas, filtros de dominio y credenciales MCP | Backoff exponencial y registro de costos en usage
Search Worker | Fetch & Extract Worker | Temporal Queue (cpu-extract / js-browser) | URLs descubiertas; retorna {source_id, artifact_id, sha256, quality} | Escalado automático de rs-trafilatura a Crawl4AI si quality < 0.80 o JS vacío
Fetch Worker | Dedup & Verify Worker | Temporal Queue (nli-verify) | clean_artifact_id, firmas MinHash/SimHash y proposiciones atómicas | Clustering en canonical_cluster_id; veredictos MiniCheck + SAFE
Todos los Workers | PostgreSQL + S3/MinIO | SQL transaccional + S3 API | Binarios inmutables y registros de sources, claims, usage | Idempotencia estricta por idempotency_key y content_sha256
[/TABLA]


## 10. Recomendación de implementación en Kotlin Multiplatform y servicios Python

La frontera tecnológica óptima separa la experiencia de usuario y auditoría local en Kotlin Multiplatform (KMP) del plano de orquestación agéntica y cómputo NLP en Python, aprovechando en este último el ecosistema nativo de LangGraph, Temporal SDK, rs-trafilatura, Crawl4AI y PyTorch/Transformers.
En el módulo compartido KMP (shared), se recomienda seguir una arquitectura offline-first con cuatro capas estrictamente separadas (DTOs de red con kotlinx.serialization, entidades SQLDelight, modelos de dominio y modelos de estado UI expuestos vía StateFlow), manteniendo el repositorio como única fuente de verdad. SQLDelight genera APIs Kotlin con validación en tiempo de compilación directamente sobre SQL, permitiendo inspeccionar de forma reactiva y sin conexión el grafo completo de claims, navegar hasta el fragmento fuente o filtrar contradicciones. El cliente de red se implementa con Ktor Client consumiendo el flujo SSE de FastAPI.
// shared/src/commonMain/sqldelight/com/research/ledger/ClaimsLedger.sq
CREATE TABLE local_claim (
    claim_id TEXT NOT NULL PRIMARY KEY,
    job_id TEXT NOT NULL,
    atomic_text TEXT NOT NULL,
    verification_status TEXT NOT NULL,
    confidence_score REAL NOT NULL,
    independent_cluster_count INTEGER NOT NULL,
    supporting_evidence_json TEXT NOT NULL,
    contradicting_evidence_json TEXT NOT NULL
);

selectContradictedClaims:
SELECT * FROM local_claim
WHERE job_id = :jobId AND verification_status = 'CONTRADICTED'
ORDER BY confidence_score DESC;
En el backend Python (servicios sobre Python 3.11+ empaquetados con uv), conviene desplegar tres servicios desacoplados en lugar de un servidor monolítico:
API Gateway (api-gateway, FastAPI): Expone creación de trabajos, envío de señales de planificación colaborativa y streaming SSE de progreso y deltas del ledger, manteniendo aislamiento frente a los tiempos largos de los workers.
Servicio Orquestador (orchestrator-worker, temporalio[langgraph]): Aloja el StateGraph de LangGraph dentro de Workflows de Temporal, gestionando el supervisor de subpreguntas, los puntos interrupt() de aprobación y la síntesis final en un solo paso.
Workers Especializados (extractor-worker y verifier-worker): Escalan independientemente según su perfil de carga; el primero combina rs-trafilatura (reportado en 44 ms/página en su benchmark Rust/PyO3 frente a 94 ms/página en Trafilatura Python, aunque Trafilatura 2.3.0 alcanza 0.926 de F-Score en su propia evaluación sobre 990 documentos) con pods acotados de Crawl4AI; el segundo ejecuta MinHash LSH, MiniCheck-FT5/MiniCheck-DBTA y el bucle de verificación web SAFE.
# verifier_worker/activities.py (contrato de Activity idempotente)
from temporalio import activity

@activity.defn
async def verify_claim_activity(payload: dict) -> dict:
    # 1. Obtiene texto limpio desde S3/Postgres por clean_artifact_id (evita limite 2 MB de Temporal)
    # 2. Evalua entailment local con MiniCheck-FT5 sobre fragmentos anclados
    # 3. Si el score es ambiguo o independent_cluster_count < 2, ejecuta bucle SAFE (max 5 queries)
    # 4. Persiste veredicto en `claims` y consumo en `usage` usando idempotency_key
    return {
        "claim_id": payload["claim_id"],
        "verification_status": "supported",
        "independent_cluster_count": 2,
    }
Como secuencia de implementación, conviene construir primero el núcleo Python durable (PostgreSQL + Temporal + rs-trafilatura + verificador MiniCheck/SAFE) y calibrarlo desde la primera semana contra 20 tareas piloto de DeepResearch Bench y DeepSearchQA para medir RACE, FACT y costo por corrida antes de conectar la aplicación KMP con SQLDelight y el visor de auditoría de citas.

## Fuentes citadas

1. Open Deep Research - LangChain, https://www.langchain.com/blog/open-deep-research 2. Temporal's LangGraph Plugin adds Durable Execution, https://temporal.io/blog/temporal-langgraph-plugin-durable-execution 3. Building Durable AI Agents with Temporal and LangGraph | tekko.id, https://tekko.id/en/blog/building-durable-ai-agents-with-temporal-and-langgraph 4. Gemini Deep Research agent - Gemini API - Google AI Studio, https://aistudio.google.com/docs/deep-research 5. Deep Research Max: a step change for autonomous research agents, https://blog.google/innovation-and-ai/models-and-research/gemini-models/next-generation-gemini-deep-research/ 6. MiniCheck: Efficient Fact-Checking of LLMs on Grounding Documents, https://aclanthology.org/2024.emnlp-main.499.pdf 7. Temporal.io Tutorial — Durable Execution for Autonomous AI Agents, https://aiagent.org/tutorials/temporal 8. Trafilatura vs Crawl4AI: Which Web Scraper to Use | SCAND, https://scand.com/company/blog/trafilatura-vs-crawl4ai/ 9. Google Gemini Deep Research Max: The Best AI Research Agent, https://www.mindstudio.ai/blog/google-gemini-deep-research-max-api-review 10. Primers • Factuality in LLMs - aman.ai, https://aman.ai/primers/ai/factuality-in-LLMs/ 11. Building Enterprise Deep Research Agents with LangChain's Open, https://medium.com/@tuhinsharma121/building-enterprise-deep-research-agents-with-langchains-open-deep-research-63e7cdb80a58 12. What Is SAFE? Google deep mind's llm fact-checking agent - Kore.ai, https://www.kore.ai/blog/agentic-search-augmented-factuality-evaluator-safe-for-llms-clo26 13. SimHash vs MinHash for Textual Near-Duplicates, https://www.ediscovery-automation.org/deduplication-family-grouping/near-duplicate-detection/simhash-vs-minhash-for-textual-near-dupes/ 14. Four Open-Source Deep Research Agents, Tested Honestly, https://www.digitalapplied.com/blog/open-source-deep-research-agents-2026-guide 15. Building Multi-Agent Applications with Deep Agents - LangChain, https://www.langchain.com/blog/building-multi-agent-applications-with-deep-agents 16. GitHub - langchain-ai/open_deep_research, https://github.com/langchain-ai/open_deep_research 17. DeepSearchQA Benchmark: How Deep Research Agents Are Scored, https://parallel.ai/articles/deepsearchqa-benchmark 18. How to Use rs-trafilatura with crawl4ai - DEV Community, https://dev.to/murroughfoley/how-to-use-rs-trafilatura-with-crawl4ai-3nfd 19. Python bindings for rs-trafilatura: fast web content extraction ... - GitHub, https://github.com/Murrough-Foley/rs-trafilatura-python 20. Implementing MinHash LSH at Scale - DEV Community, https://dev.to/schiffer_kate_18420bf9766/my-battle-against-training-data-duplicates-implementing-minhash-lsh-at-scale-3nab 21. MinHash Deduplication Overview - Emergent Mind, https://www.emergentmind.com/topics/minhash-deduplication 22. FactScore: Fine-grained Atomic Evaluation of Factual Precision in, https://ai.meta.com/research/publications/factscore-fine-grained-atomic-evaluation-of-factual-precision-in-long-form-text-generation/ 23. Long-form factuality in large language models - arXiv, https://arxiv.org/pdf/2403.18802 24. Long-form factuality in large language models | alphaXiv, https://alphaxiv.org/paper/2403.18802 25. LangGraph vs Temporal: AI Agent Orchestration Compared, https://www.langchain.com/resources/langgraph-vs-temporal 26. Durable Execution for AI Agents: State, Checkpointing, Retries and, https://dev.to/serifcolakel/durable-execution-for-ai-agents-state-checkpointing-retries-and-human-in-the-loop-99f 27. MinHash LSH in Milvus: The Secret Weapon for Fighting Duplicates, https://milvus.io/blog/minhash-lsh-in-milvus-the-secret-weapon-for-fighting-duplicates-in-llm-training-data.md 28. near-duplicate detection at scale with MinHash and SimHash, https://articles.jroakes.com/posts/simhash-minhash 29. How to Evaluate Deep Research Agents: RACE and FACT | AI Evals, https://www.aievals.co/task-types/deep-research-agents 30. DEEPRESEARCH BENCH:ACOMPREHENSIVE BENCHMARK, https://proceedings.iclr.cc/paper_files/paper/2026/file/465f22be10e07b301c6ed58f0472f704-Paper-Conference.pdf 31. Long-form factuality in large language models - OpenReview, https://openreview.net/forum?id=4M9f8VMt2C 32. interactions-deep-research-getting-started.ipynb - GitHub, https://github.com/philschmid/gemini-samples/blob/main/examples/interactions-deep-research-getting-started.ipynb 33. 1 on DeepResearch Bench (October 2026) - CellCog, https://cellcog.ai/benchmarks 34. Gemini 3.1 Pro - Model Card - Google DeepMind, https://deepmind.google/models/model-cards/gemini-3-1-pro/ 35. Best Deep Research AI: DRACO Leaderboard and Guide, https://bestdeepresearchai.com/ 36. Why Prompt Injection Is So Hard to Fix | by Saurabh Singh - Medium, https://medium.com/@sausi/why-prompt-injection-is-so-hard-to-fix-af4b30d9956a 37. [2503.18813] Defeating Prompt Injections by Design - arXiv, https://arxiv.org/abs/2503.18813 38. Prompt Injection: Attacks on LLMs and Defenses | Ultralytics, https://www.ultralytics.com/glossary/prompt-injection 39. The Honest Benchmark: Firecrawl vs Crawl4AI vs fastCRW (2026), https://fastcrw.com/benchmarks 40. Building an Offline-First Architecture with SQLDelight in Kotlin, https://medium.com/@kaushikkumarlabs/building-an-offline-first-architecture-with-sqldelight-in-kotlin-multiplatform-48f2050e7ab8 41. [TUTORIAL] KTOR with KOTLIN MULTIPLATFORM - Consume APIs, https://www.youtube.com/watch?v=cf0lnsL2Myg 42. Benchmarks and evaluation — Trafilatura 2.3.1 documentation, https://trafilatura.readthedocs.io/en/latest/evaluation.html 43. Modular Implementation of Search-Augmented Factuality Evaluator, https://github.com/google-deepmind/long-form-factuality/issues/20
