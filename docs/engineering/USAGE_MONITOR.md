# Panel de uso e infraestructura distribuida

## 1. Objetivo

Tener control real de todas las cuotas, servidores y APIs:

- Oracle Always Free: uso mínimo para no perder la instancia.
- Modal: crédito, gasto y horas de GPU.
- Kaggle: horas semanales, duración de sesión y cola.
- APIs de IA: RPM, RPD, TPM, TPD, cooldowns y fallos.
- Workers locales: CPU, RAM, disco, temperatura, heartbeats.

El panel debe mostrar el estado, alertar y sugerir acciones.

## 2. Datos

### `usage_snapshots`

- `id`
- `provider_id`
- `resource`
- `used`
- `limit`
- `unit`
- `window`
- `reset_at`
- `source`
- `collected_at`

### `infra_checks`

- `id`
- `target`
- `kind`
- `status`
- `latency_ms`
- `detail_json`
- `checked_at`

### `quota_windows`

- `id`
- `provider_id`
- `key_id`
- `window`
- `limit`
- `used`
- `reset_at`

### `alerts`

- `id`
- `severity`
- `target`
- `message`
- `created_at`
- `acknowledged_at`

### `sponsor_accounts`

- `id`
- `provider_id`
- `label`
- `secret_ref`
- `status`
- `expires_at`
- `priority`

## 3. Colectores

| Fuente | Qué se monitorea | Cómo |
|---|---|---|
| Oracle | CPU, red, RAM, instancias, Object Storage, reclamo por inactividad | OCI Monitoring/Notifications + script de heartbeat |
| Modal | crédito, gasto, GPU, contenedores, apps | Modal CLI/API + Spend Limit |
| Kaggle | horas/semana, sesión, cola, GPU | Kaggle API + logs del kernel |
| AI APIs | RPM/RPD/TPM, 429, latencia, errores | headers + `usage_ledger` |
| Workers | CPU, RAM, disco, temperatura, heartbeat | agente local + `/health` |
| Red/túnel | latencia, caídas, expiración | healthcheck + logs |

## 4. Reglas

### Oracle

- Si el uso queda por debajo del mínimo durante 7 días, la instancia puede reclamarse.
- El panel debe mostrar el uso de CPU/red/RAM y alertar antes del umbral.
- Si hace falta, sugerir una tarea de mantenimiento o un heartbeat.
- No consumir el crédito de USD 300 en producción.

### Modal

- Mostrar crédito restante, gasto del mes y horas de GPU.
- Alerta al 80% del crédito.
- Si se supera el Spend Limit, detener apps no críticas.
- No tocar el modelo uncensored.

### Kaggle

- Mostrar horas usadas/semana, tiempo de sesión y estado de la cola.
- Alertar si quedan menos de 5 h.
- Si la cola es larga, sugerir Modal u OCI.

### APIs de IA

- Mostrar RPM/RPD/TPM/TPD por proveedor y clave.
- Alertar al 80%.
- Si una API falla o se agota, sugerir otra cuenta/proveedor/sponsor.
- Registrar el modelo reportado por relays.

## 5. Panel

Acceso: **arriba a la derecha** del chat (no vive en la barra lateral).

### 5.1 Servidores (arriba)

- Oracle, Kaggle, Modal y los que se integren después.
- Interruptor para **prender o apagar** cada servidor a mano.
- Detalle de CPU/GPU/RAM, costo y estado.
- Si se apaga, el router no le asigna trabajo.

### 5.2 APIs (debajo)

- Tarjeta por proveedor con estado, cuota y clave.
- Interruptor por API.
- **Agregar proveedor**.
- **Cambiar clave** (se guarda en memoria hasta el Hito 7).
- **Probar conexión** (sin colector real todavía).
- Semáforo: verde, ámbar, rojo.
- Historial de consumo y alertas.

### 5.3 Lo que todavía no hace

- No consulta cuotas reales (Hito 7).
- No prueba red (Hito 7).
- No persiste claves (Hito 7, con Keystore/secretos).

## 6. Automatización

- Colector cada 15 minutos.
- Alertas por Telegram/email.
- Auto-failover de APIs.
- Sugerencia de migración si Oracle/Modal/Kaggle no alcanzan.
- Registro de todas las acciones.

## 7. Roadmap

- Hito 1: modelo de datos y panel esqueleto.
- Hito 2: colector de APIs y `usage_ledger`.
- Hito 7: colectores de Oracle, Modal, Kaggle y workers.
- Hito 8: panel completo, alertas y acciones.

## 8. Seguridad

- Tokens de solo lectura cuando sea posible.
- No mostrar claves.
- No ejecutar acciones destructivas sin confirmación.
- Registrar quién cambió qué.
