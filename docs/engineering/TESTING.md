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

## 7. CI/CD (KMP)

El informe `2026-12-10_kmp-arquitectura.md` recomienda dos workflows:

### `ci-verify.yml`

- `ubuntu-latest`.
- JDK 21.
- Caché Gradle.
- `jvmTest`.
- Tests Android.
- Verificación de esquemas y migraciones SQLDelight.
- Compilación de `desktop:server` y `desktop:worker`.
- Ensamblado de `android:app`.
- Validación de R8/ProGuard.

### `release-linux-android.yml`

- AAB firmado.
- Ejecutables `desktop:server` y `desktop:worker`.
- AppImage/.deb con `jpackage` + JBR 25.
- Limpieza de librerías nativas y `rpath`.
- Notas de release.

### Gates

- Sin secretos.
- Sin modelos hardcodeados.
- Sin filtros de contenido.
- Changelog actualizado.
- Tests verdes.

## 8. Pendientes

- Definir umbrales.
- Implementar CI.
- Implementar tests.
- Implementar QA automático.
- Crear `ci-verify.yml` y `release-linux-android.yml`.
