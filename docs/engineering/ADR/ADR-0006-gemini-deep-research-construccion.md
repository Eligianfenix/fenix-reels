# ADR-0006 — Gemini Deep Research como herramienta de construcción

## Contexto
El titular puede ejecutar Gemini Deep Research manualmente y enviar resultados por el bot.

## Decisión
Gemini Deep Research no es runtime. Se usa durante la construcción para diseñar, comparar y mejorar. Los informes se guardan en `docs/deep-research/reports/`.

## Consecuencias
- No dependemos de su cuota en producción.
- Los prompts se versionan.
- Los informes son insumo de diseño.
