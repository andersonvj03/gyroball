# 001 · Generador de niveles — Plan

## Enfoque

Laberinto "perfecto" por backtracker recursivo (DFS iterativo con pila) sobre una cuadrícula, seguido de *braiding* parcial para abrir bucles en niveles fáciles. BFS para hallar la meta más lejana y la ruta de la solución. Todo en Kotlin puro dentro de `core/`.

## Implementación

1. `core/maze/Maze.kt` — cuadrícula con bitmask de paredes, `carve()`, `neighbors()`, `bfs()`.
2. `core/maze/MazeGenerator.kt` — DFS iterativo con `kotlin.random.Random(seed)` + `braid(fraction)`.
3. `core/level/LevelSpec.kt` — curva de dificultad (`LevelSpec.forLevel(n)`).
4. `core/level/LevelFactory.kt` — elige salida, meta (BFS), solución, agujeros y `par`.
5. `app/src/test/.../LevelFactoryTest.kt` — valida los 100 niveles.

## Decisiones

- **Semilla `n × 7919 + 1301`** — niveles estables entre versiones; documentado como límite duro.
- **Agujeros fuera de la solución, priorizando celdas pegadas a ella** — trampas que castigan el descuido sin bloquear el camino.
- **Braiding en vez de laberintos más pequeños** — los niveles fáciles siguen siendo amplios pero con varias rutas.
- Descartado: laberintos dibujados a mano (100 niveles = demasiado peso y tiempo).

## Riesgos

- **`kotlin.random.Random` cambia su algoritmo** — improbable (XorWow estable), pero los tests de determinismo fijan una huella del nivel 1 y 100.
