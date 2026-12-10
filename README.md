# Fénix Reels

**Fénix Reels** es una aplicación de escritorio Linux y Android para producir, investigar, editar y distribuir contenido audiovisual con inteligencia artificial. Está pensada para un flujo profesional de noticias, política, humor y reacción/análisis, con control humano y trazabilidad técnica.

> Estado: **fundaciones**. La arquitectura final está definida; la implementación comienza por los módulos base.

## Qué hace

- Investiga un tema con fuentes y ledger persistente.
- Recibe un enlace (nota, reel, video, post) y genera material para replicarlo, difundirlo, contradecirlo, analizarlo o reaccionar.
- Permite crear categorías desde la app, sin recompilar.
- Convierte el tema en guion, storyboard y lista de planos.
- Genera voz, subtítulos y assets.
- Ensambla videos verticales de 60–180 segundos con skills de video.
- Publica o entrega el resultado con URLs de descarga y HLS/M3U/VOD.
- Administra proveedores de IA, cuotas, claves y fallback.
- Corre en Linux (control y pruebas) y Android (control, revisión y reproducción).

## Qué no hace

- No agrega filtros legales, políticos o de contenido.
- No hardcodea modelos de proveedores.
- No depende de una sola API ni de un solo proveedor.
- No usa R2/Supabase Storage como almacenamiento principal.
- No reemplaza el modelo uncensored existente en Modal.

## Arquitectura en una frase

**Kotlin Multiplatform + Compose Multiplatform** con una app Linux que también puede actuar como servidor, un worker de render remoto, un media server HLS/M3U/VOD y una app Android que controla, revisa y reproduce.

## Estructura del repositorio

```
docs/plan/            Plan completo, hitos, riesgos y costos
docs/engineering/     Arquitectura, datos, router, video, medios, seguridad
docs/engineering/ADR/ Decisiones de arquitectura
docs/deep-research/   Prompts y reportes de Gemini Deep Research
docs/versioning/      Versionado, releases y changelog
src/                  Código (shared, desktop, android, server, tools)
scripts/              Automatización
assets/               Recursos de marca y plantillas
data/                 Datos locales de desarrollo (no versionar)
research/             Investigaciones y evidencia
ops/                  Despliegue, systemd, backups
tests/                Pruebas de integración
```

## Empezar a leer

1. [`INDEX.md`](INDEX.md) — índice general.
2. [`docs/plan/MASTER_PLAN.md`](docs/plan/MASTER_PLAN.md) — plan completo.
3. [`docs/engineering/ARCHITECTURE.md`](docs/engineering/ARCHITECTURE.md) — arquitectura.
4. [`AGENTS.md`](AGENTS.md) — reglas para agentes que trabajen en el repo.

## Requisitos de desarrollo

- Linux (Debian/Ubuntu) para la app de escritorio.
- JDK 17+.
- Android SDK para el target Android.
- Node 22+ para Remotion.
- FFmpeg.
- Python 3.12+ para servicios de investigación.
- Git.

## Licencia

Ver [`LICENSE`](LICENSE). Todos los derechos reservados hasta que el titular defina otra licencia.

## Autor

Eli Gian — San Juan, Argentina.
