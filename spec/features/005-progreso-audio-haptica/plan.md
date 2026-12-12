# 005 · Progreso, audio y háptica — Plan

## Enfoque

`SharedPreferences` envuelto en `ProgressRepository` y `SettingsRepository` que exponen `StateFlow`. Audio: PCM sintetizado al arrancar (senos con envolvente) reproducido con `AudioTrack` en modo estático. Vibración con `VibrationEffect` (API 26+) y respaldo.

## Implementación

1. `core/progress/ProgressStore.kt` — interfaz clave-valor (testeable) + lógica de estrellas.
2. `platform/PrefsStore.kt` — implementación con `SharedPreferences`.
3. `platform/SoundFx.kt` — síntesis y reproducción.
4. `platform/Haptics.kt` — vibraciones.

## Decisiones

- **SharedPreferences y no DataStore/Room** — datos diminutos; cero dependencias.
- **Sonido sintetizado** — APK más ligero y timbre coherente; descartado `ToneGenerator` (sonido áspero).

## Riesgos

- **Latencia de AudioTrack** en gama baja — buffers pequeños y pre-cargados.
