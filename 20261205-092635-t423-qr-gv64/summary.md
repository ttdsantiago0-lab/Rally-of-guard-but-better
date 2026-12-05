# Simulación Rally - lote 20261205-092635-t423-qr-gv64

Preset `t423-qr-gv64` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t423-r64-gv96 | 30 | 93 % ± 5 | 7 % ± 5 | 14.8 ± 1.2 | 1.1 ± 0.8 | 40 ± 1 | 1760 ± 11 | 1276 ± 18 | 70 % ± 1 | 8.0 ± 0.4 | 10.6 ± 0.3 | 0 |
| t423-gv96-r64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.7 ± 1.0 | 39 ± 1 | 1219 ± 19 | 1720 ± 7 | 0 % ± 0 | 7.7 ± 0.1 | 12.0 ± 0.3 | 0 |
| t423-r64-gv104 | 30 | 70 % ± 9 | 30 % ± 9 | 6.8 ± 1.2 | 4.2 ± 1.5 | 42 ± 1 | 1732 ± 20 | 1408 ± 16 | 81 % ± 1 | 6.4 ± 0.1 | 8.2 ± 0.2 | 0 |
| t423-gv104-r64 | 30 | 10 % ± 6 | 90 % ± 6 | 1.3 ± 0.7 | 9.8 ± 1.1 | 43 ± 1 | 1369 ± 16 | 1750 ± 15 | 0 % ± 0 | 7.7 ± 0.1 | 10.8 ± 0.3 | 0 |
| t423-r64-gv112 | 30 | 13 % ± 6 | 87 % ± 6 | 0.7 ± 0.3 | 26.5 ± 3.0 | 34 ± 1 | 1576 ± 36 | 1476 ± 3 | 83 % ± 1 | 5.1 ± 0.1 | 8.6 ± 0.3 | 0 |
| t423-gv112-r64 | 30 | 33 % ± 9 | 67 % ± 9 | 6.6 ± 2.2 | 5.6 ± 1.0 | 43 ± 1 | 1422 ± 12 | 1739 ± 27 | 0 % ± 0 | 8.0 ± 0.1 | 10.9 ± 0.2 | 0 |
| t423-r64-gv120 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 36.2 ± 2.7 | 32 ± 1 | 1515 ± 24 | 1479 ± 4 | 85 % ± 1 | 5.1 ± 0.1 | 8.8 ± 0.3 | 0 |
| t423-gv120-r64 | 30 | 90 % ± 6 | 10 % ± 6 | 26.6 ± 3.1 | 0.6 ± 0.4 | 36 ± 1 | 1477 ± 4 | 1567 ± 28 | 0 % ± 0 | 8.6 ± 0.1 | 12.0 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t423-r64-gv96 semilla 40200: sprint → blue (13/0 vivos), normal → blue (20/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 54 de 54 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t423-r64-gv96: enemy:arrow=428 enemy:mob=1047
- t423-gv96-r64: enemy:arrow=1684 enemy:mob=838 friend:arrow=358
- t423-r64-gv104: enemy:arrow=407 enemy:mob=1309
- t423-gv104-r64: enemy:arrow=1996 enemy:mob=548 friend:arrow=538
- t423-r64-gv112: enemy:arrow=392 enemy:mob=1508
- t423-gv112-r64: enemy:arrow=1976 enemy:mob=525 friend:arrow=660
- t423-r64-gv120: enemy:arrow=333 enemy:mob=1579
- t423-gv120-r64: enemy:arrow=1432 enemy:mob=494 friend:arrow=876

## Motivos de decisión (cambios registrados): ENGAGE 22521, NONE 1481, OUT_OF_RANGE 58, TOO_CLOSE 7400, UNIT_BROKEN 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t423-gv96-r64 - 12 % de las bajas azules ({enemy:arrow=1684.0, enemy:mob=838.0, friend:arrow=358.0})
- MUERTES QUE NO SON DEL ENEMIGO: t423-gv104-r64 - 17 % de las bajas azules ({enemy:arrow=1996.0, enemy:mob=548.0, friend:arrow=538.0})
- MUERTES QUE NO SON DEL ENEMIGO: t423-gv112-r64 - 21 % de las bajas azules ({enemy:arrow=1976.0, enemy:mob=525.0, friend:arrow=660.0})
- MUERTES QUE NO SON DEL ENEMIGO: t423-gv120-r64 - 31 % de las bajas azules ({enemy:arrow=1432.0, enemy:mob=494.0, friend:arrow=876.0})
