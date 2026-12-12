# GyroBall
Juego Android offline de laberintos con bola controlada por el acelerómetro (inclinando el teléfono), inspirado en los laberintos físicos de bolsillo. 100 niveles de dificultad creciente en 10 mundos, para jugadores casuales que quieren un reto relajante sin conexión.

## Stack
- Lenguaje: Kotlin 2.0.21 (JVM 17)
- Framework / runtime: Android (minSdk 24, targetSdk 35) + Jetpack Compose (BOM 2024.12.01, Material 3); render del juego en `Canvas` de Compose
- Build: Gradle 8.10.2 (wrapper) + AGP 8.7.3, versiones en `gradle/libs.versions.toml`
- Base de datos: ninguna — `SharedPreferences` para progreso y ajustes
- Tests: JUnit 4 (lógica pura de `core/`)

## Comandos
- `./gradlew installDebug` — compila e instala en el teléfono conectado (no hay servidor dev)
- `./gradlew testDebugUnitTest` — ejecuta los tests (deben pasar antes de cada commit)
- `./gradlew lintDebug` — revisa el código con Android Lint (antes de cada PR)
- `./gradlew assembleRelease` — compila para producción (R8 activado)

## Estructura del proyecto
- `app/src/main/java/com/andersonvj/gyroball/core/` — lógica pura sin Android: `maze/` (generador), `level/` (curva de dificultad y 100 niveles), `physics/` (bola, paredes, agujeros, meta), `progress/` (reglas de progreso)
- `app/src/main/java/com/andersonvj/gyroball/platform/` — acelerómetro, sonido sintetizado, vibración, `SharedPreferences`
- `app/src/main/java/com/andersonvj/gyroball/ui/` — tema y paletas, pantallas (`screens/`), render del tablero (`game/`), componentes
- `app/src/test/` — tests unitarios de `core/`
- `spec/` — Spec Driven Development: `constitution/` (misión, stack, roadmap) y `features/NNN-*/` (spec, plan, tareas)

## Convenciones
- Código en inglés; textos visibles en español en `res/values/strings.xml`.
- `core/` no importa nada de `android.*` (debe poder testearse en la JVM).
- Tests en `app/src/test/java/...` con el mismo paquete y sufijo `Test`.
- Constantes de juego en objetos `*Tuning` y colores en `WorldPalette`/`Theme`; nada de números mágicos sueltos.
- Unidades físicas en "celdas" (1.0 = una celda); se convierten a píxeles solo al dibujar.
- Nada se aloja por frame en el bucle de juego (sin `listOf`, lambdas nuevas ni `Path` dentro de `step`/draw dinámico).

## No hagas
- No añadir el permiso `INTERNET`, SDKs de anuncios, analítica ni compras.
- No añadir dependencias sin avisar y justificar.
- No cambiar la semilla ni el algoritmo de `LevelFactory`/`MazeGenerator` sin migrar el progreso guardado (cambiaría todos los niveles).
- No subir `local.properties`, keystores ni credenciales al repositorio.
- No meter lógica de juego en los composables: va en `core/`.

## Flujo de trabajo
- Antes de una tarea no trivial, propón un plan y espera mi OK.
- Toda feature nueva empieza en `spec/features/NNN-nombre/` (spec → plan → tasks) antes del código.
- Una tarea a la vez; al terminar, dime qué cambiaste para que lo revise.
- Si no estás seguro al 80%, pregunta. No inventes.

## Documentación
- `spec/README.md` — cómo funciona el flujo SDD.
- `spec/constitution/mission.md` — qué es el juego y sus principios.
- `spec/constitution/tech-stack.md` — stack, modelo de dominio, límites duros.
- `spec/constitution/roadmap.md` — qué está hecho y qué sigue.
- `spec/features/` — una carpeta por feature con su spec, plan y tareas.
