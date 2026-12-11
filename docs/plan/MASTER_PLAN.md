# Plan maestro — Fénix Reels

> Documento de referencia del proyecto. Cualquier cambio de alcance, arquitectura o costo debe reflejarse acá y en un ADR.

## 1. Resumen ejecutivo

**Fénix Reels** es una aplicación de escritorio Linux y Android para producir contenido audiovisual con IA: investigación, guion, storyboard, voz, edición, render, publicación y entrega. Nace para cubrir cuatro frentes editoriales bajo las cuentas sociales del titular:

1. Noticias nacionales, provinciales y mundiales.
2. Noticias y eventos políticos desde la perspectiva partidaria.
3. Humor con un estilo ágil e irónico.
4. Reacción/análisis de contenido de terceros con pantalla dividida.

La arquitectura es **Kotlin Multiplatform + Compose Multiplatform**: un solo núcleo para Linux y Android. La app Linux es el centro de control y puede actuar como servidor; la app Android controla, revisa, reproduce y descarga. El render pesado se delega a un **worker remoto** (Oracle Always Free cuando esté disponible, Modal/Kaggle para ráfagas). El almacenamiento principal es **disco del servidor + HLS/M3U/VOD**, no R2 ni Supabase Storage.

El proyecto **no es un MVP desechable**: se construye la arquitectura final por módulos, con hitos acumulativos y entregables de producción.

## 2. Decisiones fijadas

| Tema | Decisión |
|---|---|
| Nombre de la app | **Fénix Reels** |
| Marca de noticias | **Fénix News** |
| Marca madre opcional | **Fénix Media** |
| Stack | Kotlin Multiplatform + Compose Multiplatform |
| Orden | Linux primero, Android después |
| App Linux | Control + servidor opcional + worker de pruebas |
| App Android | Control, revisión, reproductor HLS, descargas |
| Render final | Worker remoto |
| Almacenamiento | Disco del servidor + HLS/M3U/VOD |
| R2/Supabase Storage | Opcionales, nunca base |
| Claude Mobile | Descartado |
| PWA | Descartada como app principal |
| MCP | Opcional; skills nativas y adaptadores |
| Router | Intención por LLM + ejecución por capacidad/cuota |
| Claves | Hasta 3 por proveedor, BYOK |
| Cuotas | `renewable_free`, `limited_free`, `trial`, `paid`, `sponsor` |
| Relays | Permitidos, marcados y monitoreados |
| Pagos | Opcionales, desactivados por defecto |
| Contenido | Sin filtros legales, políticos ni de contenido |
| Oracle | Always Free para producción; USD 300 para modelos pesados temporales |
| Modal | Se puede usar; no reemplaza el modelo uncensored |
| Kaggle | Batch GPU, no 24/7 |
| Netbook | Control y pruebas; no render final |
| Presupuesto | Máximo USD 5/mes en efectivo |
| Construcción | Arquitectura final por hitos, sin MVP |

## 3. Naming y canales

### 3.1 Nombres

- **App:** Fénix Reels.
- **Noticias:** Fénix News.
- **Líneas internas:** Fénix News, Fénix Política, Fénix Humor, Fénix Reacciones.
- **Marca madre opcional:** Fénix Media.

“Productora” queda fuera porque no es atractivo en redes sociales.

### 3.2 Cuentas y canales

El titular usa **una cuenta por red**:

| Red | Cuenta |
|---|---|
| Instagram | Cuenta personal del titular |
| Facebook | Cuenta personal del titular |
| X | Cuenta personal del titular |
| YouTube | Cuenta personal del titular |

No se crea una cuenta por línea editorial. Las cuatro líneas publican bajo las mismas cuentas, con distinto branding, tono y plantillas.

Definiciones:

- **Cuenta social:** Instagram, Facebook, X o YouTube.
- **Línea editorial:** Noticias, Política, Humor, Reacciones.
- **Marca/canal:** Fénix News, Fénix Política, etc.
- **Destino de publicación:** combinación de cuenta + línea + formato.

## 4. Alcance funcional

### 4.1 Noticias

