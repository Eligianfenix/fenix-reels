# Build y estado de implementación

## Requisitos

- JDK 21 (`/home/eli/opt/jdk-21.0.12.1+1`).
- Android SDK 37 (`/home/eli/android-dev`).
- Gradle 9.7.1 (wrapper incluido).
- 4 GB RAM; el build usa `-Xmx1536m` y `workers.max=1`.

## Comandos

```bash
./gradlew :shared:core:compileKotlinJvm
./gradlew :shared:security:compileKotlinJvm
./gradlew :shared:network:compileKotlinJvm
./gradlew :shared:media:compileKotlinJvm
./gradlew :shared:skills:compileKotlinJvm
./gradlew :shared:router:compileKotlinJvm
./gradlew :shared:database:compileKotlinJvm
./gradlew :desktop:app:compileKotlin
./gradlew :desktop:server:compileKotlin
./gradlew :desktop:worker:compileKotlin
```

Tests:

```bash
./gradlew :shared:core:jvmTest
./gradlew :shared:router:jvmTest
./gradlew :shared:database:jvmTest
```

Ejecutar:

```bash
./gradlew :desktop:app:run
./gradlew :desktop:server:run
./gradlew :desktop:worker:run
```

## Estado verificado

| Módulo | Estado |
|---|---|
| `shared:core` | Compila y tests JVM OK |
| `shared:security` | Compila |
| `shared:network` | Compila |
| `shared:media` | Compila |
| `shared:skills` | Compila |
| `shared:router` | Compila y tests JVM OK |
| `shared:database` | Compila, test JVM OK y repositorios |
| `desktop:app` | Compila, se abrió y persiste categorías/enlaces |
| `desktop:server` | Compila, responde y persiste en SQLite |
| `desktop:worker` | Compila |
| `android:app` | Pendiente (Hito 6) |
| `build-logic` | Pendiente |

## Qué incluye la fundación

- Modelos de dominio: categorías, canales, proyectos, jobs, proveedores, claves, artefactos, enlaces, briefs, cola.
- Interfaz de vault de secretos + implementación JVM con archivo 600.
- Cliente HTTP Ktor.
- Interfaz de reproductor.
- Contrato de skills.
- Orquestador de intención determinista + router stub.
- Esquema SQLDelight: categorías, cola de render y enlaces.
- App Linux con pantalla de categorías y envío de enlaces.
- Servidor Ktor con `/health` y `/categories`.
- Worker con loop de cola.

## Pendientes inmediatos

- `build-logic` con plugins de convención.
- Repositorios SQLDelight para categorías, enlaces y cola.
- Persistencia real en la app (hoy es en memoria).
- `android:app` y Media3.
- Tests.
- CI `ci-verify.yml`.
- Empaquetado AppImage/.deb.

## Semilla de categorías

Las categorías iniciales viven en `data/seed/categories.json`. No están hardcodeadas en la UI. La app y el servidor las cargan desde ese archivo; el usuario puede crear nuevas desde la app.

## Verificación del servidor

```bash
./gradlew :desktop:server:run
curl http://127.0.0.1:8080/health
curl http://127.0.0.1:8080/categories
```

Verificado el 2026-12-10: `/health` devuelve `status=ok` y `/categories` devuelve las categorías de la semilla.

## Chat-first

La app se usa desde el chat:

- `@` abre sugerencias **inline** encima del campo; no captura el foco y se puede seguir escribiendo.
- Los comandos `@crear_categoria`, `@investigar`, `@analizar_enlace`, `@generar_video`, `@replicar`, `@contradecir`, `@analizar` y `@reaccionar` se resuelven en el orquestador.
- El menú `+` tiene medios (Fotos, Cámara, Archivos, Audio) y modos de creación (guión, plan, build, imágenes, video, música, canvas, deep research, tarea).
- Los enlaces se pegan directo en el chat; se detecta la URL y se crea el `LinkIntake`.
- Adjuntos admitidos: imágenes, videos, audios, `.md`, `.txt`, `.docx`, `.pdf`, `.html`.
- Selector de modelo arriba de la caja de chat; el elegido tiene prioridad en el router.
- Crear requiere autorización: sin modo, la app es chat normal.
- Los artefactos de documento se guardan en `data/artifacts/` y se pueden ver, descargar y compartir.
- La barra hamburguesa abre Historial, Cola de tareas y Ajustes.
- El Panel de uso está arriba a la derecha: servidores con interruptor y APIs con claves.

No hay botones separados de “Nueva categoría” ni “Enlace” arriba de la pantalla.

## Persistencia de chat, tareas y artefactos

- Tablas nuevas: `chat_session`, `chat_message`, `task`, `artifact`, `setting`.
- Repositorios: `SessionRepository`, `TaskRepository`, `ArtifactRepository`, `SettingsRepository`.
- El historial y la cola de tareas leen de SQLite.
- El modelo elegido se guarda en `setting`.
- Los artefactos se registran con su ruta en disco.

Tests: `./gradlew :shared:database:jvmTest`.

## Persistencia verificada

La app y el servidor comparten `data/fenix-reels.db`.

Verificado el 2026-12-10:

- El servidor crea la base y siembra las categorías si está vacía.
- `POST /categories` persiste una categoría.
- `PATCH` conserva los campos no enviados.
- `DELETE` archiva (`active=false`).
- Al reiniciar el servidor, la categoría creada sigue existiendo.
- La app lee las categorías persistidas.

## Seeds

- `data/seed/categories.json` — fichas de categoría.
- `data/seed/models.json` — modelos de chat y prioridad.
- `data/seed/infra.json` — servidores y APIs del panel.

## Servidor con token opcional

Si existe la variable `FENIX_SERVER_TOKEN`, el servidor exige:

```bash
curl -H "Authorization: Bearer $FENIX_SERVER_TOKEN" http://127.0.0.1:8080/categories
```

`/health` queda público. Sin la variable, el servidor funciona como antes.

## CI

`.github/workflows/ci.yml` corre en cada push y PR:

- Tests de `shared:core`, `shared:router` y `shared:database`.
- Compilación de `desktop:server` y `desktop:app`.

## Ingesta real de enlaces

- `shared:network`: `LinkFetcher`, `LinkParser`, `Sha256`, `SnapshotStore`.
- Tests offline: parser (metadatos, entidades, texto), hash y snapshot.
- Smoke test manual con `https://example.com` verificado.
- Snapshots en `data/snapshots/<hash>/`.

## Endpoints de ingesta y artefactos

- `POST /links/ingest`
- `GET /snapshots`
- `GET /artifacts`
- `POST /artifacts`
- `GET /artifacts/{id}/download`

Ejemplo:

```bash
curl -X POST http://127.0.0.1:8080/links/ingest \
  -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com/"}'
```
