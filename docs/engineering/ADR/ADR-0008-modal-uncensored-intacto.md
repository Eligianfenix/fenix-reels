# ADR-0008 — Modal: preservar el modelo uncensored

## Contexto
El titular tiene un modelo uncensored funcionando en Modal y no quiere perderlo.

## Decisión
No se reemplaza ni se redeploya el endpoint actual. Si se usa Modal para otras tareas, se crean apps separadas con Spend Limit.

## Consecuencias
- El modelo uncensored queda intacto.
- Las apps auxiliares tienen tope.
- Modal no es producción permanente.
