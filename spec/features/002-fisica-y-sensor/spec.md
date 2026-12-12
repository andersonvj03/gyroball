# 002 · Física y sensor

**Estado:** implementado ✅

## Qué hace

La bola rueda según la inclinación del teléfono: acelera hacia el lado más bajo, mantiene inercia, frena por fricción y rebota suavemente en las paredes. Si cae en un agujero vuelve a la salida. Al tocar la meta se gana el nivel. El jugador puede calibrar la posición "neutra" y ajustar la sensibilidad. Si el dispositivo no tiene acelerómetro, se controla arrastrando el dedo.

## Por qué

Es el corazón del juego: la sensación de "bola de metal real" decide si el juego engancha.

## Criterios de aceptación

- [x] La bola nunca atraviesa una pared, ni a velocidad máxima ni con frames lentos (dt hasta 50 ms).
- [x] El movimiento es suave: filtro paso bajo sobre el sensor y sub-pasos físicos.
- [x] Calibrar fija la inclinación actual como reposo.
- [x] Sensibilidad ajustable (50 %–200 %).
- [x] Agujero: animación de caída (~0.45 s) y reinicio en la salida; se cuentan las caídas.
- [x] Meta: se detecta al entrar el centro de la bola en el círculo de meta.
- [x] Sin acelerómetro: control táctil por arrastre.
- [x] Golpes contra paredes generan un evento de impacto con su intensidad (para sonido/vibración).

## Fuera de alcance

- Varias bolas o físicas de suelo especiales (backlog).
