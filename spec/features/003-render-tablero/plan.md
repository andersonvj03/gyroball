# 003 · Render del tablero — Plan

## Enfoque

Compose `Canvas`. Capa estática (base, paredes, agujeros, marco) dibujada en un `ImageBitmap` cacheado con `CanvasDrawScope`; capa dinámica (meta pulsante, bola, sombra) dibujada cada frame.

## Implementación

1. `ui/theme/WorldPalette.kt` — 10 paletas y nombres de mundo.
2. `ui/game/BoardRenderer.kt` — `drawStaticBoard()` y `drawDynamic()`.
3. `ui/game/BoardView.kt` — composable que gestiona el caché y el `Canvas`.

## Decisiones

- **Caché en `ImageBitmap`** — cientos de paredes con sombra por frame serían costosos.
- **Colores derivados** (sombra/brillo) con `lerp` — menos números mágicos.

## Riesgos

- **Memoria del bitmap** en pantallas grandes — un único bitmap del tamaño del tablero (~4 MB en 1080p), se libera al salir.
