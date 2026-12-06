# Simulación Rally - lote 20261206-064711-t440-equivale-gv-cac64

Preset `t440-equivale-gv-cac64` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t440-r64-gv64 | 30 | 100 % ± 0 | 0 % ± 0 | 31.2 ± 1.0 | 0.0 ± 0.0 | 18 ± 0 | 1536 ± 0 | 1139 ± 13 | 0 % ± 0 | 5.3 ± 0.2 | 10.6 ± 0.2 | 0 |
| t440-gv64-r64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 33.1 ± 1.2 | 18 ± 0 | 1110 ± 13 | 1536 ± 0 | 0 % ± 0 | 3.5 ± 0.0 | 8.7 ± 0.3 | 0 |
| t440-r64-gv68 | 30 | 100 % ± 0 | 0 % ± 0 | 21.0 ± 1.0 | 0.0 ± 0.0 | 21 ± 0 | 1632 ± 0 | 1297 ± 12 | 0 % ± 0 | 4.9 ± 0.1 | 10.4 ± 0.2 | 0 |
| t440-gv68-r64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 20.8 ± 1.3 | 21 ± 0 | 1290 ± 16 | 1632 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 8.5 ± 0.3 | 0 |
| t440-r64-gv72 | 30 | 70 % ± 9 | 30 % ± 9 | 9.0 ± 1.4 | 3.5 ± 1.1 | 23 ± 0 | 1689 ± 12 | 1441 ± 15 | 0 % ± 0 | 4.3 ± 0.1 | 9.0 ± 0.2 | 0 |
| t440-gv72-r64 | 30 | 37 % ± 9 | 63 % ± 9 | 4.6 ± 1.2 | 8.5 ± 1.5 | 23 ± 1 | 1442 ± 17 | 1676 ± 14 | 0 % ± 0 | 3.7 ± 0.0 | 8.4 ± 0.3 | 0 |
| t440-r64-gv76 | 30 | 17 % ± 7 | 83 % ± 7 | 1.2 ± 0.6 | 17.8 ± 1.9 | 23 ± 1 | 1613 ± 24 | 1524 ± 7 | 0 % ± 0 | 4.0 ± 0.0 | 8.9 ± 0.3 | 0 |
| t440-gv76-r64 | 30 | 93 % ± 5 | 7 % ± 5 | 16.8 ± 1.6 | 0.4 ± 0.3 | 24 ± 0 | 1532 ± 3 | 1628 ± 19 | 0 % ± 0 | 4.2 ± 0.1 | 8.3 ± 0.2 | 0 |
| t440-r64-gv80 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 34.5 ± 1.7 | 21 ± 0 | 1487 ± 19 | 1536 ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 9.0 ± 0.2 | 0 |
| t440-gv80-r64 | 30 | 100 % ± 0 | 0 % ± 0 | 31.2 ± 1.4 | 0.0 ± 0.0 | 21 ± 0 | 1536 ± 0 | 1532 ± 16 | 0 % ± 0 | 4.6 ± 0.1 | 9.9 ± 0.3 | 0 |
| t440-r64-gv84 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 43.4 ± 1.2 | 18 ± 0 | 1444 ± 16 | 1536 ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 9.8 ± 0.3 | 0 |
| t440-gv84-r64 | 30 | 100 % ± 0 | 0 % ± 0 | 43.5 ± 1.6 | 0.0 ± 0.0 | 19 ± 0 | 1536 ± 0 | 1443 ± 20 | 0 % ± 0 | 4.8 ± 0.1 | 10.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t440-r64-gv64 semilla 49700: sprint → blue (24/0 vivos), normal → blue (31/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 86 de 86 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t440-r64-gv64: enemy:mob=984
- t440-gv64-r64: enemy:mob=1920
- t440-r64-gv68: enemy:mob=1291
- t440-gv68-r64: enemy:mob=2040
- t440-r64-gv72: enemy:mob=1649
- t440-gv72-r64: enemy:mob=2021
- t440-r64-gv76: enemy:mob=1883
- t440-gv76-r64: enemy:mob=1776
- t440-r64-gv80: enemy:mob=1920
- t440-gv80-r64: enemy:mob=1464
- t440-r64-gv84: enemy:mob=1920
- t440-gv84-r64: enemy:mob=1216

## Motivos de decisión (cambios registrados): ENGAGE 25203, NONE 5522

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
