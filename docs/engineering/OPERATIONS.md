# Operación y mantenimiento

## 1. Servicios

| Servicio | Unidad | Descripción |
|---|---|---|
| API | `fenix-reels-api.service` | Ktor API |
| Worker | `fenix-reels-worker.service` | Render/jobs |
| Media | `fenix-reels-media.service` | HLS/HTTP |
| Bot | `fenix-reels-bot.service` | Telegram |
| Tunnel | `fenix-reels-tunnel.service` | Acceso remoto |
| Backup | `fenix-reels-backup.timer` | Backups |

## 2. Salud

- `/health` con estado de DB, disco, worker, bot, tunnel.
- Watchdog cada minuto.
- Auto-restart en fallo.
- Alertas por Telegram/email.

## 3. Backups

- SQLite diario.
- Proyectos semanales.
- Copia externa.
- Verificación de hash.
- Restauración probada.

## 4. Limpieza

- Intermedios después de 7 días.
- HLS viejos según retención.
- Logs rotados.
- Alertas de disco.

## 5. Actualizaciones

- SemVer.
- Migraciones de DB.
- Release notes.
- Rollback.
- Backup previo.

## 6. Cuotas

- Dashboard.
- Alertas al 80%.
- Corte automático.
- Rotación de claves.
- Registro de uso.

## 7. Runbook

- Worker caído.
- DB bloqueada.
- Disco lleno.
- Proveedor caído.
- Bot sin respuesta.
- Túnel caído.
- Clave filtrada.

## 8. Automatización

- Catálogo dinámico.
- Sin modelos hardcodeados.
- Healthchecks.
- CI/CD.
- Backups.
- Alertas.
