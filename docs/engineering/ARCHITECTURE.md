# Arquitectura

## 1. Principios

1. **Un solo núcleo, dos plataformas.** Kotlin Multiplatform comparte dominio, red, datos y lógica entre Linux y Android.
2. **Control y render separados.** La app controla; el worker remoto renderiza.
3. **Almacenamiento propio.** Disco del servidor + HLS/M3U/VOD. R2/Supabase no son base.
4. **Router dinámico.** Sin modelos hardcodeados; selección por capacidad, cuota y salud.
5. **Skills adaptables.** Packs externos envueltos con contrato común.
6. **Trazabilidad.** Todo job registra estados, proveedores, claves usadas, artefactos y errores.
7. **Sin filtros de contenido.** La app no bloquea temas ni agrega advertencias.
8. **Presupuesto controlado.** USD 5/mes máximo; pagos opcionales y desactivados.

## 2. Vista de componentes

```
┌─────────────────────────────────────────────────────────────┐
│                    DESKTOP (Linux)                          │
│                                                             │
│  Compose UI                                                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────────┐  │
│  │ Canales  │ │ Proyectos│ │ Timeline │ │ Proveedores   │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────────┘  │
│                                                             │
│  Shared KMP                                                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────────┐  │
│  │ Core     │ │ Network  │ │ Database │ │ Security      │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────────┘  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────────┐  │
│  │ Router   │ │ Skills   │ │ Media    │ │ Jobs          │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────────┘  │
│                                                             │
│  Servicios locales                                          │
│  Ktor API · Worker local · Media server · Telegram bot      │
└─────────────────────────────────────────────────────────────┘
              │
              │ HTTPS + token
              ▼
┌─────────────────────────────────────────────────────────────┐
│                    ANDROID                                  │
│  Compose UI · Media3 HLS · WorkManager · Keystore           │
└─────────────────────────────────────────────────────────────┘

              │
              │ Jobs de render
              ▼
┌─────────────────────────────────────────────────────────────┐
│                    WORKER REMOTO                            │
│  OCI Always Free · Modal · Kaggle                           │
│  FFmpeg · Remotion · video-use · TTS · QA · HLS             │
│  Almacenamiento de proyectos                                │
└─────────────────────────────────────────────────────────────┘
```

## 3. Modos de ejecución

### 3.1 Desktop GUI

- App de escritorio completa.
- Control de proyectos, canales, proveedores, render.
- Worker local para pruebas.
- Media server local.

### 3.2 Desktop headless

- La misma app sin UI.
- API Ktor + worker + media server + bot.
- Pensada para un servidor Linux (Oracle Always Free o similar).

### 3.3 Android

- Cliente de control y revisión.
- Reproductor HLS/M3U.
- Descargas y notificaciones.
- Tareas livianas locales.
- Sin render pesado.

### 3.4 Worker remoto

- Proceso separado, sin UI.
- Recibe jobs autenticados.
- Ejecuta render, TTS, QA y HLS.
- Reporta heartbeat.

## 4. Flujo de un job

1. El usuario crea un proyecto y elige línea editorial.
2. El orquestador interpreta el brief y arma un plan.
3. El usuario revisa y aprueba el plan.
4. El router elige proveedores/modelos/claves por etapa.
5. El worker ejecuta investigación, guion, voz, assets y render.
6. Cada etapa guarda checkpoint y artefacto.
7. El media server publica HLS y URL.
8. El usuario revisa en la app.
9. Se aprueba y se genera el publish kit.
10. Se entrega por Telegram o descarga.

## 5. Límites entre módulos

- `core` no conoce UI ni red.
- `network` no conoce UI.
- `database` no conoce UI.
- `router` no conoce UI; recibe capacidades y cuotas.
- `skills` no conocen UI; reciben inputs y devuelven outputs.
- `desktop` y `android` componen.
- `server` expone API y no contiene lógica de negocio duplicada.
- `worker` ejecuta skills y no toma decisiones de producto.

## 6. Decisiones de despliegue

- **Desarrollo:** netbook Linux.
- **Pruebas de video:** worker local con proxies.
- **Producción:** Oracle Always Free cuando se active.
- **Ráfagas:** Modal/Kaggle.
- **Acceso remoto:** Cloudflare Tunnel o LAN.
- **Almacenamiento:** disco del servidor; backups locales.

## 7. Riesgos arquitectónicos

- La netbook no rinde para render final.
- Oracle puede no tener capacidad A1.
- Remotion/Chromium consume RAM.
- Los relays pueden cambiar de modelo.
- La app Android necesita red estable para HLS.
- La sincronización de cámara/voz en reacción es compleja.

Mitigaciones en [`../plan/RISKS.md`](../plan/RISKS.md).

## 8. Shell de la app

La app es chat-first:

- Chat central.
- Botón `+` en el pie con todas las funciones.
- `@` con sugerencias no modales.
- Adjuntos en el chat.
- Barra lateral con Historial, Tareas, Ajustes y Panel de uso.
- Sin botones separados de “Nueva categoría” o “Enlace”.

El orquestador recibe el texto, los `@`, los adjuntos y la categoría activa, y devuelve un plan.

## 9. Panel de uso

Componente transversal que monitorea Oracle, Modal, Kaggle, APIs y workers. Se alimenta de `usage_ledger`, colectores y healthchecks. Muestra cuotas, alertas y acciones sugeridas.

Ver [`USAGE_MONITOR.md`](USAGE_MONITOR.md) y [`CHAT_UX.md`](CHAT_UX.md).
