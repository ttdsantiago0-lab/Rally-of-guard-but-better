# Simulación Rally - lote 20261205-051801-t402-escalera

Preset `t402-escalera` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t402-m64-c64-s74-q | 30 | 80 % ± 7 | 20 % ± 7 | 9.6 ± 1.2 | 0.9 ± 0.4 | 27 ± 1 | 1718 ± 5 | 1339 ± 20 | 79 % ± 1 | 20.0 ± 0.3 | 11.4 ± 0.2 | 0 |
| t402-m64-s74-c64-q | 30 | 33 % ± 9 | 67 % ± 9 | 1.6 ± 0.5 | 6.3 ± 1.0 | 30 ± 1 | 1379 ± 17 | 1702 ± 7 | 80 % ± 1 | 17.8 ± 0.4 | 8.0 ± 0.1 | 0 |
| t402-m64-c64-s78-q | 30 | 10 % ± 6 | 90 % ± 6 | 0.5 ± 0.3 | 9.7 ± 1.0 | 28 ± 1 | 1674 ± 17 | 1464 ± 5 | 85 % ± 0 | 17.1 ± 0.3 | 10.0 ± 0.1 | 0 |
| t402-m64-s78-c64-q | 30 | 90 % ± 6 | 10 % ± 6 | 8.0 ± 0.9 | 0.3 ± 0.2 | 29 ± 1 | 1472 ± 4 | 1691 ± 17 | 75 % ± 1 | 20.1 ± 0.2 | 9.3 ± 0.2 | 0 |
| t402-m64-c64-s82-q | 30 | 90 % ± 6 | 10 % ± 6 | 10.7 ± 1.2 | 0.7 ± 0.5 | 28 ± 1 | 1904 ± 8 | 1326 ± 20 | 78 % ± 1 | 20.3 ± 0.2 | 11.1 ± 0.2 | 0 |
| t402-m64-s82-c64-q | 30 | 37 % ± 9 | 63 % ± 9 | 3.3 ± 0.9 | 6.3 ± 1.2 | 30 ± 1 | 1380 ± 17 | 1864 ± 15 | 77 % ± 1 | 18.9 ± 0.5 | 8.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t402-m64-c64-s74-q semilla 41200: sprint → blue (5/0 vivos), normal → blue (13/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 102 de 102 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t402-m64-c64-s74-q: enemy:arrow=1418 enemy:mob=215
- t402-m64-s74-c64-q: enemy:arrow=2037 enemy:mob=136
- t402-m64-c64-s78-q: enemy:arrow=1609 enemy:mob=296
- t402-m64-s78-c64-q: enemy:arrow=1948 enemy:mob=152
- t402-m64-c64-s82-q: enemy:arrow=1338 enemy:mob=261
- t402-m64-s82-c64-q: enemy:arrow=2216 enemy:mob=146

## Motivos de decisión (cambios registrados): ENGAGE 31682, NONE 368, OUT_OF_RANGE 2219, SEEK_ENEMY 43, TOO_CLOSE 4783, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
