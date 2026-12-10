# Chat-first UX

## 1. Principio

La app se usa desde un chat. El usuario escribe lenguaje natural y puede convocar funciones con `@`. No hay botones separados arriba para crear categorías o cargar enlaces: todo vive en el chat y en el menú `+`.

## 2. `@` no bloquea la escritura

Al escribir `@`:

- Se abre una lista de sugerencias **no modal** encima del campo.
- El foco sigue en el campo de texto.
- El usuario puede seguir escribiendo para filtrar.
- Al hacer clic o Enter sobre una sugerencia, se inserta.
- Escape o clic fuera cierra la lista.

Nunca se abre un `DropdownMenu` que capture el foco y bloquee el teclado.

## 3. Comandos `@`

| Comando | Uso |
|---|---|
| `@noticias`, `@politica`, `@humor`, `@reacciones` | Fija la categoría/contexto |
| `@crear_categoria` | Crea una categoría; la IA puede preguntar y investigar |
| `@investigar` | Investiga el tema o el enlace |
| `@analizar_enlace` | Analiza una URL compartida |
| `@generar_video` | Genera un video |
| `@replicar` | Replica/difunde un contenido |
| `@contradecir` | Contradice con evidencia |
| `@analizar` | Analiza contexto |
| `@reaccionar` | Prepara una reacción split-screen |

## 4. Ejemplo de pedido

```text
@economia usá el enlace https://ejemplo.com/nota y generá un video de 45 segundos
para Instagram con la intención de contradecir lo que dice la noticia.
Usá @investigar para obtener información suficiente para contradecirla.
```

El orquestador extrae:

- categoría: `economia`
- URL: `https://ejemplo.com/nota`
- duración: 45 s
- plataforma: Instagram
- intención: contradecir
- comandos: `investigar`, `generar_video`
- formato: 9:16

## 5. Menú `+`

En el pie del chat hay un botón `+` que abre un menú con:

- Categorías (elegir).
- Crear categoría (inserta `@crear_categoria`).
- Adjuntar archivo.
- Analizar enlace (inserta `@analizar_enlace`).
- Investigar (inserta `@investigar`).
- Generar video (inserta `@generar_video`).
- Ajustes.
- Panel de uso.

## 6. Adjuntos

Se pueden adjuntar:

- Imágenes.
- Videos.
- Audios.
- `.md`
- `.docx`
- `.pdf`
- `.html`

El chat muestra los adjuntos como chips. Al enviar, se registran en el mensaje y quedan disponibles para que la IA los analice. La ingesta real se implementa en el Hito 2.

## 7. Sidebar

El botón hamburguesa abre una barra lateral con:

- **Historial:** sesiones anteriores; se puede entrar a cada una.
- **Tareas:** terminadas, en proceso y fallidas; se puede abrir el chat/resultado de cada una.
- **Ajustes:** APIs, servicios, servidores, preferencias.
- **Panel de uso:** cuotas y consumo de Oracle, Modal, Kaggle y APIs de IA.

## 8. Categorías

- El usuario no ve “slug”; ve el alias `@noticias`.
- El alias se genera solo desde el nombre.
- La duración de una categoría es una **duración por defecto opcional**.
- La duración real se puede cambiar en el pedido: “45 segundos”, “2 minutos”.
- `@crear_categoria` permite crearla desde el chat; la IA puede preguntar tipo, tono, duración y plantilla.

## 9. Lo que no se hace

- No hay botones separados de “Nueva categoría” o “Enlace” arriba.
- No se bloquea el teclado con menús modales.
- No se obliga a completar slug ni duración.
- No se hardcodean categorías ni comandos.
