# Ensayo de `/rally demo` (F669 + F671 + F672 + F681 + F683: 6 pasos)

Lote 20261226-072118-demo · jugador falso del CI · tope 120 s por paso

Escena en 0, -60, 0 · 591 bloques registrados · 14 guardias creados · 1 `repetir` en el paso 2

| Paso | Título | armado | completado | limpio | sin probar a la vista | segundos | qué vio el servidor |
|---|---|---|---|---|---|---|---|
| 1 | Los ítems nuevos | sí | sí | sí | sí (pantalla del cofre y tooltips: solo cliente) | 2.5 | sacados del cofre: mine 8/8 sandbag 16/16 spear 2/2 retreat_horn 1/1 tribute 1/1 consecration_altar 1/1 |
| 2 | Formar una línea | sí | sí | sí | no | 5.5 | 8/12 en su hueco de la LÍNEA |
| 3 | Mover las dos escuadras desde arriba | sí | sí | sí | sí (vista del águila: solo cliente) | 6.0 | lanceros 3/6, arqueros 3/6 llegaron a un puesto nuevo a 4+ bloques |
| 4 | La mesa de batalla | sí | sí | sí | sí (pintar en la pantalla: solo cliente; mismo payload `planner_action` execute) | 66.5 | planes de las dos escuadras recibidos; en su hueco al entrar la incursión: lanceros 5/6, arqueros 5/6 (58 s después del último plan); incursión 7 (saqueadores y vindicadores), quedan 0; minas puestas 4, ya no están 0; sacos puestos 4 |
| 5 | Un veterano con rasgo raro | sí | sí | sí | no | 17.0 | blancos a 55 b; élite 8/12 aciertos (67 %, distancia media 53.2 b); normal 8/12 (67 %, 52.9 b); en 15 s (el de élite no sacó ventaja visible: menos de 1,5 veces) |
| 5b | El Tributo en el altar | sí | sí | sí | no | 2.0 | arma del arquero normal consagrada (bow) 2 s después de empezar 5b |
| 6 | Los elfos del bosque | sí | sí | sí | no | 31.5 | elfos 7, muertos 7, quedan 0; azules vivos: lanceros 6/6, arqueros 6/6; árboles plantados 9; en 31 s; crónica 2 líneas, informe 4 líneas, 6 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=6, explosion/-=1} |

Paso 5 (rasgo raro, Tirador de élite frente a arquero normal, mismo arco, 12 flechas cada uno, aciertos sobre flechas): blancos a 55 b; élite 8/12 aciertos (67 %, distancia media 53.2 b); normal 8/12 (67 %, 52.9 b); en 15 s (el de élite no sacó ventaja visible: menos de 1,5 veces)

Paso 6 (banda de elfos de la linde, esqueletos con arco y cuero verde): elfos 7, muertos 7, quedan 0; azules vivos: lanceros 6/6, arqueros 6/6; árboles plantados 9; en 31 s; crónica 2 líneas, informe 4 líneas, 6 elfos caídos a manos de los azules; muertes de elfos (tipo/autor) {arrow/guard=6, explosion/-=1} · informe sí · crónica sí

Limpieza: 591 bloques registrados, 0 distintos de su estado previo, 0 entidades de la demo quedan.

Ítems F670 en el registro: `rallyguard:mine` sí · `rallyguard:sandbag` sí · `rallyguard:spear` sí · `rallyguard:retreat_horn` sí · (la pestaña creativa es del cliente: sin probar a la vista)

Notas:
- Paso 1: el jugador falso sacó 28 ítems del cofre
- Paso 4: el jugador falso usó 4 minas y 4 sacos desde su inventario
- Paso 5b: a los 2 s, con el arquero normal a 2.4 b del altar, el jugador falso usó el Tributo (CONSUME), le queda 0; arma del normal consagrada: sí
- Paso 6: 7 elfos en la linde, 9 árboles plantados; escuadras mandadas