- Ingesta de fuentes: RSS, boletines, sitios oficiales, canales de Telegram, alertas.
- Deduplicación y detección de tema.
- Verificación técnica con al menos dos fuentes independientes.
- Guion: qué pasó, contexto, por qué importa.
- Visuales: mapas, fotos, capturas, lower thirds.
- Formatos: alerta 15–30 s, explicador 60–90 s, análisis 3–5 min, carrusel.
- Plantillas: breaking, explicador, línea de tiempo, quote card, mapa, “qué se sabe / qué no”.

### 4.2 Política

- Fuentes: actos, declaraciones, proyectos, videos, notas.
- Ángulo del canal.
- Guion con contexto y contraste.
- Clips, quotes, gráficos.
- Formatos: comentario 60–180 s, clip 30–60 s, “lo que dijo / lo que hizo”, línea de tiempo, carrusel.
- Plantillas: quote vs. contexto, split-screen, antes/después, mapa político, explicado en 60 s.
- Sin filtros ni advertencias de la app. El perfil del canal define el tono y las fuentes.

### 4.3 Humor

- Premisa o noticia.
- Estructura: setup, giro, remate.
- Assets: memes, clips, capturas, personajes.
- Voz y efectos.
- Timing: pausas, cortes, énfasis.
- Subtítulos grandes.
- Plantillas: meme overlay, titular parodia, reacción, sketch, compilación, noticiero irónico.
- Revisión humana obligatoria por la naturaleza creativa.

### 4.4 Reacción/análisis

- Ingesta de video de terceros (archivo o URL).
- Transcripción con Whisper.
- Detección de segmentos relevantes.
- Guion de comentario por segmento.
- Grabación de cámara o voz.
- Layout split-screen.
- Subtítulos, freeze frames, zooms, flechas.
- Plantillas: arriba/abajo, lado a lado, picture-in-picture, video grande + comentarista, freeze frame + comentario, quote highlight.
- Es el frente más complejo; se construye después de noticias y humor.

### 4.5 Ingesta de enlaces y contenido de terceros

El usuario puede enviar un enlace —nota web, reel de Instagram, video de YouTube, post de X, TikTok, Facebook o archivo— y el sistema puede:

- Investigarlo.
- Replicarlo o difundirlo con crédito.
- Contradecirlo con evidencia.
- Analizarlo.
- Usarlo para una reacción split-screen.

Modos:

- `replicar`
- `contradecir`
- `analizar`
- `reaccionar`
- `guardar`

El enlace se comparte **directamente en el chat**; no hay un botón separado arriba. El usuario escribe qué hacer con el enlace o usa `@analizar_enlace`.

El sistema guarda snapshot, hash, fecha, autor, medio, transcripción y capturas. La fuente queda auditable aunque la página original desaparezca.

Ver [`../engineering/LINK_INGESTION.md`](../engineering/LINK_INGESTION.md).

### 4.6 Categorías dinámicas

Las categorías se crean y editan **desde la app**, como datos, sin recompilar ni publicar una nueva versión.

Una categoría puede ser:

- Línea editorial: Noticias, Política, Humor, Reacciones.
- Tema: Economía, Deportes, Cultura, Minería.
- Formato: Alerta, Explicador, Análisis, Carrusel.
- Etiqueta: Viral, Efemérides, Respuesta.

Cada categoría tiene un perfil con formato, duración por defecto, voz, plantilla, prompt, CTA y hashtags. El orquestador y el render lo usan.

La duración es **opcional y configurable en el chat** (“45 segundos”, “2 minutos”). El alias `@noticias` se genera solo; el usuario no ve “slug”.

La UI es genérica: lista, crea, edita, duplica, ordena y archiva. Las categorías iniciales se cargan como datos, no como código.

`@crear_categoria` permite crearla desde el chat; la IA puede preguntar y/o investigar antes de crearla.

Ver [`../engineering/CATEGORIES.md`](../engineering/CATEGORIES.md).

### 4.7 Chat-first UX

La app se usa desde un chat:

- `@` abre sugerencias **no modales** y no bloquea la escritura.
- `@categoria`, `@crear_categoria`, `@investigar`, `@analizar_enlace`, `@generar_video`, `@replicar`, `@contradecir`, `@analizar`, `@reaccionar`.
- El menú `+` concentra todas las funciones: categorías, crear categoría, adjuntar archivo, analizar enlace, investigar, generar video, ajustes y panel de uso.
- Se pueden adjuntar imágenes, videos, audios, `.md`, `.docx`, `.pdf` y `.html`.
- El botón hamburguesa abre la barra lateral: Historial, Tareas, Ajustes y Panel de uso.

