# Simulación Rally - lote 20261219-052831-t433-qr-gv32aj

Preset `t433-qr-gv32aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t433-r32-gv32 | 30 | 100 % ± 0 | 0 % ± 0 | 24.1 ± 0.6 | 0.0 ± 0.0 | 22 ± 1 | 688 ± 2 | 357 ± 8 | 53 % ± 1 | 11.3 ± 0.5 | 13.7 ± 0.2 | 0 |
| t433-gv32-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 22.4 ± 0.6 | 23 ± 1 | 369 ± 9 | 685 ± 2 | 0 % ± 0 | 5.5 ± 0.1 | 11.2 ± 0.3 | 0 |
| t433-r32-gv40 | 30 | 100 % ± 0 | 0 % ± 0 | 14.3 ± 0.7 | 0.0 ± 0.0 | 32 ± 1 | 820 ± 3 | 533 ± 12 | 58 % ± 1 | 10.2 ± 0.5 | 12.5 ± 0.3 | 0 |
| t433-gv40-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.1 ± 1.0 | 32 ± 1 | 534 ± 16 | 818 ± 4 | 0 % ± 0 | 6.6 ± 0.2 | 11.3 ± 0.3 | 0 |
| t433-r32-gv48 | 30 | 47 % ± 9 | 53 % ± 9 | 3.6 ± 0.9 | 7.2 ± 1.5 | 34 ± 1 | 847 ± 19 | 697 ± 11 | 73 % ± 1 | 6.4 ± 0.3 | 9.8 ± 0.4 | 0 |
| t433-gv48-r32 | 30 | 37 % ± 9 | 63 % ± 9 | 4.5 ± 1.4 | 4.6 ± 0.9 | 37 ± 1 | 680 ± 11 | 881 ± 18 | 0 % ± 0 | 7.8 ± 0.2 | 11.4 ± 0.3 | 0 |
| t433-r32-gv56 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 24.6 ± 1.5 | 26 ± 1 | 719 ± 17 | 737 ± 2 | 81 % ± 1 | 5.0 ± 0.1 | 9.8 ± 0.3 | 0 |
| t433-gv56-r32 | 30 | 97 % ± 3 | 3 % ± 3 | 21.3 ± 2.1 | 0.1 ± 0.1 | 29 ± 1 | 739 ± 1 | 770 ± 26 | 0 % ± 0 | 8.2 ± 0.1 | 11.9 ± 0.2 | 0 |
| t433-r32-gv64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 42.1 ± 0.8 | 21 ± 0 | 625 ± 9 | 738 ± 1 | 84 % ± 1 | 4.7 ± 0.0 | 10.5 ± 0.3 | 0 |
| t433-gv64-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 39.8 ± 1.1 | 0.0 ± 0.0 | 22 ± 0 | 737 ± 2 | 647 ± 12 | 0 % ± 0 | 8.4 ± 0.1 | 12.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t433-r32-gv32 semilla 47400: sprint → blue (24/0 vivos), normal → blue (14/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 74 de 74 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t433-r32-gv32: enemy:arrow=80 enemy:mob=158
- t433-gv32-r32: enemy:arrow=205 enemy:mob=742 friend:arrow=13
- t433-r32-gv40: enemy:arrow=176 enemy:mob=355
- t433-gv40-r32: enemy:arrow=499 enemy:mob=656 friend:arrow=45
- t433-r32-gv48: enemy:arrow=253 enemy:mob=600
- t433-gv48-r32: enemy:arrow=657 enemy:mob=529 friend:arrow=120
- t433-r32-gv56: enemy:arrow=201 enemy:mob=759
- t433-gv56-r32: enemy:arrow=483 enemy:mob=376 friend:arrow=183
- t433-r32-gv64: enemy:arrow=125 enemy:mob=835
- t433-gv64-r32: enemy:arrow=312 enemy:mob=211 friend:arrow=202

## Motivos de decisión (cambios registrados): ENGAGE 13085, NONE 1141, OUT_OF_RANGE 322, TOO_CLOSE 3106

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t433-gv56-r32 - 18 % de las bajas azules ({enemy:arrow=483.0, enemy:mob=376.0, friend:arrow=183.0})
- MUERTES QUE NO SON DEL ENEMIGO: t433-gv64-r32 - 28 % de las bajas azules ({enemy:arrow=312.0, enemy:mob=211.0, friend:arrow=202.0})
