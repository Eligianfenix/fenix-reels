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

## Chat y categorías

La app tiene un chat con selector de categoría colapsable y mención `@`. El botón “Nueva categoría” abre el alta; la categoría creada aparece de inmediato en el menú. El botón “Enlace” permite cargar una URL y elegir modo y categoría.

## Persistencia verificada

La app y el servidor comparten `data/fenix-reels.db`.

Verificado el 2026-12-10:

- El servidor crea la base y siembra las categorías si está vacía.
- `POST /categories` persiste una categoría.
- `PATCH` conserva los campos no enviados.
- `DELETE` archiva (`active=false`).
- Al reiniciar el servidor, la categoría creada sigue existiendo.
- La app lee las categorías persistidas.
