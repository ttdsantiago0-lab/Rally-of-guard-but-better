# Simulación Rally - lote 20261206-060136-t435-qr-gv32aj2

Preset `t435-qr-gv32aj2` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t435-r32-gv32 | 30 | 100 % ± 0 | 0 % ± 0 | 23.1 ± 0.6 | 0.0 ± 0.0 | 23 ± 0 | 684 ± 2 | 369 ± 9 | 53 % ± 1 | 11.6 ± 0.5 | 13.5 ± 0.2 | 0 |
| t435-gv32-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 22.6 ± 0.6 | 23 ± 1 | 373 ± 10 | 681 ± 2 | 0 % ± 0 | 5.6 ± 0.1 | 11.1 ± 0.3 | 0 |
| t435-r32-gv40 | 30 | 100 % ± 0 | 0 % ± 0 | 13.9 ± 0.9 | 0.0 ± 0.0 | 31 ± 1 | 822 ± 3 | 536 ± 15 | 59 % ± 1 | 9.2 ± 0.3 | 12.5 ± 0.3 | 0 |
| t435-gv40-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.1 ± 0.7 | 30 ± 1 | 509 ± 13 | 823 ± 3 | 0 % ± 0 | 6.3 ± 0.1 | 11.7 ± 0.4 | 0 |
| t435-r32-gv48 | 30 | 37 % ± 9 | 63 % ± 9 | 2.5 ± 0.7 | 7.6 ± 1.3 | 35 ± 1 | 835 ± 18 | 712 ± 8 | 74 % ± 1 | 6.2 ± 0.3 | 9.2 ± 0.4 | 0 |
| t435-gv48-r32 | 30 | 47 % ± 9 | 53 % ± 9 | 6.0 ± 1.4 | 2.8 ± 0.6 | 37 ± 1 | 705 ± 8 | 863 ± 17 | 0 % ± 0 | 8.1 ± 0.2 | 12.2 ± 0.3 | 0 |
| t435-r32-gv56 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 25.7 ± 1.5 | 26 ± 1 | 718 ± 17 | 737 ± 1 | 80 % ± 1 | 5.0 ± 0.1 | 10.4 ± 0.4 | 0 |
| t435-gv56-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 24.9 ± 1.6 | 0.0 ± 0.0 | 27 ± 1 | 736 ± 1 | 711 ± 17 | 0 % ± 0 | 8.3 ± 0.1 | 11.9 ± 0.2 | 0 |
| t435-r32-gv64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 40.1 ± 1.2 | 22 ± 0 | 638 ± 15 | 738 ± 1 | 84 % ± 1 | 4.8 ± 0.1 | 10.2 ± 0.3 | 0 |
| t435-gv64-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 40.2 ± 1.2 | 0.0 ± 0.0 | 22 ± 0 | 738 ± 1 | 633 ± 12 | 0 % ± 0 | 8.6 ± 0.2 | 12.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t435-r32-gv32 semilla 48300: sprint → blue (27/0 vivos), normal → blue (26/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 71 de 71 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t435-r32-gv32: enemy:arrow=86 enemy:mob=180
- t435-gv32-r32: enemy:arrow=243 enemy:mob=699 friend:arrow=17 other(minecraft:arrow):arrow=1
- t435-r32-gv40: enemy:arrow=192 enemy:mob=350
- t435-gv40-r32: enemy:arrow=463 enemy:mob=690 friend:arrow=47
- t435-r32-gv48: enemy:arrow=308 enemy:mob=577
- t435-gv48-r32: enemy:arrow=660 enemy:mob=468 friend:arrow=133
- t435-r32-gv56: enemy:arrow=224 enemy:mob=736
- t435-gv56-r32: enemy:arrow=462 enemy:mob=270 friend:arrow=202
- t435-r32-gv64: enemy:arrow=133 enemy:mob=827
- t435-gv64-r32: enemy:arrow=321 enemy:mob=199 friend:arrow=195

## Motivos de decisión (cambios registrados): ENGAGE 13124, NONE 1107, OUT_OF_RANGE 287, TOO_CLOSE 3196

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t435-gv48-r32 - 11 % de las bajas azules ({enemy:arrow=660.0, enemy:mob=468.0, friend:arrow=133.0})
- MUERTES QUE NO SON DEL ENEMIGO: t435-gv56-r32 - 22 % de las bajas azules ({enemy:arrow=462.0, enemy:mob=270.0, friend:arrow=202.0})
- MUERTES QUE NO SON DEL ENEMIGO: t435-gv64-r32 - 27 % de las bajas azules ({enemy:arrow=321.0, enemy:mob=199.0, friend:arrow=195.0})
