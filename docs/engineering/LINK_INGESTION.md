# Ingesta de enlaces y contenido de terceros

## 1. Objetivo

Permitir que el usuario envíe un enlace —nota web, reel de Instagram, video de YouTube, post de X, TikTok, Facebook o archivo— y el sistema pueda:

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

El modo se elige en la app o por el bot. Si no se especifica, el orquestador propone uno.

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

- Botón “Enviar enlace”.
- Campo URL.
- Selector de modo.
- Vista de snapshot.
- Análisis de claims.
- Brief de respuesta.
- Generar guion.
- Generar video.
- Revisar y publicar.

## 7. Telegram

- El usuario manda un enlace.
- El bot responde con modos disponibles.
- El usuario elige.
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
