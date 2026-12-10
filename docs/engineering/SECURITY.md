# Seguridad

## 1. Principios

- BYOK: cada usuario usa sus claves.
- Mínimo privilegio.
- Sin secretos en el repo.
- Sin secretos en logs.
- Sin shell arbitrario para el modelo.
- Auditoría de acciones.
- Aislamiento por canal/cliente.

## 2. Claves

### Android

- Android Keystore.
- AES-GCM.
- PIN/biometría opcional.
- No exportar claves.

### Linux

- libsecret/Keyring.
- Archivo con permisos 600 como fallback.
- No imprimir claves.

### Servidor

- Vault o archivo 600.
- Variables de entorno.
- Rotación.
- Backups cifrados.

## 3. Tokens

- Token de dispositivo.
- Token de job.
- Token de worker.
- Expiración.
- Revocación.
- Rate limiting.

## 4. Skills

- Contrato tipado.
- Validación de inputs.
- Subprocess con allowlist.
- Límite de tiempo/memoria.
- Sin red salvo necesidad.
- Logs sin secretos.

## 5. Workers

- Autenticación.
- Heartbeat.
- Job firmado.
- Sin acceso a claves de proveedores.
- Solo recibe artefactos y parámetros.
- Salida verificada con hash.

## 6. Datos

- RLS si se usa Supabase.
- URLs firmadas.
- Cifrado en reposo si sale del equipo.
- Retención.
- Borrado seguro.

## 7. Auditoría

- `job_events`.
- `usage_events`.
- `audit_log`.
- `approvals`.
- Logs de worker.

## 8. Sin filtros

La seguridad técnica no incluye filtros de contenido. La app no bloquea temas ni agrega advertencias. Solo protege accesos, claves y datos.
