# Seguridad

## Reportar un problema

No abras un issue público con detalles sensibles. Contactá al titular del repositorio.

## Reglas

- Las claves viven en Keystore (Android), libsecret (Linux) o vault del servidor.
- Nunca se commitean claves, tokens ni `.env` reales.
- Nunca se loguean claves.
- Los jobs usan tokens con alcance mínimo.
- Las URLs de artefactos se firman o se protegen con token.
- Los workers remotos aceptan solo jobs autenticados.
- Las skills externas corren con allowlist de binarios y argumentos.
- No hay shell arbitrario para el modelo.
- Los backups se cifran si salen del equipo.

## Alcance

Este documento cubre seguridad técnica. Las decisiones legales, editoriales y de contenido son responsabilidad del titular.
