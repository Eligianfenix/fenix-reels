# ADR-0007 — Oracle Always Free para producción

## Contexto
El titular tiene cuenta Oracle, pero no activó el crédito de USD 300. El crédito es para modelos pesados temporales.

## Decisión
Producción usa Always Free. El crédito de USD 300 se usa para instancias pesadas temporales, no para producción permanente. No se activa ahora.

## Consecuencias
- No se consume el crédito en producción.
- La arquitectura no depende de OCI hasta que se active.
- Se preparan scripts de despliegue.
