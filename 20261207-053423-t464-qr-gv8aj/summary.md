# Simulación Rally - lote 20261207-053423-t464-qr-gv8aj

Preset `t464-qr-gv8aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t464-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.2 ± 0.3 | 0.0 ± 0.0 | 21 ± 1 | 178 ± 1 | 93 ± 5 | 58 % ± 2 | 9.7 ± 0.5 | 10.9 ± 0.5 | 0 |
| t464-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.1 ± 0.3 | 21 ± 1 | 94 ± 4 | 177 ± 1 | 0 % ± 0 | 6.5 ± 0.3 | 8.0 ± 0.4 | 0 |
| t464-r8-gv10 | 30 | 73 % ± 8 | 27 % ± 8 | 3.3 ± 0.5 | 1.0 ± 0.3 | 25 ± 1 | 206 ± 4 | 143 ± 6 | 66 % ± 2 | 8.1 ± 0.4 | 9.3 ± 0.5 | 0 |
| t464-gv10-r8 | 30 | 20 % ± 7 | 80 % ± 7 | 0.7 ± 0.3 | 3.7 ± 0.5 | 26 ± 1 | 140 ± 6 | 207 ± 5 | 0 % ± 0 | 7.8 ± 0.3 | 8.3 ± 0.3 | 0 |
| t464-r8-gv12 | 30 | 50 % ± 9 | 50 % ± 9 | 1.7 ± 0.3 | 1.8 ± 0.5 | 28 ± 1 | 232 ± 7 | 168 ± 4 | 74 % ± 1 | 7.0 ± 0.3 | 7.8 ± 0.4 | 0 |
| t464-gv12-r8 | 30 | 53 % ± 9 | 47 % ± 9 | 2.6 ± 0.5 | 1.6 ± 0.4 | 27 ± 1 | 165 ± 6 | 224 ± 8 | 0 % ± 0 | 7.9 ± 0.2 | 8.7 ± 0.4 | 0 |
| t464-r8-gv14 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 6.8 ± 0.6 | 23 ± 1 | 193 ± 9 | 185 ± 1 | 77 % ± 2 | 5.5 ± 0.1 | 7.7 ± 0.4 | 0 |
| t464-gv14-r8 | 30 | 87 % ± 6 | 13 % ± 6 | 6.5 ± 0.7 | 0.3 ± 0.2 | 24 ± 1 | 181 ± 2 | 196 ± 11 | 0 % ± 0 | 8.2 ± 0.1 | 9.4 ± 0.3 | 0 |
| t464-r8-gv16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.6 | 19 ± 1 | 169 ± 9 | 184 ± 1 | 78 % ± 1 | 5.0 ± 0.1 | 7.8 ± 0.4 | 0 |
| t464-gv16-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 9.8 ± 0.5 | 0.0 ± 0.0 | 20 ± 1 | 184 ± 1 | 178 ± 8 | 0 % ± 0 | 8.7 ± 0.2 | 10.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t464-r8-gv8 semilla 54100: sprint → blue (8/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 68 de 68 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t464-r8-gv8: enemy:arrow=26 enemy:mob=28
- t464-gv8-r8: enemy:arrow=72 enemy:mob=164 friend:arrow=4
- t464-r8-gv10: enemy:arrow=48 enemy:mob=93
- t464-gv10-r8: enemy:arrow=102 enemy:mob=172 friend:arrow=5
- t464-r8-gv12: enemy:arrow=82 enemy:mob=108
- t464-gv12-r8: enemy:arrow=119 enemy:mob=156 friend:arrow=6
- t464-r8-gv14: enemy:arrow=72 enemy:mob=167
- t464-gv14-r8: enemy:arrow=99 enemy:mob=110 friend:arrow=16
- t464-r8-gv16: enemy:arrow=52 enemy:mob=188
- t464-gv16-r8: enemy:arrow=77 enemy:mob=89 friend:arrow=19

## Motivos de decisión (cambios registrados): ENGAGE 3356, NONE 202, OUT_OF_RANGE 41, TOO_CLOSE 991

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t464-gv16-r8 - 10 % de las bajas azules ({enemy:arrow=77.0, enemy:mob=89.0, friend:arrow=19.0})
