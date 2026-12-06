# Simulación Rally - lote 20261206-053920-t432-escalera-aj2

Preset `t432-escalera-aj2` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t432-c64-s64 | 30 | 100 % ± 0 | 0 % ± 0 | 18.3 ± 0.5 | 0.0 ± 0.0 | 18 ± 0 | 1485 ± 3 | 1152 ± 11 | 80 % ± 1 | 20.7 ± 0.2 | 10.9 ± 0.1 | 0 |
| t432-s64-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.9 ± 0.4 | 18 ± 0 | 1161 ± 9 | 1487 ± 2 | 86 % ± 0 | 15.9 ± 0.2 | 10.1 ± 0.1 | 0 |
| t432-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 15.2 ± 0.6 | 0.0 ± 0.0 | 20 ± 0 | 1578 ± 4 | 1224 ± 11 | 80 % ± 1 | 21.2 ± 0.2 | 10.9 ± 0.0 | 0 |
| t432-s68-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.7 ± 0.7 | 21 ± 0 | 1239 ± 14 | 1574 ± 3 | 84 % ± 1 | 17.4 ± 0.2 | 8.8 ± 0.1 | 0 |
| t432-c64-s72 | 30 | 97 % ± 3 | 3 % ± 3 | 8.9 ± 0.7 | 0.3 ± 0.3 | 24 ± 0 | 1669 ± 4 | 1347 ± 13 | 81 % ± 1 | 21.5 ± 0.2 | 10.5 ± 0.1 | 0 |
| t432-s72-c64 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 8.8 ± 0.9 | 25 ± 1 | 1356 ± 13 | 1669 ± 3 | 82 % ± 0 | 19.7 ± 0.2 | 8.3 ± 0.1 | 0 |
| t432-c64-s76 | 30 | 50 % ± 9 | 50 % ± 9 | 3.4 ± 0.8 | 3.1 ± 0.7 | 27 ± 1 | 1730 ± 10 | 1427 ± 11 | 84 % ± 1 | 20.4 ± 0.3 | 9.8 ± 0.2 | 0 |
| t432-s76-c64 | 30 | 72 % ± 8 | 28 % ± 8 | 5.1 ± 0.8 | 1.6 ± 0.6 | 26 ± 0 | 1456 ± 8 | 1704 ± 11 | 78 % ± 0 | 21.8 ± 0.2 | 9.3 ± 0.1 | 0 |
| t432-c64-s80 | 30 | 10 % ± 6 | 90 % ± 6 | 0.7 ± 0.4 | 9.8 ± 1.0 | 25 ± 1 | 1713 ± 16 | 1468 ± 4 | 87 % ± 0 | 18.6 ± 0.3 | 9.5 ± 0.2 | 0 |
| t432-s80-c64 | 30 | 93 % ± 5 | 7 % ± 5 | 10.5 ± 0.8 | 0.2 ± 0.2 | 25 ± 0 | 1480 ± 4 | 1713 ± 14 | 75 % ± 0 | 22.8 ± 0.1 | 10.8 ± 0.1 | 0 |
| t432-c64-s84 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 14.4 ± 1.2 | 25 ± 1 | 1714 ± 20 | 1472 ± 3 | 88 % ± 0 | 17.7 ± 0.3 | 9.8 ± 0.1 | 0 |
| t432-s84-c64 | 30 | 100 % ± 0 | 0 % ± 0 | 18.2 ± 0.6 | 0.0 ± 0.0 | 22 ± 0 | 1466 ± 3 | 1641 ± 14 | 72 % ± 1 | 23.3 ± 0.1 | 10.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t432-c64-s64 semilla 47800: sprint → blue (23/0 vivos), normal → blue (17/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 189 de 189 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t432-c64-s64: enemy:arrow=1189 enemy:mob=183
- t432-s64-c64: enemy:arrow=1678 enemy:mob=242
- t432-c64-s68: enemy:arrow=1262 enemy:mob=203
- t432-s68-c64: enemy:arrow=1778 enemy:mob=262
- t432-c64-s72: enemy:arrow=1388 enemy:mob=265
- t432-s72-c64: enemy:arrow=1914 enemy:mob=239
- t432-c64-s76: enemy:arrow=1510 enemy:mob=307
- t432-s76-c64: enemy:arrow=1938 enemy:mob=189
- t432-c64-s80: enemy:arrow=1581 enemy:mob=318
- t432-s80-c64: enemy:arrow=1890 enemy:mob=195
- t432-c64-s84: enemy:arrow=1579 enemy:mob=339
- t432-s84-c64: enemy:arrow=1825 enemy:mob=148

## Motivos de decisión (cambios registrados): ENGAGE 51046, NONE 274, OUT_OF_RANGE 1866, SEEK_ENEMY 30, TOO_CLOSE 367

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
