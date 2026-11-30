# Simulación Rally - lote 20261130-075641-t308-llano-duro

Preset `t308-llano-duro` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t308-v12 | 30 | 100 % ± 0 | 0 % ± 0 | 5.1 ± 0.2 | 0.0 ± 0.0 | 10 ± 0 | 324 ± 2 | 85 ± 3 | 92 % ± 1 | 9.1 ± 0.3 | 8.0 ± 0.3 | 0 |
| t308-v12-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.1 | 0.0 ± 0.0 | 12 ± 0 | 322 ± 1 | 98 ± 2 | 86 % ± 1 | 9.9 ± 0.2 | 7.9 ± 0.3 | 0 |
| t308-v16 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 432 ± 2 | 103 ± 0 | 95 % ± 1 | 10.1 ± 0.1 | 8.1 ± 0.2 | 0 |
| t308-v16-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 16 ± 0 | 432 ± 2 | 103 ± 0 | 88 % ± 1 | 9.8 ± 0.2 | 8.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t308-v12 semilla 30800: sprint → blue (5/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t308-v12: enemy:mob=87
- t308-v12-solo: enemy:mob=107
- t308-v16: enemy:mob=119
- t308-v16-solo: enemy:mob=120

## Motivos de decisión (cambios registrados): ENGAGE 972, LOW_HEALTH_RETREAT 351, OUT_OF_RANGE 3, SEEK_ENEMY 13, TOO_CLOSE 5

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
