# Canales, cuentas y líneas editoriales

## 1. Definiciones

- **Cuenta social:** una cuenta por red. Instagram, Facebook, X y YouTube.
- **Línea editorial:** Noticias, Política, Humor, Reacciones.
- **Marca/canal:** Fénix News, Fénix Política, Fénix Humor, Fénix Reacciones.
- **Destino:** cuenta + línea + formato.

No se crea una cuenta por línea editorial. Las cuatro líneas publican bajo las mismas cuentas.

## 2. Cuentas

| Red | Cuenta | Uso |
|---|---|---|
| Instagram | Cuenta del titular | Reels, carruseles, stories |
| Facebook | Cuenta del titular | Reels, videos, enlaces |
| X | Cuenta del titular | Clips, hilos, quote cards |
| YouTube | Cuenta del titular | Shorts, videos largos |

## 3. Líneas editoriales

| Línea | Marca | Tono | Formatos |
|---|---|---|---|
| Noticias | Fénix News | Informativo, urgente, claro | Alerta 15–30 s, explicador 60–90 s, análisis 3–5 min, carrusel |
| Política | Fénix Política | Perspectiva partidaria, contraste, contexto | Comentario 60–180 s, clip 30–60 s, quote vs. contexto, carrusel |
| Humor | Fénix Humor | Irónico, ágil, memes, timing | Sketch, meme, parodia, compilación, reacción |
| Reacciones | Fénix Reacciones | Análisis, comentario, pantalla dividida | Split-screen, PiP, freeze frame, quote highlight |

## 4. Matriz de publicación

| Línea | Instagram | Facebook | X | YouTube |
|---|---|---|---|---|
| Noticias | Reel 60–90 s + carrusel | Reel + enlace | Clip 30–60 s + hilo | Short + video largo |
| Política | Reel 60–180 s | Reel | Clip + quote | Short + análisis |
| Humor | Reel 30–90 s | Reel | Clip | Short |
| Reacciones | Reel 60–180 s | Reel | Clip | Short + video largo |

## 5. Perfiles de marca

Cada marca tiene:

- Logo.
- Colores.
- Tipografías.
- Intro/outro.
- Lower thirds.
- Música.
- Voz.
- Plantillas.
- Reglas de estilo.
- Ejemplos de referencia.

## 6. Primer cliente

**Fuerzas del Cielo San Juan.**

- Canal inicial: Fénix News + Fénix Política.
- Cuentas: las del titular.
- Roles: dueño, editor, revisor, publicador.
- Aprobación humana antes de publicar.

## 7. Roles

| Rol | Permisos |
|---|---|
| Dueño | Todo |
| Editor | Crear/editar proyectos |
| Revisor | Aprobar/rechazar |
| Publicador | Exportar/publicar |

## 8. Publish kit

Cada pieza genera:

- MP4.
- Miniatura.
- Título.
- Descripción.
- Hashtags.
- Subtítulos.
- Metadatos.
- Destino sugerido.

## 9. Categorías dinámicas

Las líneas editoriales y los temas no se hardcodean. La app tiene una pantalla de **Categorías** para crear, editar, duplicar, ordenar y archivar categorías sin publicar una nueva versión.

Una categoría puede ser:

- Línea editorial: Noticias, Política, Humor, Reacciones.
- Tema: Economía, Deportes, Cultura, Minería.
- Formato: Alerta, Explicador, Análisis, Carrusel.
- Etiqueta: Viral, Efemérides, Respuesta.

Cada categoría tiene un `profile_json` con formato, duración, voz, plantilla, prompt, CTA y hashtags. El orquestador y el render lo usan.

Ver [`CATEGORIES.md`](CATEGORIES.md).

## 10. Pendientes

- Definir branding de cada marca.
- Definir plantillas.
- Definir calendario.
- Definir métricas.
- Cargar las categorías iniciales como datos.
- Implementar la pantalla de Categorías.
