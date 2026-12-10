# Riesgos y mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|---|---|---|---|
| La netbook no rinde para video | Alta | Alto | Worker remoto; local solo pruebas; proxies 720p |
| Oracle no tiene capacidad A1 | Alta | Alto | AMD Micro + worker Modal/Kaggle; esperar |
| El crédito de Oracle se consume en producción | Media | Alto | Always Free para producción; crédito solo para modelos pesados temporales |
| Modal consume crédito | Media | Medio | Apps separadas, Spend Limit, apagado |
| Se reemplaza el modelo uncensored | Baja | Muy alto | No tocar el endpoint actual; apps separadas |
| Cuotas free cambian | Alta | Medio | Router dinámico, cuotas reales, fallback |
| Relay inestable | Alta | Medio | Health checks; no depender para final |
| Trial disfrazado de free | Media | Medio | Campo `quota_type`; desactivado por defecto |
| Calidad de video baja | Alta | Alto | Storyboard, assets, QA, revisión |
| Reacción split-screen compleja | Alta | Medio | Pipeline dedicado; construir después |
| Producto vendible y soporte | Media | Alto | BYOK, multi-canal, documentación |
| Seguridad de claves | Media | Alto | Keystore/libsecret, tokens, TLS |
| Costo descontrolado | Media | Medio | Tope USD 5, alertas, sin pagos por defecto |
| Pérdida de datos | Media | Alto | Backups, SQLite, discos, snapshots |
| Falta de mantenimiento | Alta | Medio | systemd, healthchecks, CI, alertas |
| Dependencia de una sola red social | Media | Medio | Publish kit; publicación manual primero |

## Criterios de abandono

- No se logra un video publicable en 6 meses.
- El costo supera USD 5/mes sin autorización.
- La revisión humana supera 2 horas por pieza.
- La calidad no alcanza el estándar del canal.
- El sistema no se recupera de fallos sin intervención diaria.