Ver [`../engineering/CHAT_UX.md`](../engineering/CHAT_UX.md).

### 4.8 Panel de uso

La app debe monitorear la infraestructura distribuida:

- Oracle: uso mínimo, CPU/red/RAM, riesgo de reclamo, Always Free.
- Modal: crédito, gasto, GPU, Spend Limit.
- Kaggle: horas/semana, sesión, cola.
- APIs de IA: RPM/RPD/TPM, errores, cuotas, sponsors.
- Workers locales: CPU, RAM, disco, temperatura, heartbeat.

El panel muestra estado, alertas y acciones sugeridas. Si una API falla o se agota, sugiere otra cuenta, proveedor o sponsor.

Ver [`../engineering/USAGE_MONITOR.md`](../engineering/USAGE_MONITOR.md).

### 4.9 Skills

Las skills se invocan con `@`, por intención detectada o por modo autorizado. Incluyen lectura de documentos, investigación, creación de documentos, imágenes, audio, video, decks, tareas y categorías.

Las skills de creación requieren autorización explícita del usuario. Si la IA detecta intención de crear sin autorización, pide confirmación y no envía trabajo al servidor.

Ver [`../engineering/SKILLS.md`](../engineering/SKILLS.md).

### 4.10 Modelos y prioridad

Arriba de la caja de chat hay un selector de modelos de chat con skills. El modelo elegido tiene prioridad en el router; los demás no responden salvo fallo o falta de cuota. El router sigue administrando claves, relays y fallback.

Ver [`../engineering/MODELS.md`](../engineering/MODELS.md).

### 4.11 Artefactos

Todo resultado (documento, imagen, audio, video, deck, tarea) se muestra en el chat y se puede ver, descargar y compartir. Los documentos reales se guardan en `data/artifacts/`; los demás se habilitan con sus generadores.

Ver [`../engineering/ARTIFACTS.md`](../engineering/ARTIFACTS.md).

## 5. Arquitectura

### 5.1 Vista general

```
Fénix Reels Desktop (Linux)
  UI Compose
  Núcleo KMP
  API Ktor
  Worker local de pruebas
  Media server HLS
  Bot Telegram
        |
        | HTTPS + token
        v
Fénix Reels Mobile (Android)
  UI Compose
  Reproductor HLS
  Descargas WorkManager
  Keystore
        |
        | Jobs de render
        v
Worker remoto
  Oracle Always Free / Modal / Kaggle
  FFmpeg / Remotion / video-use
  TTS / QA / HLS
  Almacenamiento
```

### 5.2 Componentes

| Componente | Responsabilidad |
|---|---|
| `shared:core` | Dominio, modelos, configuración, estados |
| `shared:network` | Ktor, clientes de proveedores, API |
| `shared:database` | SQLDelight, migraciones |
| `shared:security` | Vault, Keystore, libsecret, tokens |
| `shared:media` | HLS, player abstraction, descargas |
| `shared:skills` | Interfaces, manifests, adaptadores |
| `shared:router` | Intención, cuotas, selección, fallback |
| `desktop:app` | UI Compose Desktop |
| `desktop:server` | API Ktor, media server, bot |
| `desktop:worker` | Worker local/remoto |
| `android:app` | UI Compose Android, Media3, WorkManager |
| `tools:render` | Adaptadores Remotion/FFmpeg/video-use |
| `tools:research` | Adaptador de servicios Python |
| `tools:providers` | Registro de proveedores y claves |

### 5.3 Worker remoto

La netbook no renderiza el final. El worker remoto:

- Se registra con capacidades: CPU, RAM, GPU, disco, FFmpeg, Remotion, TTS.
- Recibe jobs autenticados.
- Ejecuta con concurrencia 1 por defecto.
- Guarda artefactos y HLS.
- Reporta estado y heartbeat.
- Se puede desplegar en Oracle Always Free, Modal o Kaggle.

La app puede apuntar a distintos workers: `local`, `oci`, `modal`, `kaggle`.

