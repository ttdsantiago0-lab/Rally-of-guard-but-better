# Simulación Rally - lote 20261207-074933-t430-qr-gv64aj

Preset `t430-qr-gv64aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t430-r64-gv100 | 30 | 93 % ± 5 | 7 % ± 5 | 12.7 ± 1.0 | 1.1 ± 1.0 | 39 ± 1 | 1751 ± 13 | 1318 ± 15 | 77 % ± 1 | 7.2 ± 0.2 | 9.3 ± 0.3 | 0 |
| t430-gv100-r64 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 13.0 ± 0.9 | 41 ± 1 | 1314 ± 14 | 1750 ± 8 | 0 % ± 0 | 7.7 ± 0.1 | 11.3 ± 0.2 | 0 |
| t430-r64-gv104 | 30 | 90 % ± 6 | 10 % ± 6 | 10.0 ± 1.2 | 1.6 ± 1.1 | 41 ± 1 | 1770 ± 17 | 1347 ± 18 | 79 % ± 1 | 6.7 ± 0.2 | 9.0 ± 0.3 | 0 |
| t430-gv104-r64 | 30 | 17 % ± 7 | 83 % ± 7 | 3.4 ± 1.7 | 8.5 ± 1.1 | 42 ± 1 | 1379 ± 15 | 1728 ± 24 | 0 % ± 0 | 7.7 ± 0.1 | 11.5 ± 0.3 | 0 |
| t430-r64-gv108 | 30 | 50 % ± 9 | 50 % ± 9 | 5.4 ± 1.2 | 7.4 ± 1.7 | 41 ± 1 | 1715 ± 23 | 1415 ± 17 | 83 % ± 1 | 6.2 ± 0.2 | 8.0 ± 0.2 | 0 |
| t430-gv108-r64 | 30 | 13 % ± 6 | 87 % ± 6 | 3.6 ± 1.9 | 8.4 ± 1.1 | 43 ± 1 | 1379 ± 14 | 1770 ± 24 | 0 % ± 0 | 7.8 ± 0.1 | 11.1 ± 0.2 | 0 |
| t430-r64-gv116 | 30 | 17 % ± 7 | 83 % ± 7 | 1.1 ± 0.5 | 23.7 ± 3.2 | 36 ± 1 | 1630 ± 37 | 1470 ± 6 | 85 % ± 1 | 5.3 ± 0.1 | 8.1 ± 0.3 | 0 |
| t430-gv116-r64 | 30 | 73 % ± 8 | 27 % ± 8 | 15.3 ± 2.9 | 2.0 ± 0.7 | 41 ± 1 | 1461 ± 8 | 1678 ± 32 | 0 % ± 0 | 8.1 ± 0.1 | 11.7 ± 0.2 | 0 |
| t430-r64-gv120 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 33.7 ± 2.7 | 33 ± 1 | 1538 ± 27 | 1480 ± 2 | 86 % ± 1 | 5.2 ± 0.1 | 8.3 ± 0.2 | 0 |
| t430-gv120-r64 | 30 | 90 % ± 6 | 10 % ± 6 | 27.9 ± 3.1 | 0.2 ± 0.1 | 37 ± 1 | 1484 ± 2 | 1582 ± 29 | 0 % ± 0 | 8.1 ± 0.1 | 11.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t430-r64-gv100 semilla 55900: sprint → blue (16/0 vivos), normal → blue (15/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 76 de 76 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t430-r64-gv100: enemy:arrow=401 enemy:mob=1137
- t430-gv100-r64: enemy:arrow=1855 enemy:mob=710 friend:arrow=431 other(minecraft:arrow):arrow=1
- t430-r64-gv104: enemy:arrow=419 enemy:mob=1200
- t430-gv104-r64: enemy:arrow=1915 enemy:mob=564 friend:arrow=539 other(minecraft:arrow):arrow=1
- t430-r64-gv108: enemy:arrow=416 enemy:mob=1342
- t430-gv108-r64: enemy:arrow=2001 enemy:mob=588 friend:arrow=542
- t430-r64-gv116: enemy:arrow=405 enemy:mob=1483
- t430-gv116-r64: enemy:arrow=1737 enemy:mob=528 friend:arrow=754 other(minecraft:arrow):arrow=1
- t430-r64-gv120: enemy:arrow=359 enemy:mob=1557
- t430-gv120-r64: enemy:arrow=1454 enemy:mob=529 friend:arrow=779

## Motivos de decisión (cambios registrados): ENGAGE 28286, NONE 1827, OUT_OF_RANGE 24, TOO_CLOSE 9392, UNIT_BROKEN 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv100-r64 - 14 % de las bajas azules ({enemy:arrow=1855.0, enemy:mob=710.0, friend:arrow=431.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv104-r64 - 18 % de las bajas azules ({enemy:arrow=1915.0, enemy:mob=564.0, friend:arrow=539.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv108-r64 - 17 % de las bajas azules ({enemy:arrow=2001.0, enemy:mob=588.0, friend:arrow=542.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv116-r64 - 25 % de las bajas azules ({enemy:arrow=1737.0, enemy:mob=528.0, friend:arrow=754.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t430-gv120-r64 - 28 % de las bajas azules ({enemy:arrow=1454.0, enemy:mob=529.0, friend:arrow=779.0})
