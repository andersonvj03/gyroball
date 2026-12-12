# 002 · Física y sensor — Plan

## Enfoque

Integrador semi-implícito de Euler con sub-pasos (desplazamiento máximo por sub-paso < 40 % del radio) y colisión círculo-vs-AABB contra rectángulos de pared fusionados. El sensor se lee en `platform/TiltSensor.kt` y entrega una inclinación normalizada (−1..1) al mundo físico.

## Implementación

1. `core/physics/Vec.kt`, `Rect.kt` — tipos mínimos.
2. `core/physics/WallBuilder.kt` — convierte el `Maze` en rectángulos, fusionando segmentos colineales.
3. `core/physics/PhysicsWorld.kt` — estado de bola, `step(dt, tiltX, tiltY)`, estados `Playing/Falling/Won`, eventos de impacto.
4. `core/physics/PhysicsTuning.kt` — gravedad, fricción, restitución, velocidad máxima.
5. `platform/TiltSensor.kt` — `TYPE_ACCELEROMETER` (o `TYPE_GRAVITY` si existe), filtro paso bajo y calibración.
6. Tests de no-túnel y de meta en `app/src/test`.

## Decisiones

- **Rejilla de paredes fusionadas** — de ~800 a ~250 rectángulos en el nivel 100; comprobar todas es barato.
- **`TYPE_GRAVITY` preferido** — menos ruido por aceleraciones lineales; respaldo a acelerómetro.
- **Orientación vertical fija** — evita remapear ejes del sensor.
- Descartado: Box2D/JBox2D (dependencia pesada para una sola bola).

## Riesgos

- **Sensación distinta por dispositivo** — sensibilidad configurable + calibración.
