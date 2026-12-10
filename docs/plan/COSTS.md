# Costos y reglas de gasto

## Presupuesto

| Rubro | Costo |
|---|---|
| Software | $0 |
| Netbook | $0 |
| Oracle Always Free | $0 cuando se active |
| Oracle crédito USD 300 | No se consume ahora |
| Modal | $0 dentro del crédito; Spend Limit |
| Kaggle | $0 |
| Telegram | $0 |
| Cloudflare Tunnel | $0 |
| Supabase | $0 si se usa solo metadata |
| Dominio | opcional USD 10–15/año |
| API paga | máximo USD 5/mes, opcional |
| **Total** | **USD 0–5/mes** |

## Reglas

1. **Sin pagos por defecto.** Los proveedores pagos están desactivados.
2. **Sin R2 como base.** El almacenamiento principal es disco del servidor.
3. **Sin gastar el crédito de Oracle en producción.** Always Free para producción; crédito para modelos pesados temporales.
4. **Sin reemplazar el modelo uncensored de Modal.**
5. **Spend Limit en Modal.** Cada app separada tiene tope.
6. **Alertas al 80%** de cuota o presupuesto.
7. **Medición por job:** tokens, latencia, costo, proveedor, clave.
8. **Corte automático** si un job supera el umbral configurado.
9. **Autorización explícita** para cualquier gasto mayor a USD 5/mes.
10. **Sponsors:** se cargan como claves propias y se miden por separado.

## Costos ocultos

- Electricidad.
- Internet.
- Tiempo de mantenimiento.
- Retenciones de tarjeta.
- Posibles excesos de Modal.
- Cambios de free tier.
- Almacenamiento local.
