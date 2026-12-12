# 005 · Progreso, audio y háptica

**Estado:** implementado ✅

## Qué hace

Guarda en el teléfono qué niveles están desbloqueados, las estrellas y el mejor tiempo de cada uno, y los ajustes. Reproduce sonidos suaves generados por código (golpe contra pared según la fuerza, caída en agujero, victoria) y vibraciones cortas.

## Por qué

El progreso persistente da motivo para volver; el sonido y la vibración refuerzan la sensación física sin necesidad de archivos de audio.

## Criterios de aceptación

- [x] Completar el nivel *n* desbloquea el *n+1* y guarda estrellas y tiempo sólo si mejoran.
- [x] El progreso sobrevive a cerrar la app y reiniciar el teléfono.
- [x] Sonido y vibración se pueden desactivar por separado.
- [x] Los golpes suenan más fuerte cuanto más fuerte es el impacto, con límite de frecuencia (máx. 1 cada 60 ms).
- [x] Ningún archivo de audio en el APK; sin permisos peligrosos (solo `VIBRATE`).

## Fuera de alcance

- Sincronización en la nube / Google Play Games.
- Música de fondo (backlog: modo zen).
