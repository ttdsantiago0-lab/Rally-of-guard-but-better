# Simulación Rally - lote 20261219-032556-t589-gap

Preset `t589-gap` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t589-g-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.2 ± 0.3 | 11 ± 0 | 209 ± 4 | 340 ± 1 | 85 % ± 1 | 7.9 ± 0.1 | 8.9 ± 0.2 | 0 |
| t589-g2 | 30 | 17 % ± 7 | 83 % ± 7 | 0.5 ± 0.2 | 5.1 ± 0.6 | 21 ± 0 | 398 ± 8 | 340 ± 3 | 88 % ± 1 | 12.0 ± 0.3 | 8.4 ± 0.3 | 0 |
| t589-g4 | 30 | 57 % ± 9 | 43 % ± 9 | 1.9 ± 0.4 | 2.5 ± 0.6 | 21 ± 0 | 433 ± 6 | 324 ± 6 | 88 % ± 1 | 13.7 ± 0.3 | 8.9 ± 0.3 | 0 |
| t589-g6 | 30 | 83 % ± 7 | 17 % ± 7 | 3.5 ± 0.4 | 0.8 ± 0.4 | 22 ± 1 | 449 ± 4 | 300 ± 6 | 85 % ± 1 | 14.7 ± 0.2 | 9.0 ± 0.3 | 0 |
| t589-g8 | 30 | 93 % ± 5 | 7 % ± 5 | 4.4 ± 0.4 | 0.3 ± 0.3 | 22 ± 0 | 448 ± 3 | 274 ± 7 | 83 % ± 1 | 14.2 ± 0.2 | 9.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t589-g-ref semilla 82750: sprint → red (0/17 vivos), normal → red (0/15 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 75 de 75 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t589-g-ref: enemy:arrow=329 enemy:mob=121
- t589-g2: enemy:arrow=359 enemy:mob=76
- t589-g4: enemy:arrow=341 enemy:mob=52
- t589-g6: enemy:arrow=291 enemy:mob=55
- t589-g8: enemy:arrow=258 enemy:mob=59

## Motivos de decisión (cambios registrados): COUNTERATTACK 97, DEGRADED_BUDGET 3, ENGAGE 11315, FOCUS_FIRE 128, MORALE_SHAKEN 2262, MORALE_WAVERING 427, NONE 30, OUTNUMBERED 43, OUT_OF_RANGE 261, PAIR_BOUND 2057, REFUSE_ATTACK 419, ROUTED_FLEE 118, SEEK_ENEMY 39, SHOOT_AND_MOVE 1062, TARGET_PRIORITY 6084, THREAT_MEMORY 124, TOO_CLOSE 206

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
