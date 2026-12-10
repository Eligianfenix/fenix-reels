# Pruebas y QA

## 1. Pirámide

- Unitarias: dominio, router, cuotas, validaciones.
- Integración: DB, API, worker, media server.
- E2E: flujo completo de un video.
- UI: Compose Desktop y Android.
- Manual: revisión editorial y reproducción.

## 2. Gates

Un cambio no pasa si:

- No compila.
- No pasan tests.
- Hay secretos.
- Hay modelos hardcodeados.
- Hay filtros de contenido.
- Rompe el presupuesto.
- No tiene changelog.

## 3. Pruebas clave

### Router

- 3 claves por proveedor.
- Rotación por cuota.
- Rotación por error.
- Fallback de proveedor.
- `renewable_free` vs `limited_free` vs `trial`.
- Relays.

### Investigación

- Ledger.
- Dedup.
- Corroboración.
- Claims.
- Exportación.

### Video

- Duración.
- Subtítulos.
- Loudness.
- Safe zones.
- Frames negros.
- Assets faltantes.
- HLS.

### Android

- Reproductor.
- Descargas.
- Keystore.
- 8 GB RAM.
- Segundo plano.

## 4. QA de video

- Ver el video completo.
- Verificar audio.
- Verificar subtítulos.
- Verificar cortes.
- Verificar marca.
- Verificar licencias.
- Verificar miniatura.

## 5. QA de investigación

- Leer el informe.
- Verificar citas.
- Buscar claims sin fuente.
- Verificar contradicciones.
- Verificar fechas.

## 6. Evidencia

- Logs.
- Capturas.
- Hashes.
- Resultados.
- Reportes.

## 7. Pendientes

- Definir umbrales.
- Implementar CI.
- Implementar tests.
- Implementar QA automático.
