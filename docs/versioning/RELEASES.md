# Releases

## Proceso

1. Actualizar `VERSION`.
2. Actualizar `CHANGELOG.md`.
3. Ejecutar tests.
4. Crear tag `vX.Y.Z`.
5. Generar artefactos:
   - Linux: AppImage/deb.
   - Android: APK/AAB.
   - Documentación.
6. Publicar notas.
7. Verificar instalación.

## Rollback

- Restaurar tag anterior.
- Restaurar DB desde backup.
- Restaurar artefactos.
- Documentar incidente.
