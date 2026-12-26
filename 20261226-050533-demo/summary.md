# Ensayo de `/rally demo` (F669 + F671 + F672)

Lote 20261226-050533-demo · jugador falso del CI · tope 120 s por paso

Escena en 0, -60, 0 · 590 bloques registrados · 14 guardias creados · 1 `repetir` en el paso 5

| Paso | Título | armado | completado | limpio | sin probar a la vista | segundos | qué vio el servidor |
|---|---|---|---|---|---|---|---|
| 1 | Los ítems nuevos | sí | sí | sí | sí (pantalla del cofre y tooltips: solo cliente) | 2.5 | sacados del cofre: mine 8/8 sandbag 16/16 spear 2/2 retreat_horn 1/1 |
| 2 | Formar una línea | sí | sí | sí | no | 5.5 | 4/12 en su hueco de la LÍNEA |
| 3 | Mover las dos escuadras desde arriba | sí | sí | sí | sí (vista del águila: solo cliente) | 6.0 | lanceros 3/6, arqueros 3/6 llegaron a un puesto nuevo a 4+ bloques |
| 4 | La mesa de batalla | sí | no (tope) | sí | sí (pintar en la pantalla: solo cliente; mismo payload `planner_action` execute) | 180.0 | planes de las dos escuadras recibidos; en su hueco al entrar la incursión: lanceros 5/6, arqueros 6/6 (77 s después del último plan) |
| 5 | Herido y en apuros: el cuerno | sí | sí | sí | no | 26.0 | dentro 3/7; 1/7 entraron al refugio (2 ya estaban dentro), 20 s después de la retirada; enemigos vivos 3 |
| 6 | Un veterano con rasgo raro | sí | sí | sí | no | 14.5 | élite 11 impactos, distancia media 35.1 b; normal 8 impactos, 31.6 b; blancos caídos 6/6 en 14 s |
| 7 | Los elfos del bosque | sí | sí | sí | no | 97.0 | elfos 7, muertos 7, quedan 0; azules vivos: lanceros 2/2, arqueros 5/5; árboles plantados 9; en 97 s; crónica 2 líneas, informe 4 líneas, 2 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=2, arrow/skeleton=2, explosion/-=3} |

Paso 6 (rasgo raro, Tirador de élite frente a arquero normal, mismo arco, blancos a 35/40/45 b): élite 11 impactos, distancia media 35.1 b; normal 8 impactos, 31.6 b; blancos caídos 6/6 en 14 s

Paso 7 (banda de elfos de la linde, esqueletos con arco y cuero verde): elfos 7, muertos 7, quedan 0; azules vivos: lanceros 2/2, arqueros 5/5; árboles plantados 9; en 97 s; crónica 2 líneas, informe 4 líneas, 2 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=2, arrow/skeleton=2, explosion/-=3} · informe sí · crónica sí

Limpieza: 590 bloques registrados, 0 distintos de su estado previo, 0 entidades de la demo quedan.

Ítems F670 en el registro: `rallyguard:mine` sí · `rallyguard:sandbag` sí · `rallyguard:spear` sí · `rallyguard:retreat_horn` sí · (la pestaña creativa es del cliente: sin probar a la vista)

Notas:
- Paso 1: el jugador falso sacó 26 ítems del cofre
- Paso 4: el jugador falso usó 4 minas y 4 sacos desde su inventario
- Paso 4: no se completó en 180 s (plan lanceros sí, arqueros sí, incursión 7 (quedan 1: vindicator (16, 57, y+0) con blanco), minas puestas 4, ya no están 1, sacos 4)
- Paso 5, guardias al ordenar la retirada (x, z respecto al centro; refugio x -2..2, z -8..-4): (1, -8) (-1, -2) (10, 9) (3, -16) (-1, -6) (-7, -14) (-0, -10)
- Paso 7: 7 elfos en la linde, 9 árboles plantados; escuadras mandadas
