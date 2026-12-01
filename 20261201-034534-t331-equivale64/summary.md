# Simulación Rally - lote 20261201-034534-t331-equivale64

Preset `t331-equivale64` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t331-c64-s64 | 30 | 100 % ± 0 | 0 % ± 0 | 40.2 ± 0.9 | 0.0 ± 0.0 | 15 ± 0 | 1536 ± 0 | 1097 ± 13 | 0 % ± 0 | 4.3 ± 0.1 | 10.5 ± 0.0 | 0 |
| t331-c64-s72 | 30 | 73 % ± 8 | 27 % ± 8 | 12.1 ± 1.6 | 2.9 ± 1.0 | 19 ± 0 | 1703 ± 9 | 1423 ± 16 | 0 % ± 0 | 3.7 ± 0.0 | 9.8 ± 0.2 | 0 |
| t331-c64-s80 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 31.8 ± 1.5 | 18 ± 0 | 1575 ± 17 | 1536 ± 0 | 0 % ± 0 | 3.4 ± 0.0 | 9.7 ± 0.2 | 0 |
| t331-s64-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 41.4 ± 0.8 | 14 ± 0 | 1085 ± 9 | 1536 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 9.9 ± 0.2 | 0 |
| t331-s72-c64 | 30 | 10 % ± 6 | 90 % ± 6 | 1.4 ± 0.8 | 17.8 ± 1.9 | 18 ± 0 | 1366 ± 19 | 1716 ± 7 | 0 % ± 0 | 4.2 ± 0.1 | 8.2 ± 0.2 | 0 |
| t331-s80-c64 | 30 | 100 % ± 0 | 0 % ± 0 | 34.0 ± 1.3 | 0.0 ± 0.0 | 17 ± 0 | 1536 ± 0 | 1552 ± 17 | 0 % ± 0 | 5.4 ± 0.1 | 11.0 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t331-c64-s64 semilla 33300: sprint → blue (37/0 vivos), normal → blue (40/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 85 de 85 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t331-c64-s64: enemy:mob=714
- t331-c64-s72: enemy:mob=1556
- t331-c64-s80: enemy:mob=1920
- t331-s64-c64: enemy:mob=1920
- t331-s72-c64: enemy:mob=2118
- t331-s80-c64: enemy:mob=1381

## Motivos de decisión (cambios registrados): ENGAGE 24645, NONE 364, SEEK_ENEMY 1495

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
