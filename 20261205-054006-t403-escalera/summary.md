# Simulación Rally - lote 20261205-054006-t403-escalera

Preset `t403-escalera` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t403-m64-c64-s76 | 30 | 100 % ± 0 | 0 % ± 0 | 19.6 ± 0.8 | 0.0 ± 0.0 | 23 ± 0 | 1764 ± 3 | 1170 ± 16 | 75 % ± 1 | 20.2 ± 0.2 | 11.6 ± 0.1 | 0 |
| t403-m64-s76-c64 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 15.9 ± 1.2 | 25 ± 0 | 1220 ± 23 | 1766 ± 5 | 82 % ± 1 | 15.8 ± 0.4 | 8.8 ± 0.1 | 0 |
| t403-m64-c64-s78 | 30 | 10 % ± 6 | 90 % ± 6 | 0.9 ± 0.5 | 8.3 ± 1.0 | 28 ± 1 | 1713 ± 16 | 1462 ± 7 | 85 % ± 1 | 17.4 ± 0.3 | 10.1 ± 0.2 | 0 |
| t403-m64-s78-c64 | 30 | 87 % ± 6 | 13 % ± 6 | 7.9 ± 0.9 | 0.8 ± 0.5 | 30 ± 1 | 1469 ± 8 | 1699 ± 14 | 76 % ± 1 | 20.2 ± 0.2 | 9.2 ± 0.2 | 0 |
| t403-m64-c64-s82 | 30 | 87 % ± 6 | 13 % ± 6 | 9.5 ± 0.9 | 0.8 ± 0.4 | 28 ± 0 | 1899 ± 6 | 1349 ± 14 | 79 % ± 1 | 20.1 ± 0.2 | 11.0 ± 0.2 | 0 |
| t403-m64-s82-c64 | 30 | 33 % ± 9 | 67 % ± 9 | 3.6 ± 1.1 | 6.6 ± 1.1 | 29 ± 1 | 1380 ± 16 | 1856 ± 19 | 78 % ± 1 | 18.9 ± 0.4 | 9.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t403-m64-c64-s76 semilla 41800: sprint → blue (18/0 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 96 de 96 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t403-m64-c64-s76: enemy:arrow=1130 enemy:mob=202
- t403-m64-s76-c64: enemy:arrow=2119 enemy:mob=152
- t403-m64-c64-s78: enemy:arrow=1613 enemy:mob=281
- t403-m64-s78-c64: enemy:arrow=1978 enemy:mob=126
- t403-m64-c64-s82: enemy:arrow=1383 enemy:mob=253
- t403-m64-s82-c64: enemy:arrow=2219 enemy:mob=132

## Motivos de decisión (cambios registrados): ENGAGE 31896, NONE 338, OUT_OF_RANGE 2193, SEEK_ENEMY 38, TOO_CLOSE 4976

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
