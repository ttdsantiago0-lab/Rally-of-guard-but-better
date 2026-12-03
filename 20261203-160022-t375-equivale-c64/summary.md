# Simulación Rally - lote 20261203-160022-t375-equivale-c64

Preset `t375-equivale-c64` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t375-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 27.6 ± 1.1 | 0.0 ± 0.0 | 17 ± 0 | 1632 ± 0 | 1253 ± 12 | 0 % ± 0 | 4.1 ± 0.1 | 10.3 ± 0.1 | 0 |
| t375-c64-s72 | 30 | 80 % ± 7 | 20 % ± 7 | 12.9 ± 1.5 | 3.0 ± 1.4 | 19 ± 0 | 1699 ± 14 | 1411 ± 16 | 0 % ± 0 | 3.8 ± 0.1 | 9.8 ± 0.2 | 0 |
| t375-c64-s76 | 30 | 10 % ± 6 | 90 % ± 6 | 0.4 ± 0.3 | 17.7 ± 2.1 | 20 ± 0 | 1639 ± 23 | 1532 ± 3 | 0 % ± 0 | 3.5 ± 0.0 | 9.3 ± 0.2 | 0 |
| t375-s68-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 31.0 ± 1.2 | 16 ± 0 | 1223 ± 13 | 1632 ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 8.7 ± 0.1 | 0 |
| t375-s72-c64 | 30 | 10 % ± 6 | 90 % ± 6 | 0.5 ± 0.3 | 16.5 ± 1.6 | 18 ± 0 | 1380 ± 16 | 1724 ± 2 | 0 % ± 0 | 4.2 ± 0.0 | 8.3 ± 0.2 | 0 |
| t375-s76-c64 | 30 | 77 % ± 8 | 23 % ± 8 | 12.9 ± 1.9 | 3.2 ± 1.2 | 19 ± 0 | 1510 ± 10 | 1696 ± 18 | 0 % ± 0 | 4.7 ± 0.1 | 9.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t375-c64-s68 semilla 38500: sprint → blue (17/0 vivos), normal → blue (33/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 83 de 83 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t375-c64-s68: enemy:mob=1092
- t375-c64-s72: enemy:mob=1534
- t375-c64-s76: enemy:mob=1907
- t375-s68-c64: enemy:mob=2040
- t375-s72-c64: enemy:mob=2144
- t375-s76-c64: enemy:mob=1893

## Motivos de decisión (cambios registrados): ENGAGE 24679, NONE 235, SEEK_ENEMY 1191

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
