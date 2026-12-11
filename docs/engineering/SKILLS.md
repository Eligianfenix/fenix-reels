# Skills

## 1. Definición

Una skill es una capacidad ejecutable que el plan puede usar. No es solo un comando `@`: el modelo puede detectar intención y proponerla.

Tipos:

- **Lectura:** `doc_read`, `web_extract`, `link_intake`.
- **Análisis:** `research`, `response_brief`, `analyze_claims`.
- **Creación:** `doc_create`, `script`, `image_generate`, `tts`, `audio_generate`, `video_render`, `deck_render`, `plan_create`, `build_plan`, `build_apply`.
- **Gestión:** `category_create`, `schedule_task`.

## 2. Invocación

1. **Explícita:** `@investigar`, `@analizar_enlace`, `@crear_categoria`, `@generar_video`.
2. **Por intención:** el orquestador detecta verbos y contexto (“resumí este PDF”, “programá una tarea”).
3. **Por modo autorizado:** el usuario elige un modo en `+`.

## 3. Autorización

- Lectura y análisis: se ejecutan cuando el usuario lo pide.
- Creación: requiere modo activo, comando explícito o confirmación en el chat.
- Nunca se ejecuta una skill de creación “porque al modelo le pareció”.

## 4. Skills que no son categorías

- Leer y crear documentos.
- Extraer texto de PDF, DOCX, HTML y Markdown.
- Investigar con fuentes.
- Generar y editar imágenes.
- Generar voz y música.
- Renderizar video y HLS.
- Crear diapositivas.
- Programar tareas.
- Crear categorías.

## 5. Contrato

Toda skill declara:

- `id`
- `capability` (`text`, `image`, `audio`, `video`, `document`, `deck`, `web_extract`)
- Entradas y salidas
- Costo máximo
- Si acepta relays
- Si requiere autorización

El catálogo vive en datos (`data/seed/skills.json` en el Hito 1), no en el código de la UI.

## 6. Roadmap

- Hito 1: catálogo, detección de intención y autorización.
- Hito 2: `doc_read`, `web_extract`, `research`, `doc_create`.
- Hito 3: imágenes y voz.
- Hito 4: video y HLS.
- Hito 5: publicación.