## 6. Stack técnico

| Capa | Elección |
|---|---|
| Lenguaje | Kotlin 2.x |
| UI | Compose Multiplatform |
| Red | Ktor Client/Server |
| Serialización | kotlinx.serialization |
| Base de datos | SQLDelight + SQLite WAL |
| Jobs | Cola propia + WorkManager |
| Reproductor | Media3/ExoPlayer; mpv/VLC en Linux |
| Video | FFmpeg + Remotion + video-use + skills |
| Voz | Edge-TTS + Piper ONNX + Kokoro opcional |
| Investigación | Servicios Python existentes vía REST |
| Seguridad | Android Keystore + libsecret |
| Build | Gradle + GitHub Actions |
| Empaquetado | AppImage/deb Linux; APK/AAB Android |

## 7. Router y orquestador

### 7.1 Dos capas

**Orquestador de intención**

- Recibe el pedido en lenguaje natural.
- Lo interpreta con una LLM nativa/local o una LLM free rápida.
- Devuelve un plan JSON: línea editorial, pasos, skills, restricciones, preguntas.
- El plan se muestra en la app antes de ejecutar.

**Router de ejecución**

- Elige modelo/proveedor por capacidad, calidad, cuota, salud y costo.
- Elige la clave dentro del proveedor (hasta 3).
- Ejecuta con timeout.
- Si falla, rota clave/modelo/proveedor.
- Guarda checkpoint por etapa.
- Reanuda desde el último checkpoint.
- Si todo falla, pausa y notifica.

### 7.2 Proveedores

Cada proveedor tiene:

- `id`, `nombre`, `tipo`: directo, relay, agregador, local.
- `base_url`.
- `tier`: free, paid, sponsor.
- `quota_type`: `renewable_free`, `limited_free`, `trial`, `paid`, `sponsor`.
- `quota`: RPM, RPD, TPM, TPD, créditos.
- `renewal`: hora, día, mes, desconocido.
- `models`: descubiertos dinámicamente.
- `capabilities`: texto, imagen, video, visión, audio.
- `health`: OK, cooldown, auth_fail, quota_exhausted.
- `last_verified`.

### 7.3 Cuotas

- **`renewable_free`:** cuota gratuita renovable conocida. Entra al pool.
- **`limited_free`:** gratis por tiempo desconocido (Numes, Crawle, etc.). Entra al pool con monitoreo y fecha de verificación.
- **`trial`:** créditos de una sola vez. Desactivado por defecto.
- **`paid`:** opcional y desactivado por defecto.
- **`sponsor`:** clave de sponsor, opcional.

El router aprende de `429`, `Retry-After` y `x-ratelimit-*`.
Si una cuota se agota, rota. Si todas se agotan, pausa y avisa.

### 7.4 Claves

- Hasta 3 por proveedor.
- Prioridad, estado, cooldown, uso diario/mensual, errores.
- Rotación por salud y cuota.
- Cifradas con Keystore/libsecret/vault.
- Nunca se loguean.

### 7.5 Sin hardcodeo

- La app no incluye nombres de modelos.
- Descubre modelos con `/v1/models` o configuración.
- Selecciona por capacidad.
- El usuario puede fijar un modelo si quiere.

## 8. Investigación profunda

### 8.1 Motor

- Planificador.
- Subpreguntas.
- Búsqueda.
- Crawl.
- Ledger persistente.
- Deduplicación.
- Corroboración.
- Claims.
- Informe.

### 8.2 Ledger

Estados por URL:

- `discovered`
- `open_attempted`
- `opened`
- `useful`
- `discarded`
- `inaccessible`

Por claim:

- `claim_id`
- `texto`
- `source_ids`
- `confianza`
- `contradicciones`
- `vacío`

### 8.3 Gemini Deep Research

Es una **herramienta de construcción**, no parte del sistema en producción.

Flujo:

1. El agente pide un informe con un prompt.
2. El titular lo ejecuta en Gemini Deep Research.
3. El titular envía el resultado por el bot.
4. El agente lo guarda en `docs/deep-research/reports/` y lo usa para diseñar.

Los prompts están en `docs/deep-research/prompts/`.

## 8.4 Hallazgos incorporados de los informes recibidos

El 2026-12-10 se recibieron **seis informes** de Gemini Deep Research:

