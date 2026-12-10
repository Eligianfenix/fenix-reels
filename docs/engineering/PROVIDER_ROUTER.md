# Router y orquestador de proveedores

## 1. Objetivo

Que el sistema reciba un pedido en lenguaje natural, entienda la intención, arme un plan de trabajo y ejecute cada paso con el mejor proveedor/modelo/clave disponible, respetando cuotas, salud, costo y configuración del usuario.

## 2. Dos capas

### 2.1 Orquestador de intención

Responsabilidades:

- Interpretar el pedido.
- Detectar la línea editorial: noticias, política, humor, reacción.
- Detectar formato y duración.
- Armar un plan JSON con pasos y skills.
- Detectar datos faltantes y pedir aclaración.
- Mostrar el plan al usuario antes de ejecutar.

Modelo:

- LLM nativa/local en Android o desktop si está disponible.
- LLM free rápida como respaldo.
- Si no hay modelo, usar un planificador determinista por reglas.

Salida esperada:

```json
{
  "vertical": "news",
  "title": "Aumento de tarifas en San Juan",
  "duration_sec": 90,
  "format": "9:16",
  "steps": [
    {"id": "research", "skill": "research", "required": ["text"]},
    {"id": "script", "skill": "script", "required": ["text"]},
    {"id": "voice", "skill": "tts", "required": ["audio"]},
    {"id": "assets", "skill": "assets", "required": ["image", "video"]},
    {"id": "render", "skill": "video_render", "required": ["video"]}
  ],
  "clarifications": []
}
```

### 2.2 Router de ejecución

Responsabilidades:

- Para cada paso, elegir modelo/proveedor/clave.
- Verificar capacidad, cuota, salud, costo y preferencia.
- Ejecutar con timeout.
- Registrar uso.
- Si falla, rotar.
- Guardar checkpoint.
- Reanudar.

## 3. Tipos de proveedor

| Tipo | Descripción | Ejemplo |
|---|---|---|
| `direct` | Proveedor con modelos propios | Gemini, Groq |
| `relay` | No tiene modelos propios; usa otros | Numes, Crawle, relays |
| `aggregator` | Catálogo de varios proveedores | OpenRouter |
| `local` | Modelo local | Ollama, SLM on-device |

Los relays se aceptan. Se marcan y se monitorean. No se asume la identidad del modelo subyacente.

## 4. Tipos de cuota

| Tipo | Descripción | Entra al pool |
|---|---|---|
| `renewable_free` | Cuota gratuita renovable conocida (diaria/mensual) | Sí |
| `limited_free` | Gratis por tiempo desconocido (Numes, Crawle, etc.) | Sí, con monitoreo |
| `trial` | Créditos de una sola vez que se agotan rápido | No por defecto |
| `paid` | Pago | No por defecto |
| `sponsor` | Clave de sponsor | Opcional |

### Reglas

- `renewable_free` y `limited_free` son los únicos que entran al pool de producción.
- `limited_free` se usa mientras esté saludable; se registra `last_verified` y se monitorea.
- `trial` se puede cargar, pero queda desactivado.
- `paid` se puede cargar, pero queda desactivado hasta que el usuario lo habilite.
- `sponsor` se puede cargar y usar si el usuario lo autoriza.
- El router aprende de `429`, `Retry-After`, `x-ratelimit-*`.
- Si una cuota se agota, rota.
- Si todas se agotan, pausa y notifica.

## 5. Claves

- Hasta 3 claves por proveedor por defecto.
- Cada clave tiene prioridad, estado, cooldown, uso diario/mensual y errores.
- Rotación por salud y cuota.
- Cifradas con Keystore/libsecret/vault.
- Nunca se loguea el valor.
- El usuario puede agregar, etiquetar, desactivar y priorizar.

### Algoritmo de selección de clave

1. Filtrar claves activas del proveedor.
2. Descartar claves en cooldown o agotadas.
3. Ordenar por prioridad, luego por menor uso, luego por menor error.
4. Elegir la primera.
5. Si falla, marcarla y pasar a la siguiente.
6. Si todas fallan, pasar a otro proveedor.

## 6. Selección de modelo/proveedor

### Criterios

1. Capacidad requerida (texto, imagen, video, visión, audio).
2. Calidad: `draft`, `standard`, `final`.
3. Cuota disponible.
4. Salud.
5. Costo (si es paid, solo si está habilitado).
6. Preferencia del usuario.
7. Latencia.

### Puntuación sugerida

```
score = capacidad_ok * 100
      + calidad_ok * 40
      + cuota_disponible * 30
      + salud_ok * 20
      + preferencia * 10
      - costo_normalizado * 5
      - latencia_normalizada * 3
```

La fórmula es orientativa. Se implementa con pesos configurables.

## 7. Registro real de uso

Cada llamada registra:

- job_id
- provider_id
- model_id
- key_id
- tokens_in/out
- latency_ms
- cost
- success
- error
- timestamp

El dashboard muestra:

- Uso por proveedor.
- Uso por clave.
- Cuota restante.
- Errores.
- Latencia.
- Costo.

## 8. Fallback y reactivación

### Etapas

Cada job tiene etapas con checkpoint:

- research
- script
- voice
- assets
- render
- qa
- publish

### Si falla una llamada

1. Reintentar con la misma clave una vez si es error transitorio.
2. Rotar a otra clave del mismo proveedor.
3. Rotar a otro modelo del mismo proveedor.
4. Rotar a otro proveedor.
5. Si todo falla, pausar el job y notificar.

### Si falla el worker

1. Detectar heartbeat perdido.
2. Reencolar el job.
3. Reanudar desde el último checkpoint.
4. No duplicar artefactos.

## 9. Sin hardcodeo

- No se incluyen nombres de modelos en el código.
- El catálogo se descubre con `/v1/models` o configuración.
- La app selecciona por capacidad.
- El usuario puede fijar un modelo, pero no es obligatorio.
- Si un modelo desaparece, el router sigue funcionando.

## 10. Relays

- Se aceptan.
- Se marcan como `relay`.
- Se registra `base_url` y `models` descubiertos.
- Se mide salud y latencia.
- Se usan para borrador, fallback o tareas no críticas.
- Para piezas finales, el usuario puede exigir proveedores directos.

## 11. Pagos y sponsors

- `paid` desactivado por defecto.
- Presupuesto por proveedor/mes.
- El router nunca usa paid sin autorización.
- `sponsor` se carga como clave; se mide uso y costo.
- Si un sponsor se agota, se notifica.

## 12. Seguridad

- Las claves no se loguean.
- Las claves no se envían al cliente.
- El servidor valida permisos por job.
- El worker recibe solo lo necesario.
- Los relays no reciben más datos de los necesarios.
- Los datos sensibles pueden excluirse de proveedores free.

## 13. Pendientes

- Definir el catálogo inicial de proveedores.
- Verificar cuotas reales de cada uno.
- Implementar el editor de cuotas.
- Implementar el dashboard.
- Implementar el aprendizaje de headers.
