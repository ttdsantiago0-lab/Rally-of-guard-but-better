# Simulación Rally - lote 20261130-051259-t297-arcopies-retirarse

Preset `t297-arcopies-retirarse` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t297-retirarse-b100-base | 30 | 100 % ± 0 | 0 % ± 0 | 43.8 ± 1.1 | 0.0 ± 0.0 | 59 ± 2 | 10851 ± 9 | 1566 ± 31 | 95 % ± 1 | 14.7 ± 1.2 | 11.7 ± 0.4 | 0 |
| t297-retirarse-b100-bowwalk | 30 | 100 % ± 0 | 0 % ± 0 | 45.5 ± 0.7 | 0.0 ± 0.0 | 56 ± 2 | 10865 ± 8 | 1522 ± 19 | 96 % ± 0 | 12.9 ± 1.0 | 11.9 ± 0.3 | 0 |
| t297-retirarse-b100-now-nodelay | 30 | 100 % ± 0 | 0 % ± 0 | 40.9 ± 0.9 | 0.0 ± 0.0 | 58 ± 1 | 10848 ± 9 | 1657 ± 28 | 95 % ± 0 | 13.2 ± 0.9 | 12.8 ± 0.5 | 0 |
| t297-retirarse-b100-now-nodelay-bowwalk | 30 | 100 % ± 0 | 0 % ± 0 | 40.6 ± 1.1 | 0.0 ± 0.0 | 59 ± 1 | 10843 ± 9 | 1660 ± 31 | 94 % ± 1 | 12.9 ± 0.7 | 12.3 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t297-retirarse-b100-base semilla 29700: sprint → blue (46/0 vivos), normal → blue (37/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t297-retirarse-b100-base: enemy:mob=1685
- t297-retirarse-b100-bowwalk: enemy:mob=1634
- t297-retirarse-b100-now-nodelay: enemy:mob=1773
- t297-retirarse-b100-now-nodelay-bowwalk: enemy:mob=1782

## Motivos de decisión (cambios registrados): ENGAGE 162685, FORMATION_HOLD 15703, INSTRUCTION 174010, LOW_HEALTH_RETREAT 1046, OUT_OF_RANGE 2885, SEEK_ENEMY 2511, TOO_CLOSE 4413

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
