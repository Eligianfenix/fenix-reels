# ADR-0003 — Render remoto + HLS, sin R2 como base

## Contexto
La netbook no rinde para video. R2 tiene límites y requiere tarjeta.

## Decisión
Render en worker remoto. Almacenamiento en disco del servidor. Entrega con HLS/M3U/VOD y URL de descarga. R2/Supabase Storage opcionales.

## Consecuencias
- La compu solo controla y prueba.
- Producción en Oracle Always Free o worker remoto.
- Media server propio.
- Sin dependencia de R2.
