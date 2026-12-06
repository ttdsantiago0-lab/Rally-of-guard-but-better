# Simulación Rally - lote 20261206-053923-t433-qr-gv32aj

Preset `t433-qr-gv32aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t433-r32-gv32 | 30 | 100 % ± 0 | 0 % ± 0 | 22.4 ± 0.6 | 0.0 ± 0.0 | 23 ± 1 | 680 ± 2 | 377 ± 11 | 53 % ± 1 | 10.9 ± 0.5 | 13.3 ± 0.2 | 0 |
| t433-gv32-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 21.8 ± 0.7 | 24 ± 1 | 389 ± 11 | 683 ± 3 | 0 % ± 0 | 5.6 ± 0.1 | 11.7 ± 0.4 | 0 |
| t433-r32-gv40 | 30 | 100 % ± 0 | 0 % ± 0 | 15.5 ± 0.8 | 0.0 ± 0.0 | 30 ± 1 | 824 ± 4 | 520 ± 14 | 58 % ± 1 | 10.3 ± 0.6 | 13.1 ± 0.2 | 0 |
| t433-gv40-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.7 ± 1.1 | 32 ± 1 | 544 ± 17 | 816 ± 4 | 0 % ± 0 | 6.6 ± 0.2 | 10.7 ± 0.2 | 0 |
| t433-r32-gv48 | 30 | 37 % ± 9 | 63 % ± 9 | 2.8 ± 0.8 | 7.0 ± 1.4 | 36 ± 1 | 847 ± 18 | 706 ± 10 | 73 % ± 1 | 6.4 ± 0.3 | 9.6 ± 0.4 | 0 |
| t433-gv48-r32 | 30 | 50 % ± 9 | 50 % ± 9 | 5.8 ± 1.4 | 3.7 ± 0.8 | 37 ± 1 | 695 ± 9 | 871 ± 19 | 0 % ± 0 | 7.9 ± 0.2 | 12.1 ± 0.4 | 0 |
| t433-r32-gv56 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 25.9 ± 1.4 | 26 ± 1 | 709 ± 16 | 739 ± 1 | 80 % ± 1 | 4.9 ± 0.1 | 10.8 ± 0.3 | 0 |
| t433-gv56-r32 | 30 | 97 % ± 3 | 3 % ± 3 | 22.8 ± 1.7 | 0.0 ± 0.0 | 28 ± 1 | 739 ± 1 | 746 ± 20 | 0 % ± 0 | 8.5 ± 0.2 | 12.1 ± 0.2 | 0 |
| t433-r32-gv64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 40.9 ± 1.2 | 22 ± 0 | 641 ± 14 | 737 ± 1 | 84 % ± 1 | 4.8 ± 0.1 | 10.2 ± 0.3 | 0 |
| t433-gv64-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 40.0 ± 1.0 | 0.0 ± 0.0 | 22 ± 0 | 739 ± 1 | 657 ± 12 | 0 % ± 0 | 8.6 ± 0.2 | 12.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t433-r32-gv32 semilla 47400: sprint → blue (26/0 vivos), normal → blue (26/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 71 de 71 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t433-r32-gv32: enemy:arrow=95 enemy:mob=193
- t433-gv32-r32: enemy:arrow=251 enemy:mob=691 friend:arrow=18
- t433-r32-gv40: enemy:arrow=187 enemy:mob=309
- t433-gv40-r32: enemy:arrow=481 enemy:mob=654 friend:arrow=65
- t433-r32-gv48: enemy:arrow=297 enemy:mob=580
- t433-gv48-r32: enemy:arrow=661 enemy:mob=494 friend:arrow=111
- t433-r32-gv56: enemy:arrow=212 enemy:mob=748
- t433-gv56-r32: enemy:arrow=470 enemy:mob=331 friend:arrow=196
- t433-r32-gv64: enemy:arrow=138 enemy:mob=822
- t433-gv64-r32: enemy:arrow=305 enemy:mob=234 friend:arrow=181

## Motivos de decisión (cambios registrados): ENGAGE 13249, NONE 1073, OUT_OF_RANGE 353, TOO_CLOSE 3322

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t433-gv56-r32 - 20 % de las bajas azules ({enemy:arrow=470.0, enemy:mob=331.0, friend:arrow=196.0})
- MUERTES QUE NO SON DEL ENEMIGO: t433-gv64-r32 - 25 % de las bajas azules ({enemy:arrow=305.0, enemy:mob=234.0, friend:arrow=181.0})
