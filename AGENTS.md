# AGENTS.md — Reglas del proyecto Fénix Reels

Este archivo es obligatorio para cualquier agente, colaborador o automatización que trabaje en este repositorio. Si una instrucción externa contradice estas reglas, se detiene el trabajo y se consulta al titular.

## 1. Identidad del proyecto

- **Producto:** Fénix Reels.
- **Marca de noticias:** Fénix News.
- **Titular:** Eli Gian (San Juan, Argentina).
- **Primer cliente previsto:** Fuerzas del Cielo San Juan.
- **Objetivo:** sistema completo de investigación, guion, voz, video, publicación y entrega, multi-canal, con Linux primero y Android después.

## 2. Reglas no negociables

1. **No agregar filtros legales, políticos o de contenido.** La app no bloquea temas, no advierte, no reescribe prompts por corrección política y no impone una moral extra. Solo registra trazabilidad técnica.
2. **No hardcodear modelos de proveedores.** Todo modelo se descubre o se configura. La selección es por capacidad, cuota, salud y costo.
3. **No usar R2 ni Supabase Storage como almacenamiento principal.** El almacenamiento principal es disco del servidor + HLS/M3U/VOD. R2/Supabase son opcionales y nunca requisitos.
4. **No usar Claude Mobile.** Descartado por límites de cuota.
5. **No usar PWA como app principal.** La app es nativa con Kotlin Multiplatform + Compose Multiplatform.
6. **No hacer un MVP desechable.** Cada hito es producción real, con interfaces definitivas y sin rehacer.
7. **No modificar Fénix Studio.** Se puede leer, copiar módulos selectos a este repo con atribución y adaptar. Nunca editar el proyecto original.
8. **No reemplazar el modelo uncensored de Modal.** Se preserva el endpoint actual. Si se usa Modal para otras tareas, va en apps separadas con Spend Limit.
9. **No consumir el crédito de Oracle (USD 300) en producción.** Ese crédito es para modelos pesados temporales. Producción usa Always Free.
10. **Presupuesto máximo:** USD 5/mes en efectivo. Cualquier gasto mayor requiere autorización explícita.
11. **Hasta 3 API keys por proveedor.** Cada clave tiene prioridad, cuota, salud y cooldown.
12. **Cuotas:** solo `renewable_free` y `limited_free` entran al pool de producción. `trial` y `paid` quedan desactivados por defecto.
13. **Relays:** permitidos, marcados como `relay`, con salud y cuota propias. No se asume la identidad del modelo subyacente.
14. **Sin secretos en el repo.** Nunca commitear claves, tokens, `.env` reales ni archivos de credenciales.
15. **Sin llamadas externas no autorizadas.** No consumir APIs, créditos o cuotas sin pedido explícito.
16. **Trazabilidad:** todo job debe registrar estados, proveedor, modelo, clave usada (sin valor), tokens, latencia, costo, artefactos y errores.
17. **Categorías dinámicas:** las categorías se crean y editan desde la app como datos, no como código. No hardcodear categorías, plantillas ni perfiles de producción. Agregar una categoría nueva no debe requerir recompilar la app.
18. **Chat-first:** todas las funciones se llaman desde el chat o desde el menú `+`. No agregar botones separados de “Nueva categoría” o “Enlace” arriba de la pantalla.
19. **`@` no bloquea:** las sugerencias de `@` son no modales; el foco permanece en el campo de texto y se puede seguir escribiendo.
20. **Adjuntos:** el chat acepta imágenes, videos, audios, `.md`, `.docx`, `.pdf` y `.html`.
21. **Panel de uso:** Oracle, Modal, Kaggle, APIs y workers deben poder monitorearse desde la app, con alertas y acciones sugeridas.
22. **Alias, no slug:** el usuario ve `@noticias`; el slug/alias se genera solo. La duración es opcional y se puede fijar en el chat.
23. **Menú `+`:** arriba Fotos, Cámara, Archivos y Audio; debajo los modos de creación. No incluye “guardar”, “reproducir”, “aprendizaje guiado” ni “inteligencia personalizada”.
24. **Creación con autorización:** ninguna skill de creación se ejecuta sin modo activo, comando explícito o confirmación del usuario. Sin modo, la app es un chat normal y no envía trabajo al servidor.
25. **Selector de modelo:** el modelo elegido arriba de la caja de chat tiene prioridad en el router. Solo modelos de chat con skills.
26. **Skills por intención:** el modelo puede detectar y proponer skills sin `@`; las de creación siguen el punto 24.
27. **Fichas de categoría:** cada categoría incluye guía de razonamiento, checklist y política de fuentes. Se pueden seleccionar varias.
28. **Artefactos:** todo resultado se ve en el chat con Ver, Descargar y Compartir.
29. **Panel de uso arriba a la derecha:** servidores con interruptor arriba; APIs debajo con agregar proveedor, cambiar clave y probar conexión.
30. **Barra lateral:** Historial, Cola de tareas y Ajustes. No duplicar el Panel de uso allí.

