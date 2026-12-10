# ADR-0001 — Kotlin Multiplatform + Compose Multiplatform

## Contexto
Se necesita una app Linux para desarrollo y una app Android para uso final, sin reescribir.

## Decisión
Usar Kotlin Multiplatform + Compose Multiplatform.

## Consecuencias
- Un solo lenguaje y núcleo compartido.
- Reutilización de módulos de Fénix Studio.
- Linux para depurar; Android para distribuir.
- Requiere disciplina de módulos y expect/actual para vault.
