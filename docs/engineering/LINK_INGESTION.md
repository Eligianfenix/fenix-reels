# Ingesta de enlaces y contenido de terceros

## 1. Objetivo

Permitir que el usuario comparta un enlace **directamente en el chat** —nota web, reel de Instagram, video de YouTube, post de X, TikTok, Facebook o archivo— y el sistema pueda:

- Investigarlo.
- Replicarlo o difundirlo.
- Contradecirlo con evidencia.
- Analizarlo.
- Usarlo como base para una reacción split-screen.
- Generar material propio (video, carrusel, guion, hilo, informe).

Es una función central para redes virales: muchas piezas nacen de una publicación ajena.

## 2. Modos de respuesta

| Modo | Qué hace | Salida |
|---|---|---|
| `replicar` | Resume, adapta y difunde el contenido con crédito a la fuente | Video corto, carrusel, hilo, guion |
| `contradecir` | Verifica claims, busca evidencia y arma una refutación | Video, carrusel, informe, guion |
| `analizar` | Explica contexto, implicancias, actores y cronología | Video, carrusel, informe |
| `reaccionar` | Comenta el contenido en split-screen | Video de reacción |
| `guardar` | Solo archiva el enlace y su snapshot | Ficha de fuente |

El modo se elige en el chat, con lenguaje natural o con `@replicar`, `@contradecir`, `@analizar` o `@reaccionar`. Si no se especifica, el orquestador propone uno. No hay un botón separado de “Enlace” arriba de la pantalla.

## 3. Pipeline

1. **Intake**
   - Validar URL.
   - Detectar tipo: artículo, video, reel, post, PDF, archivo.
   - Elegir categoría (o dejar que el orquestador la sugiera).
   - Registrar URL original, fecha, usuario, categoría y modo.

2. **Snapshot**
   - Descargar HTML/PDF o video/audio.
   - Guardar captura de pantalla.
   - Guardar hash SHA-256.
   - Extraer metadatos: título, autor, medio, fecha, idioma.
   - Para video: transcripción y keyframes.

3. **Análisis de fuente**
   - Claims principales.
   - Datos, citas y cifras.
   - Encuares, sesgos y omisiones.
   - Público objetivo.
   - Emociones y ganchos.
   - Evidencia de apoyo o contradicción.

4. **Brief de respuesta**
   - Modo.
   - Ángulo.
   - Formato y duración.
   - Fuentes.
   - Riesgos técnicos.
   - Plantilla.

5. **Guion y storyboard**
   - Gancho.
   - Bloques.
   - Escenas.
   - Texto en pantalla.
   - CTA.

6. **Assets**
   - Clip original.
   - Capturas.
   - B-roll.
   - Gráficos.
   - Voz.

7. **Render**
   - Noticias.
   - Humor.
   - Reacción.
   - Carrusel.

8. **Revisión**
   - Humana.
   - QA técnico.

9. **Publicación**
   - Publish kit.
   - Enlace a la fuente.
   - Crédito.

## 4. Tipos de enlace

| Tipo | Extracción |
|---|---|
| Artículo web | HTML, texto limpio, imágenes, fecha, autor |
| YouTube | yt-dlp, transcripción, keyframes |
| Instagram/Facebook | yt-dlp si es público; si no, captura y transcripción manual |
| X | texto, imágenes, video si está disponible |
| TikTok | yt-dlp, transcripción, keyframes |
| PDF | texto, OCR si hace falta |
| Archivo local | video, audio, imagen, documento |

## 5. Datos

### `link_intakes`

- `id`
- `url`
- `kind`
- `mode`
- `category_id`
- `user_id`
- `created_at`
- `status`

### `link_snapshots`

- `id`
- `intake_id`
- `artifact_id`
- `screenshot_path`
- `html_path`
- `video_path`
- `audio_path`
- `transcript_path`
- `sha256`
- `captured_at`

### `link_analyses`

