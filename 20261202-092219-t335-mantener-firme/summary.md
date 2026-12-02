# Simulación Rally - lote 20261202-092219-t335-mantener-firme

Preset `t335-mantener-firme` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t335-b16-r4-base | 30 | 92 % ± 3 | 8 % ± 3 | 7.6 ± 0.1 | 1.5 ± 0.9 | 86 ± 4 | 1721 ± 16 | 241 ± 4 | 83 % ± 1 | 29.6 ± 1.8 | 19.3 ± 0.9 | 0 |
| t335-b16-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 52 ± 1 | 1743 ± 3 | 235 ± 3 | 88 % ± 1 | 18.3 ± 0.7 | 16.2 ± 0.6 | 0 |
| t335-b16-r4-firme-nokite | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 37.8 ± 0.8 | 21 ± 0 | 1023 ± 13 | 432 ± 3 | 97 % ± 0 | 8.7 ± 0.1 | 10.4 ± 0.2 | 0 |
| t335-b100-r4-base | 30 | 75 % ± 5 | 25 % ± 5 | 37.0 ± 1.7 | 4.2 ± 2.0 | 108 ± 3 | 10789 ± 36 | 1785 ± 52 | 89 % ± 1 | 21.2 ± 1.4 | 17.9 ± 1.0 | 0 |
| t335-b100-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 43.3 ± 1.1 | 0.0 ± 0.0 | 76 ± 2 | 10846 ± 10 | 1595 ± 33 | 88 % ± 0 | 16.9 ± 0.5 | 14.7 ± 0.5 | 0 |
| t335-b100-r4-firme-nokite | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 258.7 ± 2.8 | 25 ± 1 | 5180 ± 62 | 2627 ± 8 | 99 % ± 0 | 9.6 ± 0.1 | 9.9 ± 0.1 | 0 |
| t335-b100-r1-base | 30 | 100 % ± 0 | 0 % ± 0 | 95.3 ± 0.4 | 0.0 ± 0.0 | 14 ± 0 | 2667 ± 4 | 327 ± 14 | 86 % ± 1 | 12.8 ± 0.1 | 12.3 ± 0.1 | 0 |
| t335-b100-r1-firme | 30 | 100 % ± 0 | 0 % ± 0 | 94.7 ± 0.5 | 0.0 ± 0.0 | 14 ± 0 | 2677 ± 5 | 334 ± 12 | 87 % ± 0 | 13.0 ± 0.1 | 12.3 ± 0.0 | 0 |
| t335-b100-r1-firme-nokite | 30 | 100 % ± 0 | 0 % ± 0 | 95.1 ± 0.3 | 0.0 ± 0.0 | 14 ± 0 | 2666 ± 4 | 325 ± 12 | 88 % ± 1 | 13.2 ± 0.2 | 12.4 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t335-b16-r4-base semilla 33700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 210 de 210 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t335-b16-r4-base: enemy:mob=252
- t335-b16-r4-firme: enemy:mob=246
- t335-b16-r4-firme-nokite: enemy:mob=480
- t335-b100-r4-base: enemy:mob=1889
- t335-b100-r4-firme: enemy:mob=1701
- t335-b100-r4-firme-nokite: enemy:mob=3000
- t335-b100-r1-base: enemy:mob=142
- t335-b100-r1-firme: enemy:mob=158
- t335-b100-r1-firme-nokite: enemy:mob=146

## Motivos de decisión (cambios registrados): ENGAGE 30108, FORMATION_HOLD 3148, INSTRUCTION 15384, LOW_HEALTH_RETREAT 978, OUT_OF_RANGE 2783, SEEK_ENEMY 6127, TOO_CLOSE 885

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
