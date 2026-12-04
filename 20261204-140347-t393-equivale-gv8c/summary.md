# Simulación Rally - lote 20261204-140347-t393-equivale-gv8c

Preset `t393-equivale-gv8c` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t393-x-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 19 ± 1 | 181 ± 1 | 76 ± 6 | 61 % ± 2 | 9.4 ± 0.5 | 10.6 ± 0.4 | 0 |
| t393-x-gv8-r8 | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 6.4 ± 0.4 | 21 ± 1 | 82 ± 6 | 179 ± 2 | 0 % ± 0 | 6.6 ± 0.2 | 8.1 ± 0.5 | 0 |
| t393-x-r8-gv10 | 30 | 70 % ± 9 | 30 % ± 9 | 2.5 ± 0.4 | 1.2 ± 0.4 | 26 ± 1 | 205 ± 6 | 155 ± 5 | 68 % ± 1 | 8.1 ± 0.3 | 7.3 ± 0.4 | 0 |
| t393-x-gv10-r8 | 30 | 40 % ± 9 | 60 % ± 9 | 1.6 ± 0.4 | 2.4 ± 0.5 | 26 ± 1 | 157 ± 6 | 205 ± 5 | 0 % ± 0 | 7.5 ± 0.2 | 7.9 ± 0.3 | 0 |
| t393-x-r8-gv12 | 30 | 62 % ± 9 | 38 % ± 9 | 2.4 ± 0.4 | 2.3 ± 0.6 | 26 ± 1 | 237 ± 9 | 157 ± 6 | 73 % ± 2 | 7.0 ± 0.4 | 9.7 ± 0.6 | 0 |
| t393-x-gv12-r8 | 30 | 37 % ± 9 | 63 % ± 9 | 1.8 ± 0.5 | 2.5 ± 0.4 | 28 ± 1 | 155 ± 7 | 241 ± 8 | 0 % ± 0 | 7.8 ± 0.3 | 9.0 ± 0.4 | 0 |
| t393-a-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.7 ± 0.2 | 0.0 ± 0.0 | 20 ± 0 | 178 ± 0 | 114 ± 3 | 72 % ± 1 | 14.4 ± 0.4 | 5.7 ± 0.1 | 0 |
| t393-a-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.8 ± 0.2 | 20 ± 0 | 112 ± 3 | 179 ± 0 | 0 % ± 0 | 13.7 ± 0.2 | 6.1 ± 0.2 | 0 |
| t393-a-r8-gv10 | 30 | 97 % ± 3 | 3 % ± 3 | 4.7 ± 0.3 | 0.1 ± 0.1 | 26 ± 1 | 222 ± 1 | 138 ± 4 | 72 % ± 1 | 12.3 ± 0.2 | 5.4 ± 0.1 | 0 |
| t393-a-gv10-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 5.4 ± 0.3 | 25 ± 0 | 136 ± 3 | 221 ± 1 | 0 % ± 0 | 12.8 ± 0.3 | 7.5 ± 0.2 | 0 |
| t393-a-r8-gv12 | 30 | 73 % ± 8 | 27 % ± 8 | 3.0 ± 0.4 | 1.0 ± 0.3 | 30 ± 1 | 259 ± 3 | 156 ± 4 | 75 % ± 1 | 10.6 ± 0.2 | 4.8 ± 0.1 | 0 |
| t393-a-gv12-r8 | 30 | 20 % ± 7 | 80 % ± 7 | 0.8 ± 0.3 | 3.0 ± 0.4 | 30 ± 1 | 157 ± 4 | 259 ± 2 | 0 % ± 0 | 11.8 ± 0.2 | 7.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t393-x-r8-gv8 semilla 40200: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t393-x-r8-gv8: enemy:arrow=9 enemy:mob=26
- t393-x-gv8-r8: enemy:arrow=70 enemy:mob=165
- t393-x-r8-gv10: enemy:arrow=60 enemy:mob=104
- t393-x-gv10-r8: enemy:arrow=118 enemy:mob=125 friend:arrow=8
- t393-x-r8-gv12: enemy:arrow=48 enemy:mob=119
- t393-x-gv12-r8: enemy:arrow=114 enemy:mob=189 friend:arrow=4
- t393-a-r8-gv8: enemy:arrow=40
- t393-a-gv8-r8: enemy:arrow=240
- t393-a-r8-gv10: enemy:arrow=99
- t393-a-gv10-r8: enemy:arrow=298 friend:arrow=2
- t393-a-r8-gv12: enemy:arrow=150
- t393-a-gv12-r8: enemy:arrow=333 friend:arrow=3

## Motivos de decisión (cambios registrados): ENGAGE 3769, NONE 233, OUT_OF_RANGE 24, TOO_CLOSE 769

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
