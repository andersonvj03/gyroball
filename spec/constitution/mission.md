# Misión

## Qué construimos

**GyroBall** es un juego para Android de laberintos con bola que se controla inclinando el teléfono (acelerómetro), inspirado en los laberintos físicos de bolsillo: un tablero con paredes en relieve, una bola metálica y una meta. Incluye 100 niveles de dificultad creciente y se juega 100 % sin conexión.

1. **Generador de niveles** — 100 laberintos deterministas (mismo nivel = mismo laberinto siempre) con curva de dificultad.
2. **Física y control por inclinación** — bola con inercia, fricción y rebote, controlada por el acelerómetro, con calibración y control táctil de respaldo.
3. **Tablero visual** — paredes en relieve, bola metálica con brillo, meta luminosa y agujeros-trampa, con paletas suaves por mundo.
4. **Pantallas y flujo** — inicio, selector de 100 niveles en 10 mundos, juego, pausa, victoria y ajustes.
5. **Progreso, audio y háptica** — desbloqueo, estrellas y récords guardados en el dispositivo; sonidos sintetizados y vibración.

## Para quién

- Jugadores casuales de cualquier edad que buscan un reto relajante para ratos libres o sesiones largas.
- Personas sin conexión o con datos limitados (avión, transporte, zonas rurales).
- El autor (Anderson), como producto propio publicable en Google Play.

## Principios

- **Offline primero** — ningún permiso de Internet; todo (niveles, sonido, progreso) vive en el APK y en el dispositivo.
- **Sensación física real** — la bola debe sentirse pesada y predecible; la física manda sobre los efectos.
- **Calma visual** — paletas pastel, contraste suave y animaciones discretas para jugar horas sin fatiga.
- **Dificultad justa** — cada nivel es resoluble, la dificultad sube de forma gradual y medible (tamaño, bucles, trampas).
- **Ligero y fluido** — 60 fps en gama media/baja, APK pequeño, sin dependencias pesadas.

## Qué NO es

- No es un juego online: sin cuentas, rankings en línea, anuncios ni compras dentro de la app.
- No es un motor 3D ni usa motores externos (Unity/Godot); es Kotlin + Jetpack Compose.
- No es un editor de niveles ni genera niveles infinitos aleatorios (son 100 niveles fijos).
