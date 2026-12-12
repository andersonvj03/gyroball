# Roadmap

## Hecho ✅

1. **001 · Generador de niveles** — 100 laberintos deterministas con curva de dificultad (`features/001-generador-niveles/`).
2. **002 · Física y sensor** — bola con inercia controlada por acelerómetro, calibración y control táctil de respaldo (`features/002-fisica-y-sensor/`).
3. **003 · Render del tablero** — tablero en relieve, bola metálica, meta y agujeros con paletas por mundo (`features/003-render-tablero/`).
4. **004 · Pantallas y flujo** — inicio, selector de niveles, juego, pausa, victoria y ajustes (`features/004-pantallas-y-flujo/`).
5. **005 · Progreso, audio y háptica** — desbloqueo, estrellas, récords, sonidos sintetizados y vibración (`features/005-progreso-audio-haptica/`).

## Siguiente 🔜

6. **006 · Pruebas en dispositivo y ajuste fino** — afinar constantes físicas y `par` con jugadores reales en 2–3 teléfonos.

## Backlog / ideas 💡

- **Modos de tablero** — niveles con suelo de hielo (menos fricción) o arena (más fricción).
- **Logros locales** — "sin caer en agujeros", "3 estrellas en un mundo".
- **Modo zen** — laberinto sin cronómetro con música ambiental.
- **Accesibilidad** — modo alto contraste y tamaño de bola mayor.
- **Publicación** — icono final, capturas y ficha de Google Play; firma release.

> Cada feature nueva se crea como `features/NNN-nombre-feature/` con `spec.md`, `plan.md` y `tasks.md` antes de tocar código.
