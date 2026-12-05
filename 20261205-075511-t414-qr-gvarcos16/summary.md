# Simulación Rally - lote 20261205-075511-t414-qr-gvarcos16

Preset `t414-qr-gvarcos16` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t414-a-r16-gv24 | 30 | 100 % ± 0 | 0 % ± 0 | 10.7 ± 0.5 | 0.0 ± 0.0 | 25 ± 0 | 467 ± 2 | 288 ± 4 | 74 % ± 1 | 10.5 ± 0.1 | 10.5 ± 0.1 | 0 |
| t414-a-gv24-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.8 ± 0.5 | 27 ± 1 | 288 ± 5 | 471 ± 2 | 0 % ± 0 | 12.2 ± 0.2 | 9.1 ± 0.2 | 0 |
| t414-a-r16-gv28 | 30 | 90 % ± 6 | 10 % ± 6 | 5.8 ± 0.6 | 0.6 ± 0.5 | 30 ± 1 | 521 ± 4 | 327 ± 5 | 77 % ± 1 | 10.0 ± 0.2 | 9.6 ± 0.2 | 0 |
| t414-a-gv28-r16 | 30 | 10 % ± 6 | 90 % ± 6 | 0.2 ± 0.1 | 5.6 ± 0.6 | 32 ± 1 | 336 ± 4 | 524 ± 2 | 0 % ± 0 | 12.1 ± 0.1 | 9.5 ± 0.2 | 0 |
| t414-a-r16-gv32 | 30 | 27 % ± 8 | 73 % ± 8 | 1.1 ± 0.4 | 4.7 ± 0.8 | 32 ± 1 | 542 ± 7 | 363 ± 2 | 81 % ± 1 | 9.0 ± 0.1 | 8.4 ± 0.2 | 0 |
| t414-a-gv32-r16 | 30 | 77 % ± 8 | 23 % ± 8 | 5.1 ± 0.7 | 0.8 ± 0.3 | 33 ± 1 | 362 ± 2 | 535 ± 7 | 0 % ± 0 | 11.8 ± 0.1 | 10.7 ± 0.3 | 0 |
| t414-a-r16-gv36 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 9.6 ± 0.9 | 29 ± 1 | 526 ± 8 | 366 ± 1 | 84 % ± 0 | 8.3 ± 0.1 | 9.1 ± 0.2 | 0 |
| t414-a-gv36-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 9.6 ± 1.0 | 0.0 ± 0.0 | 31 ± 1 | 366 ± 1 | 521 ± 9 | 0 % ± 0 | 11.9 ± 0.1 | 10.3 ± 0.2 | 0 |
| t414-a-r16-gv40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.9 ± 0.8 | 27 ± 1 | 518 ± 9 | 366 ± 1 | 85 % ± 1 | 7.9 ± 0.1 | 9.5 ± 0.2 | 0 |
| t414-a-gv40-r16 | 30 | 93 % ± 5 | 7 % ± 5 | 12.4 ± 1.1 | 0.2 ± 0.1 | 29 ± 1 | 365 ± 1 | 525 ± 10 | 0 % ± 0 | 11.6 ± 0.1 | 10.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t414-a-r16-gv24 semilla 40200: sprint → blue (13/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 66 de 66 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t414-a-r16-gv24: enemy:arrow=158
- t414-a-gv24-r16: enemy:arrow=682 friend:arrow=38
- t414-a-r16-gv28: enemy:arrow=305
- t414-a-gv28-r16: enemy:arrow=767 friend:arrow=66
- t414-a-r16-gv32: enemy:arrow=447
- t414-a-gv32-r16: enemy:arrow=714 friend:arrow=93
- t414-a-r16-gv36: enemy:arrow=478
- t414-a-gv36-r16: enemy:arrow=670 friend:arrow=121
- t414-a-r16-gv40: enemy:arrow=480
- t414-a-gv40-r16: enemy:arrow=660 friend:arrow=168

## Motivos de decisión (cambios registrados): ENGAGE 6917, NONE 363, OUT_OF_RANGE 8, TOO_CLOSE 1989

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t414-a-gv32-r16 - 12 % de las bajas azules ({enemy:arrow=714.0, friend:arrow=93.0})
- MUERTES QUE NO SON DEL ENEMIGO: t414-a-gv36-r16 - 15 % de las bajas azules ({enemy:arrow=670.0, friend:arrow=121.0})
- MUERTES QUE NO SON DEL ENEMIGO: t414-a-gv40-r16 - 20 % de las bajas azules ({enemy:arrow=660.0, friend:arrow=168.0})
