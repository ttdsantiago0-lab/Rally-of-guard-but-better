# Simulación Rally - lote 20261206-070904-t442-equivale-cac64

Preset `t442-equivale-cac64` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t442-c64-s64 | 30 | 100 % ± 0 | 0 % ± 0 | 38.1 ± 0.9 | 0.0 ± 0.0 | 15 ± 0 | 1536 ± 0 | 1124 ± 9 | 0 % ± 0 | 4.5 ± 0.1 | 10.6 ± 0.0 | 0 |
| t442-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 28.7 ± 1.3 | 0.0 ± 0.0 | 16 ± 0 | 1632 ± 0 | 1239 ± 13 | 0 % ± 0 | 4.2 ± 0.1 | 10.3 ± 0.1 | 0 |
| t442-c64-s72 | 30 | 90 % ± 6 | 10 % ± 6 | 14.7 ± 1.4 | 0.7 ± 0.4 | 19 ± 0 | 1722 ± 4 | 1389 ± 14 | 0 % ± 0 | 3.9 ± 0.0 | 9.7 ± 0.2 | 0 |
| t442-c64-s76 | 30 | 13 % ± 6 | 87 % ± 6 | 1.4 ± 0.9 | 17.6 ± 1.8 | 19 ± 0 | 1655 ± 17 | 1523 ± 8 | 0 % ± 0 | 3.5 ± 0.0 | 10.0 ± 0.2 | 0 |
| t442-c64-s80 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 35.8 ± 1.2 | 17 ± 0 | 1529 ± 13 | 1536 ± 0 | 0 % ± 0 | 3.4 ± 0.0 | 9.6 ± 0.2 | 0 |
| t442-s64-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 41.7 ± 0.8 | 14 ± 0 | 1077 ± 11 | 1536 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 9.4 ± 0.1 | 0 |
| t442-s68-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 32.0 ± 1.1 | 16 ± 0 | 1213 ± 13 | 1632 ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 8.5 ± 0.1 | 0 |
| t442-s72-c64 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 19.2 ± 1.5 | 18 ± 0 | 1357 ± 16 | 1726 ± 2 | 0 % ± 0 | 4.2 ± 0.0 | 8.2 ± 0.2 | 0 |
| t442-s76-c64 | 30 | 83 % ± 7 | 17 % ± 7 | 13.0 ± 1.6 | 1.5 ± 0.8 | 20 ± 0 | 1522 ± 7 | 1703 ± 16 | 0 % ± 0 | 4.8 ± 0.1 | 9.3 ± 0.2 | 0 |
| t442-s80-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 32.2 ± 1.7 | 0.2 ± 0.2 | 17 ± 0 | 1535 ± 1 | 1568 ± 19 | 0 % ± 0 | 5.4 ± 0.1 | 10.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t442-c64-s64 semilla 50100: sprint → blue (39/0 vivos), normal → blue (33/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 146 de 146 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t442-c64-s64: enemy:mob=777
- t442-c64-s68: enemy:mob=1059
- t442-c64-s72: enemy:mob=1478
- t442-c64-s76: enemy:mob=1877
- t442-c64-s80: enemy:mob=1920
- t442-s64-c64: enemy:mob=1920
- t442-s68-c64: enemy:mob=2040
- t442-s72-c64: enemy:mob=2152
- t442-s76-c64: enemy:mob=1890
- t442-s80-c64: enemy:mob=1434

## Motivos de decisión (cambios registrados): ENGAGE 41023, NONE 550, SEEK_ENEMY 2404

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
