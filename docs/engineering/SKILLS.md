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
