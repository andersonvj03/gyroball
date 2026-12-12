# 004 · Pantallas y flujo — Plan

## Enfoque

Navegación con un `sealed interface Screen` en estado de Compose (sin librería de navegación) y `BackHandler` por pantalla. Una sola `Activity`.

## Implementación

1. `MainActivity.kt` — orientación vertical, edge-to-edge, crea repositorios y `GyroBallApp`.
2. `ui/GyroBallApp.kt` — estado de pantalla y transiciones `AnimatedContent`.
3. `ui/screens/HomeScreen.kt`, `LevelSelectScreen.kt`, `GameScreen.kt`, `SettingsScreen.kt`.
4. `ui/components/` — botones, estrellas, diálogos.

## Decisiones

- **Sin navigation-compose** — 4 pantallas no lo justifican; menos dependencias.
- **`FLAG_KEEP_SCREEN_ON` solo en `GameScreen`** vía `DisposableEffect`.

## Riesgos

- **Pérdida de estado al rotar** — orientación fija en vertical.
