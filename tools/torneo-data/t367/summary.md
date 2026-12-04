# Simulación Rally - lote 20261203-142756-t367-mixto16c

Preset `t367-mixto16c` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t367-r20 | 30 | 100 % ± 0 | 0 % ± 0 | 9.7 ± 0.3 | 0.0 ± 0.0 | 11 ± 0 | 536 ± 2 | 179 ± 6 | 89 % ± 1 | 10.0 ± 0.2 | 7.9 ± 0.2 | 0 |
| t367-r20-solo | 30 | 100 % ± 0 | 0 % ± 0 | 9.9 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 535 ± 2 | 176 ± 5 | 83 % ± 1 | 10.1 ± 0.2 | 8.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t367-r20 semilla 37500: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t367-r20: enemy:mob=188
- t367-r20-solo: enemy:mob=183

## Motivos de decisión (cambios registrados): ENGAGE 977, LOW_HEALTH_RETREAT 356, SEEK_ENEMY 44, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
