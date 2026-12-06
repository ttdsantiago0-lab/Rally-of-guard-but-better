# Simulación Rally - lote 20261206-045216-t429-escalera-aj

Preset `t429-escalera-aj` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t429-c64-s64 | 30 | 100 % ± 0 | 0 % ± 0 | 18.6 ± 0.5 | 0.0 ± 0.0 | 18 ± 0 | 1481 ± 3 | 1144 ± 9 | 79 % ± 0 | 20.9 ± 0.2 | 10.9 ± 0.1 | 0 |
| t429-s64-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.6 ± 0.5 | 18 ± 0 | 1165 ± 11 | 1484 ± 3 | 86 % ± 1 | 15.7 ± 0.2 | 10.2 ± 0.1 | 0 |
| t429-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 14.7 ± 0.5 | 0.0 ± 0.0 | 20 ± 0 | 1577 ± 3 | 1223 ± 12 | 80 % ± 0 | 21.2 ± 0.1 | 10.8 ± 0.1 | 0 |
| t429-s68-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.7 ± 0.6 | 21 ± 0 | 1259 ± 14 | 1579 ± 3 | 84 % ± 0 | 17.7 ± 0.2 | 8.9 ± 0.1 | 0 |
| t429-c64-s72 | 30 | 100 % ± 0 | 0 % ± 0 | 9.4 ± 0.8 | 0.0 ± 0.0 | 24 ± 1 | 1675 ± 4 | 1345 ± 14 | 81 % ± 0 | 21.2 ± 0.1 | 10.5 ± 0.1 | 0 |
| t429-s72-c64 | 30 | 23 % ± 8 | 77 % ± 8 | 1.1 ± 0.5 | 7.6 ± 1.0 | 25 ± 0 | 1375 ± 17 | 1662 ± 7 | 81 % ± 0 | 19.9 ± 0.3 | 8.8 ± 0.1 | 0 |
| t429-c64-s76 | 30 | 60 % ± 9 | 40 % ± 9 | 3.9 ± 0.8 | 3.5 ± 0.9 | 26 ± 1 | 1719 ± 13 | 1424 ± 11 | 84 % ± 1 | 20.3 ± 0.3 | 10.0 ± 0.2 | 0 |
| t429-s76-c64 | 30 | 53 % ± 9 | 47 % ± 9 | 4.1 ± 0.8 | 2.9 ± 0.6 | 26 ± 0 | 1439 ± 8 | 1712 ± 13 | 78 % ± 1 | 21.6 ± 0.2 | 9.3 ± 0.2 | 0 |
| t429-c64-s80 | 30 | 17 % ± 7 | 83 % ± 7 | 0.6 ± 0.2 | 8.6 ± 1.1 | 27 ± 1 | 1735 ± 19 | 1465 ± 5 | 86 % ± 0 | 19.0 ± 0.3 | 9.2 ± 0.2 | 0 |
| t429-s80-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 10.5 ± 0.9 | 0.3 ± 0.3 | 24 ± 1 | 1467 ± 4 | 1705 ± 15 | 76 % ± 0 | 22.6 ± 0.1 | 10.6 ± 0.2 | 0 |
| t429-c64-s84 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.3 ± 0.7 | 23 ± 0 | 1681 ± 15 | 1464 ± 2 | 89 % ± 0 | 17.0 ± 0.2 | 9.8 ± 0.1 | 0 |
| t429-s84-c64 | 30 | 100 % ± 0 | 0 % ± 0 | 16.8 ± 0.7 | 0.0 ± 0.0 | 22 ± 0 | 1469 ± 3 | 1669 ± 13 | 73 % ± 1 | 23.1 ± 0.1 | 10.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t429-c64-s64 semilla 41800: sprint → blue (18/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 195 de 195 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t429-c64-s64: enemy:arrow=1191 enemy:mob=171
- t429-s64-c64: enemy:arrow=1668 enemy:mob=252
- t429-c64-s68: enemy:arrow=1240 enemy:mob=239
- t429-s68-c64: enemy:arrow=1789 enemy:mob=251
- t429-c64-s72: enemy:arrow=1383 enemy:mob=254
- t429-s72-c64: enemy:arrow=1907 enemy:mob=220
- t429-c64-s76: enemy:arrow=1518 enemy:mob=285
- t429-s76-c64: enemy:arrow=1953 enemy:mob=203
- t429-c64-s80: enemy:arrow=1557 enemy:mob=346
- t429-s80-c64: enemy:arrow=1882 enemy:mob=203
- t429-c64-s84: enemy:arrow=1584 enemy:mob=336
- t429-s84-c64: enemy:arrow=1846 enemy:mob=171

## Motivos de decisión (cambios registrados): ENGAGE 50906, NONE 307, OUT_OF_RANGE 1871, SEEK_ENEMY 27, TOO_CLOSE 368

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
