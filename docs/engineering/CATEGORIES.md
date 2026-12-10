# Categorías dinámicas

## 1. Objetivo

Que el usuario pueda crear, editar, duplicar, ordenar y archivar categorías **desde la app**, sin recompilar ni publicar una nueva versión.

Una categoría no es código: es un registro de datos con un perfil de producción. La app tiene una UI genérica que lee y escribe categorías; por eso agregar una categoría nueva no requiere tocar la app.

## 2. Qué es una categoría

Una categoría puede representar:

- Una línea editorial: Noticias, Política, Humor, Reacciones.
- Un tema: Economía, Deportes, Cultura, Minería.
- Un formato: Alerta, Explicador, Análisis, Carrusel.
- Una etiqueta: Efemérides, Viral, Respuesta.

El campo `kind` distingue el tipo. Una categoría puede tener un padre para armar un árbol.

## 3. Modelo de datos

### `categories`

| Campo | Tipo | Descripción |
|---|---|---|
| id | TEXT/UUID | PK |
| slug | TEXT | Único, estable, sin espacios |
| name | TEXT | Nombre visible |
| description | TEXT | Descripción |
| kind | TEXT | editorial, format, topic, tag |
| parent_id | TEXT | Categoría padre, opcional |
| channel_id | TEXT | Canal asociado, opcional |
| color | TEXT | Color de marca |
| icon | TEXT | Ícono |
| sort_order | INTEGER | Orden |
| profile_json | TEXT | Perfil de producción |
| active | BOOLEAN | |
| version | INTEGER | Concurrencia optimista |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

### `profile_json`

```json
{
  "default_format": "9:16",
  "default_duration_sec": 90,
  "default_voice": "es-AR-ElenaNeural",
  "template_set": "news_explainer",
  "prompt_profile": "news_neutral",
  "cta": "question",
  "hashtags": ["#SanJuan"],
  "allowed_modes": ["replicar", "contradecir", "analizar"],
  "tone": "informativo",
  "style_notes": ""
}
```

### Relaciones

- `projects.category_id`
- `link_intakes.category_id`
- `assets.category_ids` (JSON)
- `channels` pueden tener categorías asociadas.

## 4. CRUD

### API

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/categories` | Listar |
| `POST` | `/categories` | Crear |
| `GET` | `/categories/{id}` | Detalle |
| `PATCH` | `/categories/{id}` | Editar |
| `DELETE` | `/categories/{id}` | Archivar (soft delete) |
| `POST` | `/categories/{id}/duplicate` | Duplicar |
| `POST` | `/categories/reorder` | Reordenar |

### Reglas

- `slug` único.
- `name` no vacío.
- Sin ciclos en `parent_id`.
- Profundidad máxima configurable.
- No borrar si tiene proyectos activos; archivar.
- `version` para evitar pisadas.
- Auditoría en `audit_log`.

## 5. UI

Pantalla **Categorías**:

- Lista con árbol.
- Buscar.
- Crear.
- Editar.
- Duplicar.
- Archivar.
- Reordenar.
- Elegir color e ícono.
- Configurar perfil: formato, duración por defecto opcional, voz, plantilla, prompt, CTA, hashtags.
- Vista previa.

La UI no conoce categorías específicas. Solo muestra los registros.

El usuario no completa “slug”: el alias `@noticias` se genera desde el nombre. La duración es una **duración por defecto opcional**; el pedido en el chat puede fijar otra (“45 segundos”, “2 minutos”).

## 6. Offline-first

- La app crea categorías en la base local.
- Se encolan para sincronizar.
- Si hay conflicto, gana la versión más reciente o se muestra al usuario.
- La app puede trabajar sin conexión.
- Al reconectar, sincroniza.

## 7. Categorías y producción

- El orquestador usa `profile_json` para elegir plantilla, voz, formato y duración.
- El router usa la categoría para seleccionar modelos/capacidades.
- El editor de video usa `template_set`.
- El publish kit usa `hashtags`, `cta` y `tone`.
- Las métricas se agrupan por categoría.

## 8. Categorías y enlaces

Cuando el usuario envía un enlace:

1. Elige una categoría o deja que el orquestador la sugiera.
2. La categoría define el modo y el estilo.
3. El brief de respuesta hereda el perfil.
4. El render usa la plantilla de la categoría.

## 9. Datos iniciales

Las categorías iniciales se cargan como **datos**, no como código:

- Noticias.
- Política.
- Humor.
- Reacciones.

El usuario puede renombrarlas, archivarlas o crear nuevas.

## 10. Validaciones

- Slug único.
- Sin ciclos.
- Sin nombres duplicados en el mismo padre.
- Perfil válido.
- Plantilla existente o fallback.
- Modo permitido.

## 11. Auditoría

Cada cambio registra:

- Quién.
- Qué.
- Antes/después.
- Fecha.
- Versión.

## 12. Multi-cliente

- Categorías globales o por canal.
- Un cliente puede tener su propio árbol.
- Export/import de categorías.
- No se comparten datos entre clientes.

## 13. Selector en el chat

La app tiene un chat. En el pie hay un botón `+` que concentra las funciones y las categorías activas. Al escribir `@` aparece una lista **no modal** de sugerencias; el foco sigue en el campo y se puede seguir escribiendo.

`@crear_categoria` crea una categoría desde el chat. La IA puede preguntar tipo, tono, duración por defecto y plantilla, o investigar antes de crearla. La categoría nueva aparece inmediatamente.

No hay botón separado de “Nueva categoría” arriba de la pantalla.
