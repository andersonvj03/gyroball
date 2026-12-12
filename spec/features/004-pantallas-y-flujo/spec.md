# 004 · Pantallas y flujo

**Estado:** implementado ✅

## Qué hace

- **Inicio:** logo animado, botones *Jugar* (continúa en el último nivel desbloqueado), *Niveles* y *Ajustes*, y estrellas totales.
- **Niveles:** 100 casillas agrupadas en 10 mundos con su color; muestra estrellas y candado.
- **Juego:** HUD con nivel, cronómetro, caídas y botón de pausa. Cuenta atrás 3-2-1 antes de empezar.
- **Pausa:** continuar, reiniciar, calibrar, salir.
- **Victoria:** estrellas obtenidas, tiempo, récord, *Siguiente* / *Repetir* / *Niveles*.
- **Ajustes:** sonido, vibración, sensibilidad, control táctil forzado, calibración y borrar progreso (con confirmación).

## Por qué

Un flujo claro y rápido (máx. 2 toques para jugar) mantiene al jugador en el juego.

## Criterios de aceptación

- [x] El botón atrás del sistema pausa el juego o vuelve a la pantalla anterior; nunca cierra la app desde una pantalla interna.
- [x] La pantalla no se apaga mientras se juega.
- [x] Pausa automática al salir de la app (onPause).
- [x] Los niveles bloqueados no se pueden abrir.
- [x] Tras el nivel 100 se muestra un mensaje de juego completado.

## Fuera de alcance

- Tutoriales interactivos (un texto breve en el nivel 1 basta).
