# Simulación Rally - lote 20261130-071211-t304-vigente-retirarse

Preset `t304-vigente-retirarse` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t304-retirarse-b16-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 36 ± 1 | 1738 ± 4 | 222 ± 2 | 91 % ± 0 | 11.2 ± 0.6 | 12.1 ± 0.3 | 0 |
| t304-retirarse-b16-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.0 | 0.0 ± 0.0 | 40 ± 1 | 1748 ± 3 | 225 ± 2 | 88 % ± 1 | 13.7 ± 0.8 | 12.8 ± 0.4 | 0 |
| t304-retirarse-b64-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 31.6 ± 0.2 | 0.0 ± 0.0 | 43 ± 1 | 6959 ± 7 | 926 ± 6 | 95 % ± 0 | 10.2 ± 0.6 | 11.4 ± 0.2 | 0 |
| t304-retirarse-b64-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 30.7 ± 0.3 | 0.0 ± 0.0 | 48 ± 1 | 6964 ± 8 | 955 ± 10 | 94 % ± 0 | 13.0 ± 0.9 | 11.3 ± 0.3 | 0 |
| t304-retirarse-b100-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 44.1 ± 0.8 | 0.0 ± 0.0 | 57 ± 2 | 10859 ± 9 | 1559 ± 25 | 95 % ± 0 | 13.7 ± 1.0 | 11.9 ± 0.3 | 0 |
| t304-retirarse-b100-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 46.2 ± 0.7 | 0.0 ± 0.0 | 64 ± 2 | 10840 ± 8 | 1500 ± 20 | 94 % ± 1 | 18.2 ± 1.5 | 10.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t304-retirarse-b16-hoy semilla 30400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t304-retirarse-b16-hoy: enemy:mob=240
- t304-retirarse-b16-ayer: enemy:mob=242
- t304-retirarse-b64-hoy: enemy:mob=972
- t304-retirarse-b64-ayer: enemy:mob=1000
- t304-retirarse-b100-hoy: enemy:mob=1677
- t304-retirarse-b100-ayer: enemy:mob=1613

## Motivos de decisión (cambios registrados): ENGAGE 126295, FORMATION_HOLD 12031, INSTRUCTION 131877, LOW_HEALTH_RETREAT 948, OUT_OF_RANGE 1966, SEEK_ENEMY 1550, TOO_CLOSE 2632

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