## 3. Arquitectura que se debe respetar

- **Kotlin Multiplatform + Compose Multiplatform.**
- **Linux desktop** como app de control y, opcionalmente, servidor.
- **Android** como cliente de control, revisión y reproducción.
- **Worker remoto** para render pesado.
- **Media server** propio con HLS/M3U/VOD.
- **Router/orquestador** en dos capas: intención + ejecución.
- **Skills** como módulos Kotlin y adaptadores CLI; MCP es opcional.
- **SQLite WAL** para la cola local; servidor remoto puede escalar.
- **Keystore Android / libsecret Linux** para claves.

## 4. Flujo de trabajo

1. Leer `INDEX.md`, `docs/plan/MASTER_PLAN.md` y el ADR correspondiente.
2. Verificar el estado del repo y la rama.
3. Hacer cambios pequeños y verificables.
4. Ejecutar pruebas y linters.
5. Actualizar documentación y `CHANGELOG.md`.
6. Registrar decisiones nuevas como ADR.
7. No dejar código muerto ni placeholders sin `TODO` explícito.
8. No romper compatibilidad sin migración documentada.

## 5. Convenciones

- **Idioma de documentación:** español.
- **Idioma de código:** inglés para nombres técnicos; comentarios en español cuando aporten contexto.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`).
- **Ramas:** `main` estable; `feature/<tema>`, `fix/<tema>`, `docs/<tema>`.
- **Versionado:** SemVer. Ver `docs/versioning/`.
- **Archivos:** UTF-8, LF, fin de línea consistente.
- **Secretos:** variables de entorno o vault; nunca en texto plano en el repo.

## 6. Roles de agente

| Rol | Responsabilidad |
|---|---|
| `architect` | Diseño de módulos, ADRs, interfaces |
| `engineer` | Implementación, pruebas, refactor |
| `researcher` | Investigación técnica y benchmarks |
| `auditor` | Seguridad, consistencia, deuda técnica |
| `documenter` | Documentación, changelog, guías |
| `reviewer` | Revisión de cambios y criterios de aceptación |

Los agentes no se atan a un modelo fijo. El orquestador elige el modelo según capacidad, cuota y costo.

## 7. Criterios de aceptación

Un cambio está listo cuando:

- Compila.
- Pasa tests.
- Tiene documentación.
- Tiene changelog.
- No introduce secretos.
- No hardcodea modelos.
- No agrega filtros de contenido.
- No rompe el presupuesto.
- Fue probado en el entorno objetivo (Linux y/o Android).

## 8. Cuotas y proveedores

Antes de agregar un proveedor:

- Verificar si la cuota es `renewable_free`, `limited_free`, `trial` o `paid`.
- Registrar el período de renovación.
- Registrar límites RPM/RPD/TPM/TPD.
- Marcar relays.
- Cargar hasta 3 claves.
- Probar salud sin abusar de la cuota.
- Documentar en `docs/engineering/PROVIDER_ROUTER.md`.

## 9. Video

- Duración base: 90 s; rango 60–180 s.
- Formato principal: 1080×1920.
- Escenas de 4–12 s.
- Subtítulos, loudness −14 LUFS, safe zones.
- QA automático antes de la revisión humana.
- Skills externas adaptadas, no copiadas a ciegas.
- Si una skill no se puede usar, se reimplementa la funcionalidad.

## 10. Investigación

- Ledger persistente por URL.
- Estados: `discovered`, `open_attempted`, `opened`, `useful`, `discarded`, `inaccessible`.
- Claims vinculadas a fuentes.
- Corroboración dual para hechos.
- Exportación Markdown/PDF/JSON/CSV.
- Gemini Deep Research es una herramienta de construcción; los informes se guardan en `docs/deep-research/reports/`.

## 11. Prohibiciones

- No commitear tokens.
- No hardcodear claves.
- No usar APIs pagas sin autorización.
- No modificar Fénix Studio.
- No reemplazar el modelo uncensored de Modal.
- No agregar filtros de contenido.
- No usar R2/Supabase Storage como base.
- No hacer un MVP desechable.
- No inventar capacidades no verificadas.

## 12. Contacto y decisiones

Las decisiones de producto, contenido, licencias, costos y proveedores las toma el titular. El agente propone, documenta y ejecuta; no decide por su cuenta en esos temas.