- `id`
- `intake_id`
- `summary`
- `claims_json`
- `entities_json`
- `omissions_json`
- `sentiment`
- `audience`
- `created_at`

### `response_briefs`

- `id`
- `intake_id`
- `mode`
- `angle`
- `format`
- `duration_sec`
- `sources_json`
- `template`
- `status`

## 6. UI

- El usuario pega el enlace en el chat.
- Escribe qué hacer: “contradecí esto”, “generá un video de 45 s”, “usá @investigar”.
- Puede adjuntar imágenes, videos, audios, `.md`, `.docx`, `.pdf` o `.html`.
- El chat muestra snapshot, análisis, claims, brief, guion y video.
- No hay botón separado de “Enlace”.

## 7. Telegram

- El usuario manda un enlace o un archivo.
- El bot pregunta qué hacer si no está claro.
- El usuario elige modo con texto o `@`.
- El bot confirma que el trabajo quedó encolado.
- Al terminar, envía el enlace de descarga o el archivo.

## 8. Preservación

- Guardar snapshot y hash.
- Registrar fecha.
- Registrar autor y medio.
- Mantener el enlace original.
- No depender de que la página siga online.
- Permitir auditoría posterior.

## 9. Integración con los frentes

- **Noticias:** fuente para alerta, explicador o análisis.
- **Política:** fuente para comentario o contraste.
- **Humor:** fuente para parodia o meme.
- **Reacción:** fuente para split-screen.

## 10. Riesgos técnicos

- Plataformas que bloquean descargas.
- Videos que requieren login.
- Contenido que se borra.
- Transcripciones con errores.
- Derechos de autor y de imagen.
- Enlaces maliciosos.

## 11. Mitigaciones

- Snapshot local.
- Hash y fecha.
- Transcripción revisada.
- Análisis de claims.
- Moderación de URLs.
- Sandbox de descarga.
- Registro de fuentes.

## 8. Implementado (0.6.0)

- `LinkFetcher` descarga HTML con Ktor CIO, timeouts y User-Agent propio.
- `LinkParser` extrae título, descripción, medio, autor, fecha, canonical, imagen,
  video y texto; decodifica entidades.
- `Sha256` calcula el hash del HTML para deduplicar y auditar.
- `SnapshotStore` guarda en `data/snapshots/<hash>/`:
  - `page.html`
  - `content.md`
  - `meta.json`
- La tabla `link_snapshot` registra URL, URL final, metadatos, hash y rutas.
- La app ejecuta la ingesta en segundo plano al detectar un enlace en el chat y
  agrega un mensaje con el resumen, el hash y accesos para ver el HTML y el texto.

### Límites actuales

- No ejecuta JavaScript.
- No descarga video ni audio todavía.
- No transcribe.
- No hay endpoint HTTP de ingesta; se ejecuta en el cliente.
- Falta deduplicar por hash antes de volver a descargar.

## 9. Endpoints del servidor (0.7.0)

- `POST /links/ingest` con `{"url":"https://..."}`:
  descarga, extrae, guarda snapshot y devuelve el registro (201). Error 400 si la URL no es http(s); 502 si falla la descarga.
- `GET /snapshots`: lista los snapshots registrados.
- `GET /artifacts`: lista artefactos.
- `POST /artifacts`: registra un artefacto existente. La ruta debe estar dentro de `data/` (rechaza path traversal con 400).
- `GET /artifacts/{id}/download`: descarga el archivo con `Content-Disposition: attachment`.

Verificado con `curl`:

- Ingesta de `https://example.com` → título “Example Domain” y hash.
- Registro y descarga de un `.md` → 200 y contenido correcto.
- `/etc/passwd` → 400.

### Próximo

- Deduplicación por hash.
- Extracción de video/audio y transcripción (Hito 2/3).
- Endpoint `POST /links/ingest` para workers remotos.
- Detección de muro de pago y contenido dinámico.
