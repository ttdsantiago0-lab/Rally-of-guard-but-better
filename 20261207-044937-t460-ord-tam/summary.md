# Simulación Rally - lote 20261207-044937-t460-ord-tam

Preset `t460-ord-tam` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t460-rr16-nada | 30 | 33 % ± 9 | 67 % ± 9 | 1.5 ± 0.4 | 2.8 ± 0.4 | 47 ± 5 | 340 ± 7 | 357 ± 6 | 56 % ± 1 | 40.2 ± 0.8 | 11.0 ± 0.6 | 0 |
| t460-rr16-avanzar | 30 | 17 % ± 7 | 83 % ± 7 | 0.4 ± 0.2 | 5.1 ± 0.5 | 39 ± 5 | 284 ± 11 | 374 ± 2 | 76 % ± 1 | 39.0 ± 0.6 | 7.2 ± 0.3 | 0 |
| t460-rr16-retirarse | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.5 ± 0.1 | 34 ± 1 | 209 ± 5 | 380 ± 2 | 82 % ± 1 | 39.3 ± 0.3 | 6.3 ± 0.1 | 0 |
| t460-rr16-flanquear | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 6.7 ± 0.4 | 36 ± 8 | 233 ± 11 | 374 ± 4 | 81 % ± 1 | 38.2 ± 0.8 | 8.4 ± 0.3 | 0 |
| t460-rr64-nada | 30 | 40 % ± 9 | 60 % ± 9 | 5.6 ± 1.4 | 9.8 ± 1.7 | 66 ± 4 | 1379 ± 27 | 1449 ± 19 | 57 % ± 1 | 39.6 ± 0.7 | 13.1 ± 0.6 | 0 |
| t460-rr64-avanzar | 30 | 18 % ± 7 | 82 % ± 7 | 3.6 ± 1.5 | 14.3 ± 1.6 | 66 ± 7 | 1344 ± 25 | 1508 ± 21 | 76 % ± 1 | 37.1 ± 0.5 | 8.9 ± 0.1 | 0 |
| t460-rr64-retirarse | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 30.6 ± 0.3 | 46 ± 1 | 908 ± 15 | 1548 ± 3 | 79 % ± 1 | 38.2 ± 0.2 | 8.4 ± 0.1 | 0 |
| t460-rr64-flanquear | 30 | 17 % ± 7 | 83 % ± 7 | 2.3 ± 1.1 | 14.9 ± 1.6 | 54 ± 7 | 1294 ± 31 | 1514 ± 12 | 78 % ± 1 | 35.1 ± 1.1 | 11.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t460-rr16-nada semilla 53300: sprint → blue (3/0 vivos), normal → blue (1/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t460-rr16-nada: enemy:arrow=436
- t460-rr16-avanzar: enemy:arrow=468
- t460-rr16-retirarse: enemy:arrow=480
- t460-rr16-flanquear: enemy:arrow=473
- t460-rr64-nada: enemy:arrow=1752 enemy:mob=1
- t460-rr64-avanzar: enemy:arrow=1813
- t460-rr64-retirarse: enemy:arrow=1920
- t460-rr64-flanquear: enemy:arrow=1852

## Motivos de decisión (cambios registrados): ENGAGE 35372, FORMATION_HOLD 26983, INSTRUCTION 36040, LOW_HEALTH_RETREAT 14330, NONE 5997, OUT_OF_RANGE 21432, SEEK_ENEMY 3968, STUCK 1, TOO_CLOSE 4, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
