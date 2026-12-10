# Análisis unificado de los informes base

> Este documento resume y verifica los dos informes que originaron el proyecto:
> `App Android Producción e Investigación.pdf` y `Productora Audiovisual IA Gratuita Distribuida.docx`.
> No reemplaza al plan maestro; lo fundamenta.

## 1. Qué proponen los informes

En conjunto, proponen:

- Una app móvil para ordenar, seguir y descargar trabajos.
- Un backend con trabajos asíncronos identificados por `job_id`.
- Un router de modelos con fallback.
- Un motor de investigación con fuentes y trazabilidad.
- Un motor de video con FFmpeg, voz, subtítulos y stock.
- Infraestructura gratuita: OCI, Cloudflare, Supabase, Modal, Kaggle, GitHub Actions.
- Varias líneas editoriales.
- Un marco legal/editorial.

## 2. Qué unificamos

| Tema | Informe 1 | Informe 2 | Decisión del proyecto |
|---|---|---|---|
| Control | App Android + REST | Claude Mobile + MCP | App propia + REST; MCP opcional |
| Hosting | OCI + Cloudflare + R2 | OCI + Cloudflare + Supabase + Modal | Worker remoto + disco del servidor + HLS |
| Video | FFmpeg + stock + TTS | FFmpeg + MoneyPrinterTurbo | Skills de video + FFmpeg/Remotion |
| Investigación | Open Deep Research + ledger | Gemini API + RSS | Motor propio + ledger + Gemini Deep Research como herramienta de construcción |
| Costo | USD 0–5 | USD 0, con riesgos | USD 0–5/mes |
| Legal | Menciona seguridad | Marco legal detallado | Fuera de la app; decisión del titular |
| App | Delgada | Claude Mobile | KMP + Compose, Linux primero |

## 3. Verificación

| Afirmación | Nivel | Evidencia local | Implicancia |
|---|---|---|---|
| OCI Always Free 2 OCPU/12 GB | 🟡 | No hay credenciales OCI en la máquina | OCI no es base actual |
| Cloudflare Workers/D1/R2 | 🟡 | Token, cuenta y herramientas | Se puede usar, no verificado en línea |
| Supabase Free | 🟡 | Credenciales y esquemas | Sirve para metadata, no video |
| Modal USD 30 | 🟡 | Token, app y endpoint | Se usa con Spend Limit |
| Kaggle 30 h/semana | 🟡 | Notebook y scripts | Batch, no 24/7 |
| Claude Free 1 conector | 🟡 | Sin configuración local | Descartado como control |
| OpenCode CVE | 🟡 | OpenCode v2.5.0 instalado | No exponer OpenCode |
| App Android delgada | ✅/🟡 | Fénix Studio y Fénix Mobile MCP | Reutilizar |
| Router con fallback | ✅ | `fenix-router` activo | Ya existe |
| Job queue | 🟠 | `job_*`, `fenix-cola`, outbox | Falta worker único |
| Ledger de fuentes | 🟠 | `axiom_research` sin ledger persistente | Agregar |
| Video social | 🟠 | FFmpeg y MP4 académico | Hueco principal |
| Telegram | ✅ | Bot activo | Sirve para MVP, no para videos grandes |

## 4. Qué ya existe en la máquina

- Dos apps Android: Fénix Studio y Fénix Mobile MCP.
- Servidor MCP con 146 herramientas.
- Router `fenix-router` en 8766.
- OmniRoute en 20128.
- Codex Proxy Pool configurado.
- Kaggle T4 x2.
- Modal L4.
- Supabase y Cloudflare.
- Telegram.
- Investigación con Crawl4AI/Browser Use.
- Documentos, OCR, TTS, FFmpeg.
- Cola remota `fenix-cola`.
- Android SDK, JDK, Gradle.

## 5. Gaps reales

1. Worker único y confiable.
2. Ledger persistente de fuentes.
3. Pipeline de video social de calidad.
4. Reacción split-screen.
5. App KMP Linux/Android.
6. Media server HLS/M3U/VOD.
7. Router multimodal con 3 claves y cuotas.
8. Automatización y observabilidad.
9. Productización multi-cliente.

## 6. Qué se mejoró de los informes

- Se eliminó la capa legal/editorial de la app.
- Se eliminó R2/Supabase Storage como base.
- Se eliminó Claude Mobile.
- Se eliminó la PWA como app principal.
- Se eliminó el MVP desechable.
- Se agregó KMP + Compose.
- Se agregó Linux primero.
- Se agregó worker remoto.
- Se agregó router con intención y 3 claves.
- Se agregó `limited_free` para cuotas de tiempo desconocido.
- Se agregó multi-canal con una cuenta por red.
- Se agregó Oracle Always Free para producción y crédito para modelos pesados.
- Se agregó Modal sin tocar el uncensored.

## 7. Decisiones abiertas

- Nombre final.
- Primer frente.
- Canal único o varios.
- Worker remoto inicial.
- Oracle ahora o después.
- App Modal separada.
- Duración base.
- Voz principal.
- Reacción con cámara o voz.
- Publicación manual primero.

## 8. Actualización 2026-12-10

Se recibieron y analizaron **seis informes** de Gemini Deep Research:

- Router y orquestador multimodal.
- Motor de deep research.
- Skills de video vertical.
- Manual de noticias y humor.
- Pipeline de reacción split-screen.
- Arquitectura KMP Linux/Android.

El análisis completo está en `docs/deep-research/reports/2026-12-10_ANALISIS.md`.
Los hallazgos se incorporaron al plan maestro, al router, al motor de investigación, al modelo de datos y a las guías de desktop/Android.
