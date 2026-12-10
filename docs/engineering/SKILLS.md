# Skills

## 1. Objetivo

Encapsular capacidades en módulos con un contrato común, para poder usar, cambiar o reimplementar packs externos sin tocar el resto del sistema.

## 2. Contrato

Cada skill declara:

```json
{
  "id": "video.render.remotion",
  "name": "Remotion render",
  "version": "0.1.0",
  "capabilities": ["video"],
  "inputs": ["timeline", "assets", "voice", "subtitles"],
  "outputs": ["mp4", "hls"],
  "requirements": ["node", "chromium", "ffmpeg"],
  "cost": "free",
  "quota": "local",
  "sandbox": "subprocess",
  "enabled": true
}
```

## 3. Tipos

- **Native Kotlin:** lógica de dominio, planificación, validación.
- **HTTP:** servicios Python existentes.
- **CLI:** FFmpeg, Remotion, video-use.
- **Local sandbox:** procesos con allowlist.
- **MCP:** opcional, solo si aporta interoperabilidad.

## 4. Packs candidatos

| Pack | Aporte | Nota |
|---|---|---|
| Remotion official skills | Motion graphics, captions, audio | Requiere Node/Chromium |
| ffmpeg-skill | Cortes, concatenación, transcode | Determinista |
| video-use | Edición de footage, subtítulos | MIT |
| video-shotcraft | Shot planning | Cinemático |
| herk-edit-kit | Reels/Shorts | Redes |
| OpenMontage | Pipelines completos | Referencia |
| film-studio-skills | Estructura de producción | Verificar |
| vox-director | Explicadores | Estilo Vox |
| digital-human-koubo | Talking heads | Voceros |
| claude-animated-shorts | Animados | 2D/3D |
| hyperframes | HTML video | Alternativa |
| ComfyUI MCP | Imagen/video local | Pesado |

## 5. Reglas

- Ningún pack se integra sin auditar dependencias.
- Si un pack no se puede usar, se reimplementa la funcionalidad.
- El contrato no cambia al cambiar de pack.
- Las skills no acceden a secretos.
- Las skills no tienen shell arbitrario.
- Los argumentos se validan con esquema.
- Los outputs se verifican con hash.

## 6. Registro

- `skills/registry.json` o tabla.
- `enabled`, `version`, `requirements`.
- `last_check`.
- `health`.

## 7. Sandbox

- Subprocess con allowlist.
- Directorio de trabajo aislado.
- Límite de tiempo.
- Límite de memoria.
- Sin red salvo que la skill lo requiera.
- Logs sin secretos.

## 8. MCP

MCP es opcional. Se usa si:

- Hay una herramienta externa que solo expone MCP.
- Se quiere interoperar con otros agentes.
- Se reutiliza el servidor Fénix MCP.

No es la base de la app. Las skills nativas y los adaptadores CLI son la base.

## 9. Recomendación de los informes (2026-12-10)

El informe `2026-12-10_skills-video.md` concluye que **ningún pack cubre toda la cadena**. La combinación recomendada es:

| Etapa | Primera opción | Alternativa |
|---|---|---|
| Cortes, 9:16, loudness, QA | `ffmpeg-skill` | FFmpeg propio |
| Edición de footage, silencios, subtítulos | `video-use` | Edición propia |
| Motion graphics | `HyperFrames + herk-edit-kit` | `Remotion + video-shotcraft` |
| Explicadores | `vox-director` | Plantillas propias |
| Avatar/talking head | `digital-human-koubo` | MuseTalk/LatentSync |
| Animación 2D/3D | `claude-animated-shorts` | three.js + Remotion |
| Imagen/video local | `ComfyUI MCP` | Stock |

### Reglas

- `ffmpeg-skill` es la base determinista.
- `video-use` aporta edición y subtítulos.
- `HyperFrames + herk-edit-kit` es la primera opción para evitar la licencia comercial de Remotion.
- `Remotion + video-shotcraft` queda como alternativa si se asume su licencia.
- `OpenMontage` no se copia por AGPL-3.0; se usan ideas y se reimplementa.
- Los packs se envuelven con el contrato común.
- Si un pack no sirve, se reimplementa la funcionalidad.

### Stack

- Servidor Linux: FFmpeg, FFprobe, Python 3.10+, Node 22, Chrome headless, WhisperX.
- Android: captura, aprobación, reproducción y distribución.
- El render pesado no corre en Android.

### Producto vendible

- Máquina de estados tipada, no `SKILL.md` libres.
- ASR local (faster-whisper/WhisperX).
- Adaptadores de modelos intercambiables.
- EDL JSON validado por esquema.
- Workers deterministas sin shell.