1. Router y orquestador multimodal.
2. Motor de deep research.
3. Skills de video vertical.
4. Manual de noticias y humor.
5. Pipeline de reacción split-screen.
6. Arquitectura KMP Linux/Android.

Se guardaron en `docs/deep-research/reports/` y se resumieron en `reports/2026-12-10_ANALISIS.md`.

Se incorporan:

- Planificación en **DAG** con capacidades, no modelos hardcodeados.
- Catálogo de capacidades, despliegues y `trust_tier` para relays.
- Hasta 3 claves por proveedor, **solo aportadas por el usuario**.
- Cinco tipos de cuota, incluido `limited_free`.
- Checkpoints idempotentes y reactivación.
- `usage_ledger` con tokens, latencia, costo y modelo reportado.
- Artefactos inmutables con SHA-256.
- Clusters canónicos y deduplicación.
- Claims atómicas y verificación NLI.
- Benchmark por etapas.
- Árbol KMP de **11 módulos + build-logic**.
- Tres procesos Linux: app, server, worker; Unix sockets.
- SQLDelight WAL con `busy_timeout`.
- Media3 en Android; libmpv/Skia en Linux.
- `render_queue` y WorkManager.
- Combinación de skills: `ffmpeg-skill + video-use + HyperFrames/herk-edit-kit`.
- Pipeline de reacción de 10 etapas con WhisperX y OpenTimelineIO.
- Duraciones y plantillas de noticias/humor.
- QA de video con black/freeze/silence y EBU R128.

Quedan para el servidor:

- PostgreSQL + Redis + Lua.
- Temporal/LangGraph.
- S3/MinIO.
- Suite completa de benchmark.

La implementación local usa SQLite WAL + archivos y mantiene el esquema portable.

## 9. Video

### 9.1 Duración y formato

- Base: 90 s.
- Rango: 60–180 s.
- Teaser: 30 s opcional.
- Escenas: 4–12 s; 8–20 escenas.
- Formatos: 1080×1920, 1080×1080, 1080×1350.
- Si el material es corto, se acopla con transiciones.

### 9.2 Pipeline

1. Brief.
2. Investigación.
3. Guion.
4. Storyboard.
5. Shot list.
6. Assets.
7. Voz.
8. Timing.
9. Ensamble.
10. Audio.
11. QA.
12. Revisión.
13. Export.
14. Entrega.

### 9.3 QA

- Duración.
- Subtítulos sincronizados.
- Safe zones.
- Frames negros.
- Picos de audio.
- Loudness −14 LUFS.
- Assets faltantes.
- Manifiesto de licencias.
- Miniatura.
- Metadatos.

### 9.4 Skills

Se adaptan packs existentes:

- Remotion official skills.
- ffmpeg-skill.
- video-use.
- video-shotcraft.
- herk-edit-kit.
- OpenMontage (referencia).
- film-studio-skills.
- vox-director.
- digital-human-koubo.
- claude-animated-shorts.
- hyperframes.
- ComfyUI MCP.

Cada pack se envuelve con un contrato común. Si no sirve o no se puede usar, se reimplementa la funcionalidad.

## 10. Almacenamiento y entrega

### 10.1 Almacenamiento

- Disco del servidor.
- Estructura por proyecto:

```
projects/<id>/
  research/
  script/
  assets/
  audio/
  scenes/
  render/
  hls/
  metadata.json
  licenses.json
```

### 10.2 Media server

- HTTP con range requests.
- HLS: `master.m3u8`, `index.m3u8`, segmentos, `poster.jpg`.
- M3U/VOD.
- URL de descarga.
- Token por proyecto.
- TLS si se expone fuera de la LAN.

### 10.3 Acceso remoto

- LAN: IP local + token.
- Fuera de la LAN: Cloudflare Tunnel (quick tunnel gratis para pruebas; dominio/túnel nombrado para producción).
- Sin R2 como base.

### 10.4 Telegram

- Bot nuevo para Fénix Reels.
- Notificaciones de jobs.
- Enlaces de descarga.
- Archivos pequeños.
- Lista blanca de dos móviles.

### 10.5 Publicación

