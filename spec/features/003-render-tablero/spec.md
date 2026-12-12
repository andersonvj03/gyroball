# 003 · Render del tablero

**Estado:** implementado ✅

## Qué hace

Dibuja el laberinto como el juguete físico: un marco transparente, una base de color, paredes en relieve con sombra, una bola metálica con brillo que se mueve con su sombra, una meta que late suavemente y agujeros oscuros con borde. Cada mundo tiene su paleta pastel.

## Por qué

La estética agradable y coherente es lo que permite jugar horas sin cansarse y da identidad al juego.

## Criterios de aceptación

- [x] 60 fps sostenidos: las paredes se pre-renderizan en un bitmap una sola vez por nivel.
- [x] Celdas siempre cuadradas y tablero centrado en cualquier relación de aspecto.
- [x] 10 paletas distintas, todas con buen contraste pared/base.
- [x] Bola con degradado radial, brillo especular y sombra proyectada según la inclinación.
- [x] La caída en un agujero se ve (la bola se encoge y oscurece).

## Fuera de alcance

- Texturas bitmap externas o 3D real.
