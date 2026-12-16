# Simulación Rally - lote 20261216-105840-t543-equivale-gv-sinsesgo

Preset `t543-equivale-gv-sinsesgo` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t543-x-r8-gv12 | 30 | 43 % ± 9 | 57 % ± 9 | 1.7 ± 0.4 | 3.1 ± 0.5 | 25 ± 1 | 227 ± 8 | 166 ± 5 | 72 % ± 2 | 6.5 ± 0.3 | 7.9 ± 0.4 | 0 |
| t543-x-gv12-r8 | 30 | 53 % ± 9 | 47 % ± 9 | 2.4 ± 0.5 | 1.9 ± 0.4 | 28 ± 1 | 162 ± 6 | 237 ± 7 | 0 % ± 0 | 7.7 ± 0.2 | 9.0 ± 0.4 | 0 |
| t543-x-r8-gv14 | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 9.7 ± 0.5 | 19 ± 1 | 158 ± 8 | 185 ± 1 | 75 % ± 1 | 5.5 ± 0.1 | 6.4 ± 0.3 | 0 |
| t543-x-gv14-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 8.8 ± 0.6 | 0.0 ± 0.0 | 21 ± 1 | 186 ± 0 | 183 ± 10 | 0 % ± 0 | 7.8 ± 0.2 | 9.2 ± 0.3 | 0 |
| t543-x-r8-gv16 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 9.7 ± 0.7 | 21 ± 1 | 201 ± 12 | 185 ± 1 | 83 % ± 1 | 5.1 ± 0.1 | 6.9 ± 0.3 | 0 |
| t543-x-gv16-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 10.0 ± 0.4 | 0.0 ± 0.0 | 21 ± 1 | 185 ± 1 | 195 ± 8 | 0 % ± 0 | 8.3 ± 0.3 | 10.9 ± 0.3 | 0 |
| t543-a-r8-gv12 | 30 | 83 % ± 7 | 17 % ± 7 | 3.8 ± 0.4 | 0.5 ± 0.3 | 28 ± 1 | 261 ± 2 | 149 ± 4 | 75 % ± 1 | 10.9 ± 0.2 | 5.1 ± 0.2 | 0 |
| t543-a-gv12-r8 | 30 | 17 % ± 7 | 83 % ± 7 | 0.5 ± 0.2 | 2.9 ± 0.4 | 30 ± 1 | 159 ± 3 | 261 ± 2 | 0 % ± 0 | 12.5 ± 0.2 | 8.2 ± 0.3 | 0 |
| t543-a-r8-gv14 | 30 | 53 % ± 9 | 47 % ± 9 | 2.2 ± 0.4 | 2.1 ± 0.5 | 31 ± 1 | 290 ± 5 | 164 ± 4 | 80 % ± 1 | 9.6 ± 0.1 | 4.7 ± 0.2 | 0 |
| t543-a-gv14-r8 | 30 | 27 % ± 8 | 73 % ± 8 | 1.3 ± 0.4 | 2.3 ± 0.3 | 32 ± 0 | 162 ± 4 | 297 ± 4 | 0 % ± 0 | 11.4 ± 0.1 | 8.4 ± 0.2 | 0 |
| t543-a-r8-gv16 | 30 | 23 % ± 8 | 77 % ± 8 | 0.5 ± 0.2 | 5.0 ± 0.7 | 31 ± 1 | 296 ± 9 | 179 ± 2 | 81 % ± 1 | 8.9 ± 0.1 | 4.4 ± 0.1 | 0 |
| t543-a-gv16-r8 | 30 | 87 % ± 6 | 13 % ± 6 | 5.7 ± 0.7 | 0.4 ± 0.2 | 31 ± 1 | 179 ± 1 | 286 ± 9 | 0 % ± 0 | 11.3 ± 0.2 | 9.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t543-x-r8-gv12 semilla 75500: sprint → blue (2/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 63 de 63 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t543-x-r8-gv12: enemy:arrow=58 enemy:mob=132
- t543-x-gv12-r8: enemy:arrow=115 enemy:mob=166 friend:arrow=6
- t543-x-r8-gv14: enemy:arrow=23 enemy:mob=212
- t543-x-gv14-r8: enemy:arrow=63 enemy:mob=88 friend:arrow=4
- t543-x-r8-gv16: enemy:arrow=40 enemy:mob=196
- t543-x-gv16-r8: enemy:arrow=63 enemy:mob=114 friend:arrow=3
- t543-a-r8-gv12: enemy:arrow=126
- t543-a-gv12-r8: enemy:arrow=340 friend:arrow=5
- t543-a-r8-gv14: enemy:arrow=174
- t543-a-gv14-r8: enemy:arrow=379 friend:arrow=3
- t543-a-r8-gv16: enemy:arrow=224
- t543-a-gv16-r8: enemy:arrow=297 friend:arrow=11

## Motivos de decisión (cambios registrados): ENGAGE 4032, NONE 166, OUT_OF_RANGE 2, TOO_CLOSE 1233

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
