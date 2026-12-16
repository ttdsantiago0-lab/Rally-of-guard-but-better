# Simulación Rally - lote 20261216-100838-t392-equivale-gv8b

Preset `t392-equivale-gv8b` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t392-x-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 11 ± 0 | 183 ± 1 | 31 ± 2 | 75 % ± 2 | 11.1 ± 0.4 | 10.0 ± 0.2 | 0 |
| t392-x-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.8 ± 0.1 | 12 ± 0 | 35 ± 2 | 185 ± 1 | 0 % ± 0 | 6.7 ± 0.2 | 6.7 ± 0.3 | 0 |
| t392-x-r8-gv10 | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 229 ± 1 | 62 ± 3 | 75 % ± 2 | 10.4 ± 0.4 | 8.8 ± 0.3 | 0 |
| t392-x-gv10-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.9 ± 0.2 | 14 ± 0 | 73 ± 3 | 229 ± 1 | 0 % ± 0 | 6.5 ± 0.1 | 6.8 ± 0.3 | 0 |
| t392-x-r8-gv12 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.1 | 0.0 ± 0.0 | 15 ± 0 | 276 ± 2 | 70 ± 3 | 75 % ± 2 | 10.6 ± 0.4 | 9.7 ± 0.3 | 0 |
| t392-x-gv12-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.2 ± 0.2 | 16 ± 0 | 81 ± 4 | 277 ± 1 | 0 % ± 0 | 7.4 ± 0.2 | 8.2 ± 0.2 | 0 |
| t392-a-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 187 ± 1 | 29 ± 1 | 83 % ± 2 | 17.8 ± 0.3 | 5.1 ± 0.0 | 0 |
| t392-a-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 8 ± 0 | 25 ± 1 | 185 ± 1 | 0 % ± 0 | 18.0 ± 0.2 | 5.0 ± 0.2 | 0 |
| t392-a-r8-gv10 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 229 ± 1 | 38 ± 1 | 79 % ± 1 | 16.7 ± 0.2 | 5.2 ± 0.0 | 0 |
| t392-a-gv10-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 9 ± 0 | 39 ± 1 | 231 ± 1 | 0 % ± 0 | 17.4 ± 0.2 | 6.3 ± 0.2 | 0 |
| t392-a-r8-gv12 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 277 ± 1 | 44 ± 1 | 85 % ± 1 | 16.1 ± 0.2 | 5.2 ± 0.0 | 0 |
| t392-a-gv12-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 10 ± 0 | 46 ± 1 | 280 ± 1 | 0 % ± 0 | 16.6 ± 0.2 | 7.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t392-x-r8-gv8 semilla 74900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t392-x-r8-gv8: enemy:arrow=1 enemy:mob=2
- t392-x-gv8-r8: enemy:arrow=151 enemy:mob=88 friend:arrow=1
- t392-x-r8-gv10: enemy:arrow=4 enemy:mob=13
- t392-x-gv10-r8: enemy:arrow=184 enemy:mob=115 friend:arrow=1
- t392-x-r8-gv12: enemy:arrow=20 enemy:mob=16
- t392-x-gv12-r8: enemy:arrow=244 enemy:mob=116
- t392-a-gv8-r8: enemy:arrow=240
- t392-a-gv10-r8: enemy:arrow=300
- t392-a-gv12-r8: enemy:arrow=360

## Motivos de decisión (cambios registrados): ENGAGE 3220, NONE 210, OUT_OF_RANGE 28, TOO_CLOSE 189

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
