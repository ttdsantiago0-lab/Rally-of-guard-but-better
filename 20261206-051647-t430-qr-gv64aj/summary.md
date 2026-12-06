# Simulación Rally - lote 20261206-051647-t430-qr-gv64aj

Preset `t430-qr-gv64aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t430-r64-gv100 | 30 | 93 % ± 5 | 7 % ± 5 | 12.8 ± 1.1 | 0.3 ± 0.2 | 39 ± 1 | 1764 ± 8 | 1316 ± 15 | 77 % ± 1 | 7.1 ± 0.1 | 9.2 ± 0.2 | 0 |
| t430-gv100-r64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.1 ± 0.8 | 42 ± 1 | 1312 ± 15 | 1748 ± 10 | 0 % ± 0 | 7.5 ± 0.1 | 12.1 ± 0.3 | 0 |
| t430-r64-gv104 | 30 | 87 % ± 6 | 13 % ± 6 | 10.0 ± 1.2 | 3.1 ± 1.8 | 40 ± 1 | 1746 ± 23 | 1355 ± 17 | 79 % ± 1 | 6.7 ± 0.1 | 8.8 ± 0.3 | 0 |
| t430-gv104-r64 | 30 | 13 % ± 6 | 87 % ± 6 | 1.1 ± 0.7 | 11.8 ± 1.3 | 42 ± 1 | 1326 ± 19 | 1776 ± 13 | 0 % ± 0 | 7.5 ± 0.1 | 11.3 ± 0.2 | 0 |
| t430-r64-gv108 | 30 | 57 % ± 9 | 43 % ± 9 | 5.6 ± 1.1 | 6.3 ± 1.7 | 41 ± 1 | 1743 ± 24 | 1417 ± 12 | 82 % ± 1 | 6.3 ± 0.1 | 8.0 ± 0.2 | 0 |
| t430-gv108-r64 | 30 | 23 % ± 8 | 77 % ± 8 | 3.8 ± 1.4 | 9.3 ± 1.2 | 41 ± 1 | 1365 ± 16 | 1768 ± 19 | 0 % ± 0 | 7.9 ± 0.1 | 11.5 ± 0.2 | 0 |
| t430-r64-gv116 | 30 | 10 % ± 6 | 90 % ± 6 | 0.5 ± 0.3 | 25.9 ± 2.6 | 36 ± 1 | 1594 ± 25 | 1475 ± 4 | 85 % ± 1 | 5.2 ± 0.1 | 8.0 ± 0.2 | 0 |
| t430-gv116-r64 | 30 | 87 % ± 6 | 13 % ± 6 | 23.3 ± 3.1 | 1.1 ± 0.7 | 37 ± 1 | 1472 ± 9 | 1599 ± 32 | 0 % ± 0 | 8.1 ± 0.1 | 11.9 ± 0.2 | 0 |
| t430-r64-gv120 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 33.6 ± 3.1 | 33 ± 1 | 1563 ± 28 | 1477 ± 2 | 88 % ± 1 | 5.2 ± 0.1 | 8.6 ± 0.3 | 0 |
| t430-gv120-r64 | 30 | 90 % ± 6 | 10 % ± 6 | 25.7 ± 2.7 | 0.4 ± 0.2 | 37 ± 1 | 1478 ± 2 | 1597 ± 33 | 0 % ± 0 | 8.3 ± 0.1 | 12.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t430-r64-gv100 semilla 40200: sprint → blue (10/0 vivos), normal → blue (18/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 75 de 75 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t430-r64-gv100: enemy:arrow=410 enemy:mob=1127
- t430-gv100-r64: enemy:arrow=1871 enemy:mob=720 friend:arrow=409
- t430-r64-gv104: enemy:arrow=408 enemy:mob=1213
- t430-gv104-r64: enemy:arrow=1934 enemy:mob=684 friend:arrow=468
- t430-r64-gv108: enemy:arrow=423 enemy:mob=1328
- t430-gv108-r64: enemy:arrow=1957 enemy:mob=630 friend:arrow=539 other(minecraft:arrow):arrow=1
- t430-r64-gv116: enemy:arrow=392 enemy:mob=1512
- t430-gv116-r64: enemy:arrow=1534 enemy:mob=506 friend:arrow=740 other(minecraft:arrow):arrow=1
- t430-r64-gv120: enemy:arrow=374 enemy:mob=1544
- t430-gv120-r64: enemy:arrow=1445 enemy:mob=497 friend:arrow=888

## Motivos de decisión (cambios registrados): ENGAGE 28247, NONE 1867, OUT_OF_RANGE 28, TOO_CLOSE 9302, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv100-r64 - 14 % de las bajas azules ({enemy:arrow=1871.0, enemy:mob=720.0, friend:arrow=409.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv104-r64 - 15 % de las bajas azules ({enemy:arrow=1934.0, enemy:mob=684.0, friend:arrow=468.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv108-r64 - 17 % de las bajas azules ({enemy:arrow=1957.0, enemy:mob=630.0, friend:arrow=539.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv116-r64 - 27 % de las bajas azules ({enemy:arrow=1534.0, enemy:mob=506.0, friend:arrow=740.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv120-r64 - 31 % de las bajas azules ({enemy:arrow=1445.0, enemy:mob=497.0, friend:arrow=888.0})
