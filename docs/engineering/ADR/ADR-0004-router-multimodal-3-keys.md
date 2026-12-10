# ADR-0004 — Router multimodal, 3 claves y tipos de cuota

## Contexto
Se usan relays, cuotas free renovables, cuotas free por tiempo desconocido y créditos de una sola vez.

## Decisión
Router con intención por LLM + ejecución por capacidad. Hasta 3 claves por proveedor. Tipos: `renewable_free`, `limited_free`, `trial`, `paid`, `sponsor`. Relays aceptados.

## Consecuencias
- Sin modelos hardcodeados.
- Rotación por cuota/salud.
- `trial` desactivado por defecto.
- `limited_free` permitido con monitoreo.
- Pagos opcionales.
