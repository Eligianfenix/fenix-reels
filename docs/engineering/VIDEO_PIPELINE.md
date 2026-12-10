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

## 10. Pendientes

- Elegir primer estilo visual.
- Definir plantillas.
- Implementar QA.
- Implementar HLS.
- Probar en Moto G77.
