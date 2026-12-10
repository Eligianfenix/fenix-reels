# Gemini Deep Research — uso durante la construcción

Gemini Deep Research es una **herramienta de construcción**, no parte del sistema en producción.

## Flujo

1. El agente detecta que necesita un informe.
2. Prepara un prompt desde `prompts/`.
3. El titular ejecuta el prompt en Gemini Deep Research.
4. El titular envía el resultado por el bot de Telegram.
5. El agente guarda el informe en `reports/` con fecha y tema.
6. El agente usa el informe para diseñar, comparar o mejorar.

## Reglas

- No se llama a Gemini desde la app.
- No se depende de su cuota en producción.
- Los informes se versionan.
- Los prompts se mejoran con el tiempo.
- Los informes pueden citarse en ADRs y documentos de ingeniería.

## Nombres de archivo

`reports/YYYY-MM-DD_<tema>.md`

Ejemplo: `reports/2026-12-11_deep-research-engine.md`
