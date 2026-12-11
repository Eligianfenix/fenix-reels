# Chat-first UX

## 1. Principio

La app se usa desde un chat. El usuario escribe en lenguaje natural y puede:

- Elegir una o más **fichas de categoría** con `@`.
- Invocar una **skill** con `@`.
- Adjuntar archivos con el menú `+`.
- Autorizar un **modo de creación**.

Sin un modo activo, la app es un **chat de IA normal**: no encola trabajo ni envía pedidos al servidor hasta que el usuario envía el mensaje. El mensaje es la autorización del chat.

## 2. `@` no bloquea

- La lista de sugerencias es **inline**, encima del campo, no modal.
- El foco queda en el texto: se puede seguir escribiendo para filtrar.
- Al elegir una sugerencia se inserta y el foco vuelve al campo.
- `@` lista categorías (fichas) y skills.
- Se pueden elegir **varias** categorías; quedan como chips activos y se pueden quitar con `×`.

## 3. Menú `+`

Arriba, cuatro accesos de medios:

| Botón | Qué hace |
|---|---|
| **Fotos** | Adjunta imágenes (jpg, png, webp, gif). |
| **Cámara** | Abre la cámara o adjunta video. En Linux abre el selector de video; la cámara en vivo llega con Android. |
| **Archivos** | Adjunta `.md`, `.txt`, `.docx`, `.pdf`, `.html`. |
| **Audio** | Adjunta un audio o permite crear uno para adjuntar. |

Debajo, la lista de modos de creación:

| Modo | Uso | Artefacto |
|---|---|---|
| Crear guión | Guión, documento o informe | Documento |
| Modo plan | Plan y especificación antes de ejecutar | Documento |
| Modo build | Construcción y código | Documento |
| Crear imágenes | Genera o edita imágenes | Imagen |
| Video | Genera videos y reels | Video |
| Crear música | Pistas de audio y voz | Audio |
| Canvas | Diapositivas y documentos visuales | Deck |
| Deep Research | Informes detallados con fuentes | Documento |
| Tarea | Programa o encola una tarea | Tarea |

Al final, acciones rápidas: `@investigar`, `@analizar_enlace`, `@crear_categoria`.

No hay opciones de “guardar” ni “reproducir” en este menú. No hay “aprendizaje guiado” ni “inteligencia personalizada”.

## 4. Autorización de creación

Una creación no se ejecuta sola:

1. Si el usuario eligió un modo, hay autorización.
2. Si usó un comando explícito (`@generar_video`, `@investigar`), hay autorización.
3. Si la IA detecta intención de crear sin modo ni comando, responde con una tarjeta de confirmación y **no envía nada**.
4. El usuario confirma con **Autorizar** o cancela con **No**.

Que un modo no esté activo no impide que el modelo proponga usarlo: solo impide ejecutarlo sin autorización.

## 5. Modelo

Arriba de la caja de chat hay un selector de modelos:

- **Automático (router)** por defecto.
- Al elegir un modelo, ese modelo **tiene prioridad** y los demás no responden, salvo fallo o falta de cuota.
- Solo se listan modelos de chat con uso de skills.
- El router sigue decidiendo clave, relay y fallback.

## 6. Skills

Las skills no dependen solo del `@`:

- El modelo puede detectar intención (“leé este PDF”) y proponer la skill.
- Las skills de lectura/análisis pueden ejecutarse cuando el usuario lo pide.
- Las skills de creación requieren la autorización del punto 4.

Ver [`SKILLS.md`](SKILLS.md).

## 7. Categorías como fichas técnicas

Cada categoría es una ficha que explica a la IA **qué y cómo razonar**:

- Guía de razonamiento.
- Checklist de control.
- Política de fuentes.
- Formato, duración por defecto, tono y plantilla.

El usuario ve el alias `@noticias`, nunca el “slug”. Puede elegir una o varias fichas.

## 8. Artefactos

Todo lo que produce la IA se ve en el chat y se puede **ver, descargar y compartir**:

- Documentos: `.md` real en `data/artifacts/`.
- Imágenes, videos y audios: tarjeta con reproductor/visor cuando exista el generador.
- Deks y tareas: tarjeta con sus acciones.

Ver [`ARTIFACTS.md`](ARTIFACTS.md).

## 9. Navegación

- **Hamburguesa:** Historial, Cola de tareas, Ajustes.
- **Arriba a la derecha:** acceso rápido al Panel de uso.
- **Panel de uso:** servidores con interruptor arriba; APIs debajo con alta de proveedor, cambio de clave y prueba de conexión.

## 10. Lo que no se hace

- No hay botones separados de “Nueva categoría” o “Enlace” arriba.
- No se bloquea el teclado con menús modales.
- No se ejecuta una creación sin autorización.
- No se obliga a completar slug ni duración.
- No se hardcodean categorías, modos, modelos ni comandos.
