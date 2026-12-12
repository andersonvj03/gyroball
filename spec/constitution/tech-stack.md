# Tech stack y convenciones

## Tecnologías

- **Lenguaje:** Kotlin 2.0.21 (JVM target 17).
- **Framework / runtime:** Android (minSdk 24, target/compile 35), Jetpack Compose (BOM 2024.12.01) + Material 3. Render del juego en `Canvas` de Compose con bucle `withFrameNanos`.
- **Build:** Gradle 8.10.2 (wrapper) + Android Gradle Plugin 8.7.3, catálogo de versiones en `gradle/libs.versions.toml`.
- **Base de datos:** no aplica. Progreso y ajustes en `SharedPreferences`.
- **Tests:** JUnit 4 en `app/src/test` (lógica pura: generador, niveles, física).
- **Despliegue:** APK/AAB firmado manualmente y publicado en Google Play. Sin backend.

## Archivos / módulos clave

- `app/src/main/java/com/andersonvj/gyroball/core/maze/` — modelo de laberinto y generador (backtracker recursivo + braiding).
- `app/src/main/java/com/andersonvj/gyroball/core/level/` — curva de dificultad y construcción de los 100 niveles.
- `app/src/main/java/com/andersonvj/gyroball/core/physics/` — mundo físico: bola, paredes (AABB), agujeros, meta.
- `app/src/main/java/com/andersonvj/gyroball/core/progress/` — persistencia de progreso y ajustes.
- `app/src/main/java/com/andersonvj/gyroball/platform/` — acelerómetro, sonido sintetizado y vibración.
- `app/src/main/java/com/andersonvj/gyroball/ui/` — tema, paletas por mundo, pantallas y renderizado del tablero.

## Comandos

- `./gradlew installDebug` — instala en el dispositivo conectado.
- `./gradlew testDebugUnitTest` — ejecuta los tests unitarios.
- `./gradlew lintDebug` — revisa el código con Android Lint.
- `./gradlew assembleRelease` — compila el APK de producción (con R8).

## Modelo de datos / dominio

- `Maze` — cuadrícula `cols × rows`; cada celda guarda un bitmask de paredes `N=1, E=2, S=4, W=8`. Invariante: las paredes son simétricas entre vecinas y el borde siempre está cerrado.
- `Level` — `number (1..100)`, `world (1..10)`, `maze`, `start`, `goal`, `holes`, `parSeconds`. Se genera con semilla fija `level * 7919 + 1301`: **cambiar la semilla o el algoritmo cambia todos los niveles** y rompe los récords guardados.
- Unidades físicas — 1 unidad = 1 celda. Radio de bola 0.27, grosor de pared 0.16, radio de agujero 0.30, radio de meta 0.34.
- `Progress` — `unlocked` (máximo nivel jugable), `stars[n]` (0..3), `bestMs[n]`.
- Estrellas — 3 si `tiempo ≤ par`, 2 si `≤ par × 1.8`, 1 al completar. `par = 2.5 s + 0.6 s × casillas de la solución + 0.15 s × agujeros`.

## Convenciones

- Código en inglés (nombres de clases, funciones, variables); textos visibles en español en `res/values/strings.xml`.
- `core/` es Kotlin puro: **no importa nada de `android.*`** para que sea testeable en la JVM.
- Tests junto al paquete en `app/src/test/...` con sufijo `Test`.
- Sin estado global mutable salvo los repositorios inyectados desde `MainActivity`.
- Los números de diseño (tamaños, colores, constantes físicas) viven en objetos `*Tuning` / `Palette`, no dispersos.

## Estilo visual

- Paleta por mundo (10 mundos × 10 niveles): Menta, Laguna, Melocotón, Lavanda, Arena, Salvia, Coral, Cielo, Crepúsculo y Aurora. Cada una define `background`, `board`, `wall`, `wallShadow`, `accent`.
- Bola metálica con degradado radial y brillo especular; paredes con sombra desplazada y luz superior (relieve).
- Tipografía del sistema con pesos `Black/Bold` para títulos; esquinas redondeadas (20–28 dp).
- Solo orientación vertical; el tablero se ajusta manteniendo celdas cuadradas.

## Límites duros

- No añadir el permiso `INTERNET` ni SDKs de anuncios/analítica.
- No añadir dependencias sin avisar y justificar.
- No modificar el algoritmo ni la semilla de niveles sin migrar el progreso.
- No subir `keystore`, `local.properties` ni credenciales al repositorio.
