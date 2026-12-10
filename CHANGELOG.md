# Changelog

Todos los cambios importantes de este proyecto se documentan aquí.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y el versionado sigue [SemVer](https://semver.org/lang/es/).

## [Unreleased]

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
