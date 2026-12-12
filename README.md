# GyroBall

Juego Android **offline** de laberintos con bola: inclina el teléfono para guiar una bola metálica por 100 laberintos de dificultad creciente, como los laberintos de bolsillo de toda la vida.

- 100 niveles en 10 mundos con paletas pastel (Menta, Laguna, Melocotón, Lavanda, Arena, Salvia, Coral, Cielo, Crepúsculo, Aurora).
- Física de bola con inercia, rebote y agujeros-trampa; control por acelerómetro con calibración o control táctil.
- Estrellas por tiempo, récords y desbloqueo guardados en el dispositivo. Sin Internet, sin anuncios, sin datos.

## Compilar

Requisitos: Android SDK (plataforma 35). No hace falta un JDK instalado: Gradle descarga un JDK 17 si solo hay un JRE.

```bash
./gradlew installDebug        # instala en el teléfono conectado
./gradlew testDebugUnitTest   # tests (incluye un piloto automático que supera los 100 niveles)
./gradlew assembleRelease     # APK de producción (requiere configurar firma)
```

## Documentación

El proyecto sigue Spec Driven Development: ver [`spec/`](spec/README.md) y [`CLAUDE.md`](CLAUDE.md).
