# Ensayo de `/rally demo` (F669 + F671 + F672)

Lote 20261226-052409-demo · jugador falso del CI · tope 120 s por paso

Escena en 0, -60, 0 · 589 bloques registrados · 14 guardias creados · 1 `repetir` en el paso 5

| Paso | Título | armado | completado | limpio | sin probar a la vista | segundos | qué vio el servidor |
|---|---|---|---|---|---|---|---|
| 1 | Los ítems nuevos | sí | sí | sí | sí (pantalla del cofre y tooltips: solo cliente) | 2.5 | sacados del cofre: mine 8/8 sandbag 16/16 spear 2/2 retreat_horn 1/1 |
| 2 | Formar una línea | sí | sí | sí | no | 5.0 | 8/12 en su hueco de la LÍNEA |
| 3 | Mover las dos escuadras desde arriba | sí | sí | sí | sí (vista del águila: solo cliente) | 5.0 | lanceros 4/6, arqueros 3/6 llegaron a un puesto nuevo a 4+ bloques |
| 4 | La mesa de batalla | sí | sí | sí | sí (pintar en la pantalla: solo cliente; mismo payload `planner_action` execute) | 79.0 | planes de las dos escuadras recibidos; en su hueco al entrar la incursión: lanceros 5/6, arqueros 6/6 (70 s después del último plan); incursión 7 (saqueadores y vindicadores), quedan 0; minas puestas 4, ya no están 0; sacos puestos 3 |
| 5 | Herido y en apuros: el cuerno | sí | sí | sí | no | 26.0 | dentro 6/12; 6/12 entraron al refugio (0 ya estaban dentro), 20 s después de la retirada; enemigos vivos 2 |
| 6 | Un veterano con rasgo raro | sí | sí | sí | no | 13.0 | élite 9 impactos, distancia media 38.2 b; normal 9 impactos, 37.2 b; blancos caídos 6/6 en 13 s (el de élite no sacó ventaja visible) |
| 7 | Los elfos del bosque | sí | sí | sí | no | 51.0 | elfos 7, muertos 7, quedan 0; azules vivos: lanceros 6/6, arqueros 6/6; árboles plantados 9; en 51 s; crónica 2 líneas, informe 4 líneas, 6 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=1, explosion/-=1, mob/guard=5} |

Paso 6 (rasgo raro, Tirador de élite frente a arquero normal, mismo arco, blancos a 35/40/45 b): élite 9 impactos, distancia media 38.2 b; normal 9 impactos, 37.2 b; blancos caídos 6/6 en 13 s (el de élite no sacó ventaja visible)

Paso 7 (banda de elfos de la linde, esqueletos con arco y cuero verde): elfos 7, muertos 7, quedan 0; azules vivos: lanceros 6/6, arqueros 6/6; árboles plantados 9; en 51 s; crónica 2 líneas, informe 4 líneas, 6 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=1, explosion/-=1, mob/guard=5} · informe sí · crónica sí

Limpieza: 589 bloques registrados, 0 distintos de su estado previo, 0 entidades de la demo quedan.

Ítems F670 en el registro: `rallyguard:mine` sí · `rallyguard:sandbag` sí · `rallyguard:spear` sí · `rallyguard:retreat_horn` sí · (la pestaña creativa es del cliente: sin probar a la vista)

Notas:
- Paso 1: el jugador falso sacó 26 ítems del cofre
- Paso 4: el jugador falso usó 4 minas y 3 sacos desde su inventario
- Paso 5, guardias al ordenar la retirada (x, z respecto al centro; refugio x -2..2, z -8..-4): (-5, 9) (6, 2) (2, 10) (-1, 2) (2, 13) (1, 2) (-4, 8) (9, 2) (-4, 9) (11, 2) (-3, 9) (4, 2)
- Paso 7: 7 elfos en la linde, 9 árboles plantados; escuadras mandadas
