# Simulación Rally - lote 20261206-073223-t443-equivale-cac64-2

Preset `t443-equivale-cac64-2` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t443-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 29.4 ± 1.2 | 0.0 ± 0.0 | 16 ± 0 | 1632 ± 0 | 1239 ± 12 | 0 % ± 0 | 4.1 ± 0.1 | 10.4 ± 0.1 | 0 |
| t443-c64-s70 | 30 | 100 % ± 0 | 0 % ± 0 | 23.8 ± 1.5 | 0.0 ± 0.0 | 18 ± 0 | 1680 ± 0 | 1299 ± 16 | 0 % ± 0 | 4.1 ± 0.1 | 10.2 ± 0.1 | 0 |
| t443-c64-s72 | 30 | 77 % ± 8 | 23 % ± 8 | 11.7 ± 1.6 | 1.7 ± 0.8 | 20 ± 0 | 1713 ± 8 | 1420 ± 17 | 0 % ± 0 | 3.7 ± 0.0 | 9.5 ± 0.2 | 0 |
| t443-c64-s74 | 30 | 47 % ± 9 | 53 % ± 9 | 5.1 ± 1.2 | 8.4 ± 1.7 | 20 ± 0 | 1697 ± 16 | 1488 ± 12 | 0 % ± 0 | 3.6 ± 0.0 | 9.7 ± 0.2 | 0 |
| t443-c64-s76 | 30 | 10 % ± 6 | 90 % ± 6 | 1.2 ± 0.7 | 18.0 ± 1.6 | 20 ± 0 | 1637 ± 16 | 1527 ± 6 | 0 % ± 0 | 3.5 ± 0.0 | 9.6 ± 0.2 | 0 |
| t443-c64-s78 | 30 | 3 % ± 3 | 97 % ± 3 | 0.5 ± 0.5 | 27.9 ± 2.1 | 18 ± 0 | 1584 ± 21 | 1532 ± 4 | 0 % ± 0 | 3.4 ± 0.0 | 9.8 ± 0.2 | 0 |
| t443-s68-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 32.6 ± 0.9 | 16 ± 0 | 1196 ± 11 | 1632 ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 8.8 ± 0.2 | 0 |
| t443-s70-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 25.3 ± 1.4 | 17 ± 0 | 1286 ± 15 | 1680 ± 0 | 0 % ± 0 | 4.1 ± 0.0 | 8.3 ± 0.1 | 0 |
| t443-s72-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 20.7 ± 1.4 | 18 ± 0 | 1339 ± 14 | 1728 ± 0 | 0 % ± 0 | 4.2 ± 0.0 | 8.1 ± 0.1 | 0 |
| t443-s74-c64 | 30 | 40 % ± 9 | 60 % ± 9 | 5.4 ± 1.5 | 9.1 ± 2.0 | 20 ± 0 | 1456 ± 19 | 1724 ± 15 | 0 % ± 0 | 4.4 ± 0.0 | 8.4 ± 0.2 | 0 |
| t443-s76-c64 | 30 | 70 % ± 9 | 30 % ± 9 | 11.7 ± 1.6 | 2.4 ± 0.8 | 20 ± 0 | 1515 ± 7 | 1706 ± 17 | 0 % ± 0 | 4.8 ± 0.1 | 9.3 ± 0.2 | 0 |
| t443-s78-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 19.6 ± 1.7 | 0.5 ± 0.5 | 19 ± 0 | 1532 ± 4 | 1672 ± 17 | 0 % ± 0 | 5.1 ± 0.1 | 9.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t443-c64-s68 semilla 50300: sprint → blue (37/0 vivos), normal → blue (34/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 163 de 163 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t443-c64-s68: enemy:mob=1039
- t443-c64-s70: enemy:mob=1206
- t443-c64-s72: enemy:mob=1569
- t443-c64-s74: enemy:mob=1766
- t443-c64-s76: enemy:mob=1885
- t443-c64-s78: enemy:mob=1906
- t443-s68-c64: enemy:mob=2040
- t443-s70-c64: enemy:mob=2100
- t443-s72-c64: enemy:mob=2160
- t443-s74-c64: enemy:mob=2058
- t443-s76-c64: enemy:mob=1929
- t443-s78-c64: enemy:mob=1752

## Motivos de decisión (cambios registrados): ENGAGE 49632, NONE 550, SEEK_ENEMY 2481

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
