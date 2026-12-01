# Simulación Rally - lote 20261201-004036-t314-llano-tiradores

Preset `t314-llano-tiradores` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t314-v6p8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 373 ± 2 | 41 ± 3 | 91 % ± 1 | 9.6 ± 0.2 | 7.7 ± 0.2 | 0 |
| t314-v6p8-solo | 30 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.1 | 0.0 ± 0.0 | 14 ± 0 | 369 ± 2 | 47 ± 4 | 87 % ± 1 | 9.7 ± 0.2 | 8.5 ± 0.2 | 0 |
| t314-v4p12 | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 15 ± 0 | 416 ± 2 | 29 ± 2 | 92 % ± 1 | 9.6 ± 0.2 | 8.0 ± 0.2 | 0 |
| t314-v4p12-solo | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 16 ± 0 | 412 ± 2 | 26 ± 2 | 88 % ± 1 | 9.4 ± 0.2 | 8.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t314-v6p8 semilla 31400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t314-v6p8: enemy:arrow=1 enemy:mob=18
- t314-v6p8-solo: enemy:arrow=2 enemy:mob=22
- t314-v4p12: enemy:mob=6
- t314-v4p12-solo: enemy:mob=5

## Motivos de decisión (cambios registrados): ENGAGE 993, LOW_HEALTH_RETREAT 109, NONE 1, SEEK_ENEMY 51, STUCK 1, TOO_CLOSE 25

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
