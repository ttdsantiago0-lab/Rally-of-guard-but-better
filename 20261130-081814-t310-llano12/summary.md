# Simulación Rally - lote 20261130-081814-t310-llano12

Preset `t310-llano12` · velocidad `sprint` · 121 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t310-v12 | 60 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.1 | 0.0 ± 0.0 | 10 ± 0 | 320 ± 1 | 89 ± 2 | 92 % ± 1 | 9.0 ± 0.2 | 7.4 ± 0.2 | 0 |
| t310-v12-solo | 60 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 324 ± 1 | 99 ± 1 | 85 % ± 1 | 10.2 ± 0.2 | 7.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t310-v12 semilla 31000: sprint → blue (5/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t310-v12: enemy:mob=187
- t310-v12-solo: enemy:mob=223

## Motivos de decisión (cambios registrados): ENGAGE 970, LOW_HEALTH_RETREAT 367, NONE 1, SEEK_ENEMY 14, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
