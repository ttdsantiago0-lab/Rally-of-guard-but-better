# Simulación Rally - lote 20261202-121414-t347-mantener-firme2

Preset `t347-mantener-firme2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t347-b16-r4-base | 30 | 95 % ± 3 | 5 % ± 3 | 7.3 ± 0.2 | 0.4 ± 0.2 | 83 ± 4 | 1745 ± 4 | 244 ± 7 | 83 % ± 1 | 27.0 ± 1.6 | 20.8 ± 1.0 | 0 |
| t347-b16-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 49 ± 2 | 1742 ± 5 | 236 ± 3 | 89 % ± 1 | 17.9 ± 0.8 | 16.3 ± 0.5 | 0 |
| t347-b100-r4-base | 30 | 80 % ± 5 | 20 % ± 5 | 38.2 ± 1.6 | 2.0 ± 0.7 | 106 ± 4 | 10817 ± 15 | 1748 ± 49 | 89 % ± 1 | 22.0 ± 1.7 | 15.8 ± 0.8 | 0 |
| t347-b100-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 44.9 ± 0.8 | 0.0 ± 0.0 | 72 ± 2 | 10850 ± 8 | 1558 ± 25 | 89 % ± 1 | 16.1 ± 0.6 | 13.8 ± 0.4 | 0 |
| t347-b100-r2-base | 30 | 100 % ± 0 | 0 % ± 0 | 51.2 ± 0.4 | 0.0 ± 0.0 | 37 ± 3 | 5401 ± 8 | 1381 ± 5 | 90 % ± 1 | 19.0 ± 2.0 | 11.6 ± 0.2 | 0 |
| t347-b100-r2-firme | 30 | 100 % ± 0 | 0 % ± 0 | 50.7 ± 0.3 | 0.0 ± 0.0 | 28 ± 0 | 5417 ± 6 | 1384 ± 5 | 92 % ± 1 | 11.7 ± 0.5 | 11.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t347-b16-r4-base semilla 35200: sprint → blue (8/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t347-b16-r4-base: enemy:mob=262
- t347-b16-r4-firme: enemy:mob=244
- t347-b100-r4-base: enemy:mob=1853
- t347-b100-r4-firme: enemy:mob=1653
- t347-b100-r2-base: enemy:mob=1464
- t347-b100-r2-firme: enemy:mob=1480

## Motivos de decisión (cambios registrados): ENGAGE 24765, FORMATION_HOLD 3421, INSTRUCTION 9437, LOW_HEALTH_RETREAT 990, OUT_OF_RANGE 2695, SEEK_ENEMY 4221, TOO_CLOSE 252

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
