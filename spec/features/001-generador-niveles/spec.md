# 001 · Generador de niveles

**Estado:** implementado ✅

## Qué hace

El juego contiene 100 laberintos fijos. Cada nivel se genera siempre igual a partir de su número, con un tamaño, cantidad de caminos alternativos y número de agujeros-trampa que hacen subir la dificultad poco a poco. Los niveles se agrupan en 10 mundos de 10 niveles.

## Por qué

Generar en lugar de dibujar a mano permite 100 niveles de calidad sin pesar en el APK, garantiza que todos son resolubles y hace la curva de dificultad ajustable con unas pocas constantes.

## Curva de dificultad

| Parámetro | Nivel 1 | Nivel 100 | Regla |
|---|---|---|---|
| Columnas | 5 | 16 | `5 + (n-1)/9` |
| Filas | 8 | 26 | `round(cols × 1.6)` |
| Braiding (callejones abiertos → bucles) | 45 % | 0 % | lineal hasta el nivel 60 |
| Agujeros | 0 | 30 | `0` hasta el 10, luego `1 + (n-11)/3` |
| Salida | esquina | centro cada 5 niveles | estilo del juguete físico: START al centro |

## Criterios de aceptación

- [x] Los 100 niveles se generan de forma determinista (misma semilla → mismo laberinto).
- [x] Todos los niveles tienen camino entre salida y meta sin pasar por un agujero.
- [x] La meta es la celda más lejana (en pasos) desde la salida.
- [x] Ningún agujero ocupa la salida, la meta, una celda vecina a la salida ni el camino de la solución.
- [x] El tamaño y la longitud de la solución crecen en promedio con el número de nivel.
- [x] Generar un nivel tarda < 20 ms en un teléfono de gama media.

## Fuera de alcance

- Editor de niveles y niveles infinitos (ver backlog en `roadmap.md`).
- Suelos especiales (hielo/arena) — backlog.
