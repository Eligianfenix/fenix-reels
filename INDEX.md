# Índice — Fénix Reels

Este archivo es el punto de entrada. Si sos un agente o una persona nueva en el proyecto, leé en este orden.

## 1. Documentos principales

| Documento | Para qué |
|---|---|
| [`README.md`](README.md) | Qué es el proyecto y cómo está organizado |
| [`AGENTS.md`](AGENTS.md) | Reglas obligatorias para agentes y colaboradores |
| [`docs/plan/ANALISIS_UNIFICADO.md`](docs/plan/ANALISIS_UNIFICADO.md) | Análisis y verificación de los informes base |
| [`docs/plan/MASTER_PLAN.md`](docs/plan/MASTER_PLAN.md) | Plan completo, decisiones y arquitectura |
| [`docs/plan/MILESTONES.md`](docs/plan/MILESTONES.md) | Hitos, entregables y criterios de aceptación |
| [`docs/plan/RISKS.md`](docs/plan/RISKS.md) | Riesgos y mitigaciones |
| [`docs/plan/COSTS.md`](docs/plan/COSTS.md) | Costos, límites y reglas de gasto |
| [`ROADMAP.md`](ROADMAP.md) | Roadmap resumido |
| [`CHANGELOG.md`](CHANGELOG.md) | Cambios por versión |
| [`VERSION`](VERSION) | Versión actual |

## 2. Ingeniería

| Documento | Tema |
|---|---|
| [`docs/engineering/BUILD.md`](docs/engineering/BUILD.md) | Build y estado de implementación |
| [`docs/engineering/REVIEW_2026-12-10.md`](docs/engineering/REVIEW_2026-12-10.md) | Revisión técnica y correcciones |
| [`docs/engineering/ARCHITECTURE.md`](docs/engineering/ARCHITECTURE.md) | Arquitectura general |
| [`docs/engineering/DATA_MODEL.md`](docs/engineering/DATA_MODEL.md) | Modelo de datos |
| [`docs/engineering/CHANNELS.md`](docs/engineering/CHANNELS.md) | Cuentas, líneas editoriales y canales |
| [`docs/engineering/CATEGORIES.md`](docs/engineering/CATEGORIES.md) | Categorías dinámicas desde la app |
| [`docs/engineering/LINK_INGESTION.md`](docs/engineering/LINK_INGESTION.md) | Ingesta de enlaces y contenido de terceros |
| [`docs/engineering/CHAT_UX.md`](docs/engineering/CHAT_UX.md) | Chat-first, `@`, menú `+`, adjuntos y sidebar |
| [`docs/engineering/USAGE_MONITOR.md`](docs/engineering/USAGE_MONITOR.md) | Panel de uso e infraestructura |
| [`docs/engineering/SKILLS.md`](docs/engineering/SKILLS.md) | Skills, invocación y autorización |
| [`docs/engineering/MODELS.md`](docs/engineering/MODELS.md) | Modelos de chat y prioridad |
| [`docs/engineering/ARTIFACTS.md`](docs/engineering/ARTIFACTS.md) | Artefactos y acciones en el chat |
| [`docs/engineering/PERSISTENCE.md`](docs/engineering/PERSISTENCE.md) | Esquema, repositorios y flujo de persistencia |
| [`docs/engineering/PROVIDER_ROUTER.md`](docs/engineering/PROVIDER_ROUTER.md) | Router, cuotas, claves y orquestación |
| [`docs/engineering/RESEARCH_ENGINE.md`](docs/engineering/RESEARCH_ENGINE.md) | Motor de investigación y ledger |
| [`docs/engineering/VIDEO_PIPELINE.md`](docs/engineering/VIDEO_PIPELINE.md) | Pipeline de video |
| [`docs/engineering/SKILLS.md`](docs/engineering/SKILLS.md) | Skills y adaptadores |
| [`docs/engineering/MEDIA_SERVER.md`](docs/engineering/MEDIA_SERVER.md) | HLS/M3U/VOD y entrega |
| [`docs/engineering/SECURITY.md`](docs/engineering/SECURITY.md) | Seguridad y claves |
| [`docs/engineering/DESKTOP.md`](docs/engineering/DESKTOP.md) | App Linux |
| [`docs/engineering/ANDROID.md`](docs/engineering/ANDROID.md) | App Android |
| [`docs/engineering/OPERATIONS.md`](docs/engineering/OPERATIONS.md) | Operación y mantenimiento |
| [`docs/engineering/TESTING.md`](docs/engineering/TESTING.md) | Pruebas y QA |
| [`docs/engineering/ADR/README.md`](docs/engineering/ADR/README.md) | Decisiones de arquitectura |

## 3. Deep Research

| Documento | Tema |
|---|---|
| [`docs/deep-research/README.md`](docs/deep-research/README.md) | Cómo usamos Gemini Deep Research |
| [`docs/deep-research/prompts/`](docs/deep-research/prompts/) | Prompts para que el titular ejecute en Gemini |
| [`docs/deep-research/reports/`](docs/deep-research/reports/) | Informes recibidos |
| [`docs/deep-research/templates/GEMINI_REPORT_TEMPLATE.md`](docs/deep-research/templates/GEMINI_REPORT_TEMPLATE.md) | Plantilla de informe |

## 4. Versionado

| Documento | Tema |
|---|---|
| [`docs/versioning/VERSIONING.md`](docs/versioning/VERSIONING.md) | Política de versionado |
| [`docs/versioning/SEMVER.md`](docs/versioning/SEMVER.md) | Uso de SemVer |
| [`docs/versioning/RELEASES.md`](docs/versioning/RELEASES.md) | Proceso de release |
| [`docs/versioning/CHANGELOG_POLICY.md`](docs/versioning/CHANGELOG_POLICY.md) | Cómo escribir el changelog |

## 5. Estado actual

- [x] Definición de arquitectura y stack.
- [x] Estructura de carpetas y documentación base.
- [x] Decisiones iniciales (ADR).
- [ ] Hito 0: fundaciones de código.
- [ ] Hito 1: router/orquestador.
- [ ] Hito 2: investigación.
- [ ] Hito 3: noticias y humor.
- [ ] Hito 4: video avanzado.
- [ ] Hito 5: política y reacción.
- [ ] Hito 6: Android.
- [ ] Hito 7: workers remotos y automatización.
- [ ] Hito 8: productización.

## 6. Próximo paso

Abrir [`docs/plan/MILESTONES.md`](docs/plan/MILESTONES.md) y ejecutar el **Hito 0**.
