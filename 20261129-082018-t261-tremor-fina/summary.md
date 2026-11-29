# Simulación Rally - lote 20261129-082018-t261-tremor-fina

Preset `t261-tremor-fina` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t261-escudos10 | 30 | 90 % ± 6 | 10 % ± 6 | 6.7 ± 0.5 | 0.1 ± 0.1 | 68 ± 5 | 759 ± 22 | 138 ± 8 | 0 % ± 0 | 18.7 ± 0.5 | 14.0 ± 0.5 | 0 |
| t261-escudos12 | 30 | 100 % ± 0 | 0 % ± 0 | 9.2 ± 0.4 | 0.0 ± 0.0 | 57 ± 2 | 708 ± 11 | 130 ± 8 | 0 % ± 0 | 22.6 ± 0.5 | 17.5 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t261-escudos10 semilla 27800: sprint → blue (9/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t261-escudos10: enemy:mob=17 enemy:tremorzilla_beam=81 env:radiation=1
- t261-escudos12: enemy:mob=18 enemy:tremorzilla_beam=63 env:radiation=3

## Motivos de decisión (cambios registrados): ENGAGE 1300, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 629, NONE 797, SEEK_ENEMY 894, STUCK 26

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
