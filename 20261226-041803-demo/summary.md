# Ensayo de `/rally demo` (F669 + F671)

Lote 20261226-041803-demo · jugador falso del CI · tope 120 s por paso

Escena en 0, -60, 0 · 132 bloques registrados · 14 guardias creados · 1 `repetir` en el paso 5

| Paso | Título | armado | completado | limpio | sin probar a la vista | segundos | qué vio el servidor |
|---|---|---|---|---|---|---|---|
| 1 | Los ítems nuevos | sí | sí | sí | sí (pantalla del cofre y tooltips: solo cliente) | 2.5 | sacados del cofre: mine 8/8 sandbag 16/16 spear 2/2 retreat_horn 1/1 |
| 2 | Formar una línea | sí | sí | sí | no | 5.0 | 7/12 en su hueco de la LÍNEA |
| 3 | Mover las dos escuadras desde arriba | sí | sí | sí | sí (vista del águila: solo cliente) | 5.0 | lanceros 4/6, arqueros 3/6 llegaron a un puesto nuevo a 4+ bloques |
| 4 | La mesa de batalla | sí | sí | sí | sí (pintar en la pantalla: solo cliente; mismo payload `planner_action` execute) | 152.5 | planes de las dos escuadras recibidos; en su hueco al entrar la incursión: lanceros 5/6, arqueros 6/6 (65 s después del último plan); incursión 7 (saqueadores y vindicadores), quedan 0; minas puestas 4, ya no están 1; sacos puestos 4 |
| 5 | Herido y en apuros: el cuerno | sí | sí | sí | no | 7.0 | 1/7 entraron al refugio (1 ya estaban dentro), 1 s después de la retirada; enemigos vivos 3 |
| 6 | Un veterano con rasgo raro | sí | sí | sí | no | 14.0 | élite 10 impactos, distancia media 35.2 b; normal 8 impactos, 32.7 b; blancos caídos 6/6 en 14 s |
| 7 | Los elfos del bosque | pendiente | - | - | - | - | - |

Paso 6 (rasgo raro, Tirador de élite frente a arquero normal, mismo arco, blancos a 35/40/45 b): élite 10 impactos, distancia media 35.2 b; normal 8 impactos, 32.7 b; blancos caídos 6/6 en 14 s

Limpieza: 132 bloques registrados, 0 distintos de su estado previo, 0 entidades de la demo quedan.

Ítems F670 en el registro: `rallyguard:mine` sí · `rallyguard:sandbag` sí · `rallyguard:spear` sí · `rallyguard:retreat_horn` sí · (la pestaña creativa es del cliente: sin probar a la vista)

Notas:
- Paso 1: el jugador falso sacó 26 ítems del cofre
- Paso 4: el jugador falso usó 4 minas y 4 sacos desde su inventario
- Paso 5, guardias al ordenar la retirada (x, z respecto al centro; refugio x -2..2, z -8..-4): (5, -9) (8, -7) (-1, 4) (8, -13) (-0, -0) (-6, -1) (-2, -8)
