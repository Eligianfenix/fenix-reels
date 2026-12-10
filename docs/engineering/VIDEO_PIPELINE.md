# Pipeline de video

## 1. Objetivo

Producir videos verticales de 60–180 segundos con calidad alta, voz consistente, subtítulos, música y assets correctos. El sistema arma una secuencia de escenas, no un clip suelto de 30 segundos.

## 2. Formatos

| Formato | Resolución | Uso |
|---|---|---|
| Vertical | 1080×1920 | Reels, Shorts, TikTok |
| Cuadrado | 1080×1080 | Feed |
| Vertical feed | 1080×1350 | Feed |
| Horizontal | 1920×1080 | YouTube largo |

## 3. Estructura narrativa

1. Gancho (0–3 s).
2. Contexto (3–15 s).
3. Desarrollo (15–60 s).
4. Giro o dato fuerte.
5. Cierre.
6. Llamado a la acción opcional.

## 4. Pipeline

### 4.1 Brief

- Tema.
- Ángulo.
- Audiencia.
- Duración.
- Formato.
- Tono.
- Fuentes.

### 4.2 Investigación

- Fuentes.
- Datos.
- Citas.
- Ledger.

### 4.3 Guion

- Hook.
- Bloques.
- Frases cortas.
- Lenguaje oral.
- Pronunciación.

### 4.4 Storyboard

- Escenas.
- Duración.
- Shot list.
- Texto en pantalla.
- B-roll.
- Transiciones.

### 4.5 Assets

- Stock.
- Imágenes generadas.
- Mapas.
- Gráficos.
- Capturas.
- Música.
- SFX.

### 4.6 Voz

- Edge-TTS principal.
- Piper de respaldo.
- Kokoro opcional.
- Diccionario de pronunciación.
- Consistencia entre escenas.

### 4.7 Timing

- Duración de voz.
- Subtítulos.
- Cortes.
- Pausas.
- Sincronización.

### 4.8 Ensamble

- Remotion para motion graphics.
- FFmpeg para cortes, concatenación, transiciones y audio.
- video-use para footage existente.
- video-shotcraft para shot planning.

### 4.9 Audio

- Música.
- SFX.
- Ducking.
- Loudness −14 LUFS.
- True peak −1 dB.

### 4.10 QA

- Duración.
- Subtítulos.
- Safe zones.
- Frames negros.
- Picos.
- Assets faltantes.
- Manifiesto de licencias.
- Miniatura.

### 4.11 Revisión

- Timeline en la app.
- Aprobar/rechazar.
- Comentarios por escena.

### 4.12 Export

- MP4 1080p.
- HLS.
- Miniatura.
- Metadatos.
- Publish kit.

## 5. Skills

Ver [`SKILLS.md`](SKILLS.md).

## 6. Calidad

- No usar clips irrelevantes.
- No dejar escenas vacías.
- No usar subtítulos ilegibles.
- No saturar de efectos.
- No usar música sin licencia.
- No publicar sin revisión.

## 7. Duración

- Base: 90 s.
- Rango: 60–180 s.
- Teaser: 30 s opcional.
- Si el material es corto, acoplar con transiciones y narrativa.

## 8. Reacción split-screen

- Ingesta de video.
- Transcripción.
- Selección de clips.
- Guion por clip.
- Cámara o voz.
- Layout.
- Subtítulos.
- Render.

## 9. Humor

- Premisa.
- Setup.
- Giro.
- Remate.
- Timing.
- Subtítulos.
- SFX.
- Revisión humana.

## 10. Aportes de los informes (2026-12-10)

### 10.1 Video de 60–180 s a partir de clips cortos

- Estructurar en beats de 3–20 s.
- Usar clips generativos de 4–8 s solo para momentos heroicos.
- Cubrir el cuerpo con metraje hablado o animaciones deterministas.
- Homogeneizar audio y color entre fragmentos.
- Renderizar un plano piloto antes de lanzar 12–25 clips.

### 10.2 Split-screen

- Normalizar a CFR 30 fps.
- 9:16 con mitad superior/inferior.
- Layouts: top-bottom, side-by-side, PiP, freeze.
- Ducking del audio fuente cuando habla el comentarista.
- Subtítulos sobre la línea divisoria o el tercio del reactor.

### 10.3 Humor

- No podar el silencio previo al remate.
- SFX cada 3–5 s; máximo 3 audios de meme por clip de 15 s.
- Subtítulos de 2–3 palabras.
- La palabra del remate se agranda y cambia de color.
- Revisar el video en silencio antes de aprobar.

### 10.4 Noticias

- Alerta 15–30 s.
- Explicador 60–90 s.
- Análisis 3–5 min.
- Gancho de impacto en 0–3 s.
- Documentos oficiales en pantalla.
- Cierre de servicio, no “me gusta”.

### 10.5 QA

- `blackdetect`, `freezedetect`, `silencedetect`.
- EBU R128: −14 LUFS, TP −1 dBTP.
- Verificar subtítulos al inicio y al final.
- Muestreo de frames.
- Revisión humana.

### 10.6 Herramientas

- `ffmpeg-skill` para cortes y QA.
- `video-use` para edición y subtítulos.
- `HyperFrames + herk-edit-kit` o `Remotion + video-shotcraft` para gráficos.
- WhisperX para ASR.
- OpenTimelineIO para el corte.

## 11. Pendientes

- Elegir primer estilo visual.
- Definir plantillas.
- Implementar QA.
- Implementar HLS.
- Probar en Moto G77.
- Probar HyperFrames vs. Remotion.
- Instalar WhisperX y ffmpeg-normalize.
