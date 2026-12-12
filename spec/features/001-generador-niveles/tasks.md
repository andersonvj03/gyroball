# 001 · Generador de niveles — Tareas

- [x] Modelo `Maze` con bitmask y BFS.
- [x] `MazeGenerator` (DFS + braiding).
- [x] `LevelSpec` con la curva de dificultad.
- [x] `LevelFactory` con salida/meta/agujeros/par.
- [x] Tests: determinismo, resolubilidad, agujeros válidos, curva creciente.
- [x] Validar contra los criterios de aceptación de `spec.md`.
- [x] Mover la feature a "Hecho" en `../../constitution/roadmap.md`.

## Mantenimiento (checklist recurrente)

- [ ] Si se toca la curva, ejecutar `./gradlew testDebugUnitTest` y revisar que ningún nivel queda sin solución.
- [ ] Si cambia la generación, actualizar la huella del test de determinismo **y** migrar el progreso guardado.
