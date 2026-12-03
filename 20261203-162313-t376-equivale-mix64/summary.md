# Simulación Rally - lote 20261203-162313-t376-equivale-mix64

Preset `t376-equivale-mix64` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t376-c64-s66 | 30 | 40 % ± 9 | 60 % ± 9 | 3.3 ± 0.9 | 6.5 ± 1.2 | 28 ± 1 | 1452 ± 18 | 1445 ± 13 | 82 % ± 1 | 16.8 ± 0.4 | 10.5 ± 0.2 | 0 |
| t376-c64-s68 | 30 | 37 % ± 9 | 63 % ± 9 | 2.2 ± 0.7 | 5.6 ± 1.1 | 30 ± 1 | 1512 ± 18 | 1469 ± 10 | 81 % ± 1 | 17.0 ± 0.4 | 10.0 ± 0.2 | 0 |
| t376-c64-s70 | 30 | 7 % ± 5 | 93 % ± 5 | 0.6 ± 0.4 | 16.6 ± 1.2 | 26 ± 1 | 1359 ± 24 | 1466 ± 6 | 86 % ± 1 | 14.1 ± 0.4 | 10.7 ± 0.2 | 0 |
| t376-s66-c64 | 30 | 63 % ± 9 | 37 % ± 9 | 5.3 ± 1.0 | 2.3 ± 0.8 | 31 ± 1 | 1460 ± 11 | 1473 ± 15 | 79 % ± 1 | 19.3 ± 0.2 | 9.8 ± 0.3 | 0 |
| t376-s68-c64 | 30 | 60 % ± 9 | 40 % ± 9 | 5.2 ± 0.9 | 3.9 ± 1.0 | 30 ± 1 | 1443 ± 14 | 1519 ± 15 | 78 % ± 1 | 18.9 ± 0.3 | 9.8 ± 0.2 | 0 |
| t376-s70-c64 | 30 | 100 % ± 0 | 0 % ± 0 | 17.2 ± 1.0 | 0.0 ± 0.0 | 27 ± 1 | 1484 ± 3 | 1367 ± 18 | 73 % ± 0 | 20.8 ± 0.2 | 10.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t376-c64-s66 semilla 38600: sprint → blue (14/0 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 92 de 92 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t376-c64-s66: enemy:arrow=1694 enemy:mob=128
- t376-c64-s68: enemy:arrow=1711 enemy:mob=144
- t376-c64-s70: enemy:arrow=1659 enemy:mob=244
- t376-s66-c64: enemy:arrow=1769 enemy:mob=53
- t376-s68-c64: enemy:arrow=1805 enemy:mob=79
- t376-s70-c64: enemy:arrow=1520 enemy:mob=64

## Motivos de decisión (cambios registrados): ENGAGE 33484, NONE 338, OUT_OF_RANGE 2009, SEEK_ENEMY 36, TOO_CLOSE 8787

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
