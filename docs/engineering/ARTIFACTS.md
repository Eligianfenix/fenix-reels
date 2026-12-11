# Artefactos

## 1. Definición

Un artefacto es todo resultado producido por una skill:

- Documento (`.md`, `.pdf`, `.docx`).
- Imagen.
- Audio.
- Video o HLS.
- Deck.
- Tarea programada.

## 2. En el chat

Cada artefacto se muestra como tarjeta dentro del mensaje:

- **Ver:** abre el archivo con la app del sistema.
- **Descargar:** copia a `~/Descargas/fenix-reels/`.
- **Compartir:** copia la ruta al portapapeles; luego se agrega compartir nativo en Android.

Los documentos se guardan en `data/artifacts/`.

## 3. Generación real

| Artefacto | Hito |
|---|---|
| Documento Markdown | Ya: borrador real |
| Documento PDF/DOCX | Hito 2 |
| Imagen | Hito 3 |
| Audio/voz | Hito 3 |
| Video/HLS | Hito 4 |
| Deck | Hito 3 |
| Publicación | Hito 5 |

Hasta que exista el generador, la tarjeta no simula un archivo: se informa que falta el generador.

## 4. Persistencia

- El artefacto se registra en la base (`artifacts`) en el Hito 1.
- El archivo vive en el disco del servidor.
- La URL de descarga se sirve por `/artifacts/{id}`.
- No se usa R2 ni Supabase Storage.

## 5. Seguridad

- Nombre de archivo generado, sin rutas del usuario.
- Tamaño máximo y tipo permitido.
- Descarga autenticada cuando el servidor esté expuesto.
