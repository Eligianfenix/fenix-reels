# Motor de investigación profunda

## 1. Objetivo

Producir investigaciones con fuentes verificables, ledger persistente y claims trazables. El resultado debe ser comparable o mejor que Gemini Deep Research en reproducibilidad y auditoría, aunque el texto final sea similar.

## 2. Pipeline

1. **Planificación:** descomponer la pregunta en subpreguntas.
2. **Descubrimiento:** buscar en múltiples fuentes.
3. **Apertura:** intentar abrir cada URL.
4. **Extracción:** convertir a texto limpio.
5. **Deduplicación:** URL canónica + `dedup_key`.
6. **Corroboración:** al menos dos dominios independientes para hechos.
7. **Claims:** vincular afirmaciones a fuentes.
8. **Contradicciones:** detectar y registrar.
9. **Redacción:** informe con citas.
10. **Exportación:** Markdown, PDF, JSON, CSV.

## 3. Ledger

### Estados

- `discovered`
- `open_attempted`
- `opened`
- `useful`
- `discarded`
- `inaccessible`

### Campos

- `original_url`
- `canonical_url`
- `final_url`
- `domain`
- `title`
- `publisher`
- `status`
- `dedup_key`
- `upstream_source_id`
- `evidence_note`
- `retrieved_at`

### Reglas

- El modelo no cuenta fuentes.
- El conteo se hace por SQL.
- Las URLs duplicadas no aumentan el conteo.
- Los ecos mediáticos se agrupan por `upstream_source_id`.
- Las fuentes inaccesibles se registran con motivo.

## 4. Claims

Cada afirmación tiene:

- `claim_id`
- `texto`
- `source_ids`
- `confianza`: confirmed, raw, hypothesis, contested, unknown
- `contradicciones`
- `vacío`

El redactor solo puede afirmar lo que tiene fuente. Si no hay fuente, se marca como vacío.

## 5. Corroboración

- `confirmed`: dos dominios independientes.
- `raw`: una fuente.
- `hypothesis`: inferencia.
- `contested`: fuentes contradictorias.
- `unknown`: sin evidencia.

## 6. Búsqueda y crawl

- SearXNG.
- Exa.
- Tavily.
- Jina Reader.
- Crawl4AI.
- Browser Use para JavaScript.
- Playwright para casos difíciles.

## 7. Benchmark vs. Gemini Deep Research

Conjunto de 10 preguntas:

- 3 de noticias locales.
- 2 de política.
- 2 técnicas.
- 2 académicas.
- 1 de verificación de datos.

Métricas:

- Cobertura de subpreguntas.
- Fuentes únicas.
- Dominios independientes.
- Citas correctas.
- Claims sin fuente.
- Contradicciones detectadas.
- Latencia.
- Costo.

Objetivo:

- Igualar o superar la trazabilidad.
- No necesariamente igualar la prosa.
- Documentar diferencias.

## 8. Gemini Deep Research como herramienta de construcción

- No es runtime.
- El titular lo ejecuta.
- El resultado se guarda en `docs/deep-research/reports/`.
- Se usa para diseñar, comparar y mejorar.

## 9. UI

- Pregunta.
- Plan.
- Fuentes.
- Ledger.
- Claims.
- Informe.
- Exportación.
- Comparación.

## 10. Aportes del informe de deep research (2026-12-10)

El informe `2026-12-10_motor-deep-research.md` propone una arquitectura más rigurosa. Adoptamos lo siguiente.

### 10.1 Artefactos inmutables

Cada captura se guarda como artefacto:

- `raw_html`
- `clean_md`
- `pdf`
- `chart_png`
- `final_report`
- `eval_trace`

Cada artefacto tiene:

- `sha256`
- `storage_uri`
- `byte_size`
- `mime_type`
- `extractor_meta`

El ledger referencia artefactos por UUID/hash, no por texto inline.

### 10.2 Clusters y deduplicación

- Normalización de URL.
- Hash SHA-256 del cuerpo limpio.
- MinHash + LSH para sindicación.
- SimHash para variaciones locales.
- Union-Find para `canonical_cluster_id`.
- Un representante por cluster.
- `independent_cluster_count` solo cuenta clusters distintos.

Configuración sugerida por el informe:

- k-shingles de 3–5 palabras.
- MinHash de 126 permutaciones.
- 18 bandas × 7 filas.
- Umbral de Jaccard ~0,66.

### 10.3 Claims atómicas

Cada claim tiene:

- `subquestion_id`
- `atomic_text`
- `subject_entity`
- `claim_type`: quantitative, temporal, causal, attributive, normative
- `verification_status`: pending, supported, partially_supported, contradicted, unverified, irrelevant
- `confidence_score`
- `independent_cluster_count`
- `supporting_evidence`
- `contradicting_evidence`
- `contradiction_group_id`
- `verifier_model`

### 10.4 Verificación NLI

- Separar redacción de verificación.
- Usar un verificador de familia distinta al redactor.
- MiniCheck/SAFE como referencia.
- Si no hay soporte, no se publica la afirmación.
- Detectar contradicciones y vacíos.

### 10.5 Estados

Job:

- CREATED
- SCOPING
- AWAITING_CLARIFICATION
- AWAITING_PLAN_APPROVAL
- RESEARCHING
- VERIFYING
- WRITING
- VALIDATING_CITATIONS
- DEGRADED_SYNTHESIS
- COMPLETED
- FAILED

Source:

- DISCOVERED
- FETCHING
- EXTRACTED
- NEEDS_JS_FALLBACK
- CLUSTERED
- FETCH_FAILED

Claim:

- PENDING
- SUPPORTED
- PARTIALLY_SUPPORTED
- CONTRADICTED
- UNVERIFIED
- IRRELEVANT

### 10.6 Benchmark

El informe propone:

- DeepResearch Bench (100 tareas).
- DeepResearch Bench II (130 tareas).
- DeepSearchQA.
- RACE, FACT, F1@K, contradicciones, costo y replay.

Para nuestra primera etapa:

- 10–20 tareas piloto.
- Métricas de citas, fuentes únicas, contradicciones y costo.
- Juez fijo y rúbrica versionada.
- No comparar contra tableros con jueces distintos.

### 10.7 Frontera KMP + Python

- KMP: cliente, UI, SQLDelight, visor de ledger, offline.
- Python: orquestación, extracción, deduplicación, NLI, benchmark.
- API REST + SSE.
- El cliente no ejecuta NLP pesado.

### 10.8 Backend

- Local: SQLite WAL + archivos.
- Servidor: PostgreSQL + S3/MinIO + Redis.
- Temporal/LangGraph opcional cuando el volumen lo justifique.
- Idempotencia por `idempotency_key` y `content_sha256`.

## 11. Pendientes

- Definir proveedores de búsqueda iniciales.
- Implementar el ledger.
- Implementar claims.
- Implementar el benchmark.
- Integrar los informes de Gemini.
- Implementar artefactos inmutables.
- Implementar clusters.
- Implementar NLI.
- Definir el conjunto piloto de benchmark.
