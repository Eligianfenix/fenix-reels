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

## 10. Pendientes

- Definir proveedores de búsqueda iniciales.
- Implementar el ledger.
- Implementar claims.
- Implementar el benchmark.
- Integrar los informes de Gemini.
