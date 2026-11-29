# Simulación Rally - lote 20261129-134505-t285-ordcolas-b100

Preset `t285-ordcolas-b100` · velocidad `sprint` · 161 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t285-avanzar-b100-base | 20 | 100 % ± 0 | 0 % ± 0 | 45.7 ± 0.7 | 0.0 ± 0.0 | 55 ± 2 | 10853 ± 8 | 1510 ± 23 | 94 % ± 1 | 12.6 ± 1.9 | 10.7 ± 0.6 | 0 |
| t285-avanzar-b100-now | 20 | 100 % ± 0 | 0 % ± 0 | 45.7 ± 1.0 | 0.0 ± 0.0 | 54 ± 1 | 10841 ± 11 | 1505 ± 28 | 95 % ± 1 | 11.2 ± 0.8 | 10.4 ± 0.6 | 0 |
| t285-avanzar-b100-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 42.6 ± 1.3 | 0.0 ± 0.0 | 55 ± 1 | 10852 ± 11 | 1597 ± 36 | 95 % ± 1 | 10.5 ± 0.4 | 11.1 ± 0.5 | 0 |
| t285-avanzar-b100-now-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 40.1 ± 1.1 | 0.0 ± 0.0 | 56 ± 1 | 10852 ± 10 | 1645 ± 34 | 95 % ± 1 | 11.8 ± 0.7 | 13.8 ± 0.6 | 0 |
| t285-retirarse-b100-base | 20 | 100 % ± 0 | 0 % ± 0 | 46.1 ± 0.8 | 0.0 ± 0.0 | 60 ± 3 | 10846 ± 13 | 1511 ± 26 | 95 % ± 1 | 15.6 ± 2.0 | 10.6 ± 0.4 | 0 |
| t285-retirarse-b100-now | 20 | 100 % ± 0 | 0 % ± 0 | 44.6 ± 1.0 | 0.0 ± 0.0 | 58 ± 2 | 10845 ± 10 | 1534 ± 29 | 95 % ± 1 | 14.5 ± 1.3 | 10.9 ± 0.5 | 0 |
| t285-retirarse-b100-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 43.7 ± 1.1 | 0.0 ± 0.0 | 53 ± 1 | 10865 ± 13 | 1585 ± 27 | 95 % ± 1 | 11.1 ± 0.7 | 13.2 ± 0.5 | 0 |
| t285-retirarse-b100-now-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 43.1 ± 1.2 | 0.0 ± 0.0 | 60 ± 2 | 10848 ± 12 | 1585 ± 31 | 94 % ± 1 | 14.2 ± 1.1 | 12.2 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t285-avanzar-b100-base semilla 28500: sprint → blue (42/0 vivos), normal → blue (48/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 160 de 160 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t285-avanzar-b100-base: enemy:mob=1086
- t285-avanzar-b100-now: enemy:mob=1086
- t285-avanzar-b100-nodelay: enemy:mob=1149
- t285-avanzar-b100-now-nodelay: enemy:mob=1199
- t285-retirarse-b100-base: enemy:mob=1078
- t285-retirarse-b100-now: enemy:mob=1109
- t285-retirarse-b100-nodelay: enemy:mob=1126
- t285-retirarse-b100-now-nodelay: enemy:mob=1138

## Motivos de decisión (cambios registrados): ENGAGE 203875, FORMATION_HOLD 11643, INSTRUCTION 207850, LOW_HEALTH_RETREAT 1241, OUT_OF_RANGE 5498, SEEK_ENEMY 1790, TOO_CLOSE 4604

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t285-avanzar-b100-now-nodelay: pico de Rally 21 ms en un tick (media de picos)
