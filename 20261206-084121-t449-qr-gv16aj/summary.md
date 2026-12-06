# Simulación Rally - lote 20261206-084121-t449-qr-gv16aj

Preset `t449-qr-gv16aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t449-r16-gv16 | 30 | 100 % ± 0 | 0 % ± 0 | 13.0 ± 0.4 | 0.0 ± 0.0 | 22 ± 1 | 356 ± 1 | 172 ± 7 | 52 % ± 2 | 11.8 ± 0.6 | 14.5 ± 0.3 | 0 |
| t449-gv16-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.2 ± 0.3 | 21 ± 0 | 169 ± 5 | 353 ± 1 | 0 % ± 0 | 6.1 ± 0.1 | 12.2 ± 0.4 | 0 |
| t449-r16-gv20 | 30 | 90 % ± 6 | 10 % ± 6 | 8.0 ± 0.8 | 0.3 ± 0.2 | 29 ± 1 | 428 ± 4 | 262 ± 11 | 58 % ± 2 | 10.4 ± 0.5 | 13.3 ± 0.4 | 0 |
| t449-gv20-r16 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 8.5 ± 0.7 | 28 ± 1 | 258 ± 10 | 427 ± 5 | 0 % ± 0 | 6.6 ± 0.2 | 10.1 ± 0.5 | 0 |
| t449-r16-gv24 | 30 | 17 % ± 7 | 83 % ± 7 | 0.8 ± 0.4 | 7.3 ± 1.0 | 29 ± 1 | 409 ± 14 | 363 ± 5 | 73 % ± 1 | 6.3 ± 0.2 | 11.6 ± 0.5 | 0 |
| t449-gv24-r16 | 30 | 70 % ± 9 | 30 % ± 9 | 5.8 ± 0.9 | 1.5 ± 0.5 | 32 ± 1 | 355 ± 5 | 418 ± 13 | 0 % ± 0 | 8.7 ± 0.3 | 11.1 ± 0.4 | 0 |
| t449-r16-gv28 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 15.2 ± 1.0 | 23 ± 1 | 348 ± 15 | 370 ± 1 | 78 % ± 1 | 5.7 ± 0.2 | 11.2 ± 0.3 | 0 |
| t449-gv28-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 15.4 ± 0.8 | 0.0 ± 0.0 | 22 ± 1 | 369 ± 1 | 347 ± 11 | 0 % ± 0 | 9.5 ± 0.3 | 12.0 ± 0.2 | 0 |
| t449-r16-gv32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 23.3 ± 0.6 | 17 ± 0 | 285 ± 10 | 368 ± 1 | 81 % ± 1 | 4.9 ± 0.1 | 11.2 ± 0.4 | 0 |
| t449-gv32-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 22.7 ± 0.6 | 0.0 ± 0.0 | 19 ± 0 | 369 ± 1 | 291 ± 8 | 0 % ± 0 | 9.4 ± 0.2 | 12.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t449-r16-gv16 semilla 51300: sprint → blue (14/0 vivos), normal → blue (13/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 62 de 62 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t449-r16-gv16: enemy:arrow=38 enemy:mob=51
- t449-gv16-r16: enemy:arrow=136 enemy:mob=340 friend:arrow=4
- t449-r16-gv20: enemy:arrow=102 enemy:mob=139
- t449-gv20-r16: enemy:arrow=227 enemy:mob=349 friend:arrow=14
- t449-r16-gv24: enemy:arrow=143 enemy:mob=314
- t449-gv24-r16: enemy:arrow=271 enemy:mob=231 friend:arrow=44
- t449-r16-gv28: enemy:arrow=121 enemy:mob=359
- t449-gv28-r16: enemy:arrow=163 enemy:mob=157 friend:arrow=59
- t449-r16-gv32: enemy:arrow=83 enemy:mob=397
- t449-gv32-r16: enemy:arrow=140 enemy:mob=82 friend:arrow=56

## Motivos de decisión (cambios registrados): ENGAGE 6585, NONE 492, OUT_OF_RANGE 181, TOO_CLOSE 1646

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t449-gv28-r16 - 16 % de las bajas azules ({enemy:arrow=163.0, enemy:mob=157.0, friend:arrow=59.0})
- MUERTES QUE NO SON DEL ENEMIGO: t449-gv32-r16 - 20 % de las bajas azules ({enemy:arrow=140.0, enemy:mob=82.0, friend:arrow=56.0})
