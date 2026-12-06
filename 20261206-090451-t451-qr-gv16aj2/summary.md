# Simulación Rally - lote 20261206-090451-t451-qr-gv16aj2

Preset `t451-qr-gv16aj2` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t451-r16-gv16 | 30 | 100 % ± 0 | 0 % ± 0 | 13.7 ± 0.3 | 0.0 ± 0.0 | 21 ± 1 | 354 ± 1 | 161 ± 6 | 57 % ± 1 | 11.2 ± 0.5 | 14.1 ± 0.3 | 0 |
| t451-gv16-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.0 ± 0.4 | 22 ± 1 | 165 ± 7 | 354 ± 2 | 0 % ± 0 | 6.2 ± 0.1 | 11.8 ± 0.4 | 0 |
| t451-r16-gv20 | 30 | 93 % ± 5 | 7 % ± 5 | 8.7 ± 0.7 | 0.3 ± 0.2 | 28 ± 1 | 433 ± 3 | 261 ± 10 | 61 % ± 2 | 9.6 ± 0.4 | 13.5 ± 0.4 | 0 |
| t451-gv20-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.1 ± 0.6 | 29 ± 1 | 267 ± 9 | 430 ± 2 | 0 % ± 0 | 6.8 ± 0.2 | 9.5 ± 0.4 | 0 |
| t451-r16-gv24 | 30 | 33 % ± 9 | 67 % ± 9 | 2.0 ± 0.6 | 6.0 ± 1.0 | 29 ± 1 | 418 ± 14 | 350 ± 6 | 73 % ± 1 | 7.0 ± 0.4 | 12.9 ± 0.5 | 0 |
| t451-gv24-r16 | 30 | 57 % ± 9 | 43 % ± 9 | 4.4 ± 0.9 | 2.1 ± 0.6 | 32 ± 1 | 347 ± 7 | 442 ± 13 | 0 % ± 0 | 8.3 ± 0.3 | 11.0 ± 0.4 | 0 |
| t451-r16-gv28 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.1 | 15.2 ± 1.0 | 22 ± 1 | 352 ± 14 | 369 ± 1 | 76 % ± 1 | 5.5 ± 0.2 | 10.5 ± 0.3 | 0 |
| t451-gv28-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 15.7 ± 0.9 | 0.0 ± 0.0 | 23 ± 1 | 371 ± 1 | 341 ± 14 | 0 % ± 0 | 9.4 ± 0.3 | 11.9 ± 0.3 | 0 |
| t451-r16-gv32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 23.4 ± 0.5 | 18 ± 0 | 290 ± 7 | 370 ± 1 | 81 % ± 1 | 5.1 ± 0.1 | 10.5 ± 0.3 | 0 |
| t451-gv32-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 23.4 ± 0.5 | 0.0 ± 0.0 | 18 ± 0 | 369 ± 1 | 286 ± 8 | 0 % ± 0 | 9.1 ± 0.3 | 12.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t451-r16-gv16 semilla 51500: sprint → blue (16/0 vivos), normal → blue (15/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 70 de 70 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t451-r16-gv16: enemy:arrow=28 enemy:mob=40 other(minecraft:arrow):arrow=1
- t451-gv16-r16: enemy:arrow=134 enemy:mob=343 friend:arrow=3
- t451-r16-gv20: enemy:arrow=87 enemy:mob=132
- t451-gv20-r16: enemy:arrow=227 enemy:mob=360 friend:arrow=13
- t451-r16-gv24: enemy:arrow=144 enemy:mob=277
- t451-gv24-r16: enemy:arrow=291 enemy:mob=258 friend:arrow=40
- t451-r16-gv28: enemy:arrow=113 enemy:mob=362
- t451-gv28-r16: enemy:arrow=171 enemy:mob=145 friend:arrow=54
- t451-r16-gv32: enemy:arrow=71 enemy:mob=409
- t451-gv32-r16: enemy:arrow=111 enemy:mob=100 friend:arrow=47

## Motivos de decisión (cambios registrados): ENGAGE 6590, NONE 504, OUT_OF_RANGE 158, TOO_CLOSE 1633

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t451-gv28-r16 - 15 % de las bajas azules ({enemy:arrow=171.0, enemy:mob=145.0, friend:arrow=54.0})
- MUERTES QUE NO SON DEL ENEMIGO: t451-gv32-r16 - 18 % de las bajas azules ({enemy:arrow=111.0, enemy:mob=100.0, friend:arrow=47.0})
