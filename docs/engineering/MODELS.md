# Modelos y prioridad

## 1. Selector

Arriba de la caja de chat hay un selector con:

- **Automático (router)**.
- Modelos de chat con skills, ordenados por prioridad.

## 2. Prioridad

- Si el usuario elige un modelo, ese modelo **tiene prioridad**.
- Los demás no responden mientras el elegido esté disponible.
- Si el elegido falla, no tiene cuota o no soporta la capacidad pedida, el router aplica fallback.
- El router sigue eligiendo clave, relay y proveedor.

## 3. Datos

`data/seed/models.json`:

```json
{
  "id": "deepseek-v4-flash",
  "label": "DeepSeek V4.1 Flash",
  "provider": "opencode-go",
  "kind": "chat",
  "capabilities": ["chat", "skills", "research"],
  "priority": 1,
  "free": false
}
```

Reglas:

- Solo modelos `kind = "chat"` aparecen en el selector.
- Un modelo sin `skills` no puede ejecutar el plan.
- El modelo no se hardcodea en la UI.

## 4. Costo

- El modelo elegido no puede superar el presupuesto del paso.
- Si el modelo es pago y el paso es gratuito, el router pide confirmación o cae a un modelo gratis.
- Los modelos uncensored de Modal no se apagan desde la app.
