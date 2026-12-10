# Prompt 06 — Kotlin Multiplatform

## Objetivo
Validar la arquitectura KMP para Linux + Android.

## Prompt
Actuá como arquitecto Kotlin Multiplatform. Diseñá la estructura de módulos para una app de producción audiovisual que corre en Linux desktop y Android. Incluí:

1. Módulos `shared:core`, `network`, `database`, `security`, `media`, `skills`, `router`.
2. `desktop:app`, `desktop:server`, `desktop:worker`, `android:app`.
3. Uso de Compose Multiplatform.
4. Ktor, SQLDelight, kotlinx.serialization.
5. Android Keystore y libsecret con expect/actual.
6. Media3/ExoPlayer en Android y mpv/VLC en Linux.
7. WorkManager y cola local.
8. Build con Gradle y GitHub Actions.
9. Riesgos y mitigaciones.
10. Plan de migración de módulos desde un proyecto Kotlin existente.

Devolvé un documento de arquitectura con árbol de carpetas y dependencias.
