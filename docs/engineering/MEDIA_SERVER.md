# Media server y entrega

## 1. Objetivo

Servir videos y artefactos desde el servidor propio, con HLS/M3U/VOD, descarga directa y URLs protegidas. Sin R2 ni Supabase Storage como base.

## 2. Almacenamiento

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

## 3. HLS

Generar con FFmpeg:

```bash
ffmpeg -i render/final.mp4 \
  -c:v libx264 -preset medium -crf 20 \
  -c:a aac -b:a 192k \
  -hls_time 6 -hls_playlist_type vod \
  -hls_segment_filename hls/seg_%03d.ts \
  hls/index.m3u8
```

Artefactos:

- `master.m3u8`
- `index.m3u8`
- `seg_*.ts`
- `poster.jpg`
- `metadata.json`

## 4. M3U/VOD

- `playlist.m3u` con metadatos.
- `vod.json` con título, duración, formatos, URLs.
- La app puede reproducir HLS con Media3/ExoPlayer o mpv/VLC.

## 5. API

| Endpoint | Uso |
|---|---|
| `GET /media/{project}/master.m3u8` | HLS |
| `GET /media/{project}/poster.jpg` | Miniatura |
| `GET /media/{project}/download` | Descarga directa |
| `GET /media/{project}/metadata` | Metadatos |
| `GET /health` | Salud |

## 6. Seguridad

- Token por proyecto.
- URLs firmadas con expiración.
- TLS fuera de la LAN.
- Rate limiting.
- No listar directorios.
- No exponer rutas internas.

## 7. Acceso remoto

- LAN: IP local + token.
- Fuera de la LAN: Cloudflare Tunnel.
- Quick tunnel para pruebas.
- Túnel nombrado/dominio para producción.
- Alternativa: WireGuard/Tailscale.

## 8. Retención

- Conservar final + metadata.
- Purgar intermedios.
- Configurable por proyecto.
- Alerta de disco.

## 9. Backups

- SQLite + proyectos.
- Local + disco externo.
- Snapshot futuro en Oracle.

## 10. Telegram

- Enlaces de descarga.
- Archivos pequeños.
- Notificaciones.
- No reemplaza al media server.
