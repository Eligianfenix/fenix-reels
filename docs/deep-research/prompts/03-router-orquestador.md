# Prompt 03 — Router y orquestador

## Objetivo
Diseñar el router multimodal con intención, 3 claves por proveedor y cuotas.

## Prompt
Actuá como arquitecto de plataformas de IA. Diseñá un router/orquestador multimodal para una app de producción audiovisual. Requisitos:

1. Primera capa: LLM nativa/local o free para interpretar intención y armar un plan JSON.
2. Segunda capa: router de ejecución por capacidad, calidad, cuota, salud y costo.
3. Hasta 3 API keys por proveedor, con prioridad, rotación, cooldown y cuota por clave.
4. Tipos de cuota: `renewable_free`, `limited_free` (tiempo desconocido), `trial` (una vez), `paid`, `sponsor`.
5. Relays aceptados; no se asume identidad del modelo.
6. Registro real de uso: tokens, latencia, costo, errores.
7. Fallback y reactivación de tareas con checkpoints.
8. Sin modelos hardcodeados.
9. Dashboard de cuotas y costos.
10. Esquema de datos y algoritmo de selección.

Devolvé un diseño implementable, con tablas, pseudocódigo y riesgos.
