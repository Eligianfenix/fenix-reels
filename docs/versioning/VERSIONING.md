# Versionado

## Esquema

El proyecto usa **SemVer**: `MAJOR.MINOR.PATCH`.

- `MAJOR`: cambios incompatibles.
- `MINOR`: funcionalidad compatible.
- `PATCH`: correcciones compatibles.

## Dónde vive la versión

- `VERSION` en la raíz.
- `CHANGELOG.md`.
- Tags de Git: `v0.1.0`.
- Metadatos de build.

## Reglas

- No se publica una versión sin changelog.
- No se cambia `MAJOR` sin ADR.
- No se rompe compatibilidad sin migración.
- Cada release tiene notas y artefactos.