- Publish kit: MP4, miniatura, título, descripción, hashtags, subtítulos.
- Publicación manual primero.
- APIs de redes después, solo si son gratuitas y estables.

## 11. Seguridad y multi-cliente

### 11.1 BYOK

- Cada usuario carga sus claves.
- Android: Keystore + AES-GCM.
- Linux: libsecret/Keyring.
- Servidor: secretos 600 o vault.
- Hasta 3 claves por proveedor.

### 11.2 Multi-canal

- `Channel`: marca, línea, voz, plantillas.
- `Project`: brief, canal, estado.
- `User/Role`: dueño, editor, revisor, publicador.
- `Approval`: técnico.
- Aislamiento por canal/cliente.
- Export/import de configuración.

### 11.3 Sin filtros

La app no incluye filtros legales, políticos ni de contenido. Solo trazabilidad técnica: qué se generó, con qué fuentes, con qué versión, quién aprobó y cuándo.

## 12. Oracle, Modal y Kaggle

### 12.1 Oracle

- No se activa ahora.
- **Always Free** para producción: API, cola, media server, render liviano, watchdog.
- **USD 300 de crédito** para instancias pesadas temporales: modelos, render, pruebas.
- El crédito no se usa para producción permanente.
- Scripts de despliegue preparados para cuando se active.

### 12.2 Modal

- No se toca el modelo uncensored.
- Apps separadas para render/modelos auxiliares.
- Spend Limit.
- Se apaga cuando no se usa.
- No es producción permanente.

### 12.3 Kaggle

- Batch GPU.
- 30 h/semana.
- Transcripción, pruebas, benchmarks.
- No 24/7.

### 12.4 Netbook

- Control y pruebas.
- Worker local lento.
- Media server de prueba.
- No render final.

## 13. Costos

| Rubro | Costo |
|---|---|
| Software | $0 |
| Netbook | $0 |
| Oracle Always Free | $0 cuando se active |
| Oracle crédito USD 300 | No se consume ahora |
| Modal | $0 dentro del crédito; Spend Limit |
| Kaggle | $0 |
| Telegram | $0 |
| Cloudflare Tunnel | $0 |
| Supabase | $0 si se usa solo metadata |
| Dominio | opcional USD 10–15/año |
| API paga | máximo USD 5/mes, opcional |
| **Total** | **USD 0–5/mes** |

Reglas:

- Sin R2 como base.
- Sin APIs pagas por defecto.
- Sin gastar el crédito de Oracle en producción.
- Sin reemplazar el modelo uncensored.
- Alertas al 80% de cuota.

## 14. Hitos

Ver [`MILESTONES.md`](MILESTONES.md).

Resumen:

| Hito | Nombre | Duración estimada |
|---|---|---|
| 0 | Fundaciones | 2–3 semanas |
| 1 | Router y orquestador | 3–4 semanas |
| 2 | Investigación | 3–4 semanas |
| 3 | Noticias y humor | 4–5 semanas |
| 4 | Video avanzado | 4–6 semanas |
| 5 | Política y reacción | 4–6 semanas |
| 6 | Android | 4–6 semanas |
| 7 | Workers remotos y automatización | 3–4 semanas |
| 8 | Productización | 3–4 semanas |

Total realista: **5–7 meses** de trabajo asistido.

## 15. Riesgos

Ver [`RISKS.md`](RISKS.md).

Principales:

- Netbook sin capacidad para video.
- Oracle sin capacidad A1.
- Cuotas free cambian.
- Relays inestables.
- Calidad de video.
- Complejidad de reacción split-screen.
- Producto vendible y soporte.
- Seguridad de claves.

## 16. Decisiones abiertas

1. Nombre final: Fénix Reels, Fénix News o ambos.
2. Primer frente: noticias, política, humor o reacción.
3. ¿Canal único o varios canales desde el inicio?
4. ¿Worker remoto en Oracle o Modal/Kaggle primero?
5. ¿Scripts de Oracle ahora o al activar?
6. ¿App Modal separada para render?
7. ¿90 s por defecto?
8. ¿Edge-TTS principal y Piper respaldo?
9. ¿Reacción con cámara o voz sintética?
10. ¿Publicación manual primero?

## 17. Próximo paso

Ejecutar el **Hito 0** y pedir los primeros informes de Gemini Deep Research.
