# Simulación Rally - lote 20261219-023711-t582-confianza

Preset `t582-confianza` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t582-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.9 ± 0.3 | 11 ± 0 | 220 ± 4 | 341 ± 1 | 87 % ± 1 | 8.2 ± 0.1 | 9.0 ± 0.3 | 0 |
| t582-num | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.1 ± 0.1 | 13 ± 0 | 223 ± 3 | 340 ± 1 | 84 % ± 1 | 9.2 ± 0.2 | 9.1 ± 0.2 | 0 |
| t582-espejo | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.6 | 0.0 ± 0.0 | 12 ± 0 | 331 ± 1 | 279 ± 4 | 88 % ± 1 | 10.5 ± 0.2 | 10.6 ± 0.2 | 0 |
| t582-pelear | 30 | 33 % ± 6 | 67 % ± 6 | 0.9 ± 0.2 | 30.0 ± 3.9 | 90 ± 6 | 1609 ± 83 | 187 ± 5 | 95 % ± 1 | 12.4 ± 1.3 | 19.2 ± 2.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t582-ref semilla 82400: sprint → red (0/15 vivos), normal → red (0/15 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 46 de 46 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t582-ref: enemy:arrow=322 enemy:mob=128
- t582-num: enemy:arrow=400 enemy:mob=50
- t582-espejo: enemy:arrow=118 enemy:mob=121
- t582-pelear: enemy:mob=213

## Motivos de decisión (cambios registrados): COUNTERATTACK 46, DEGRADED_BUDGET 8, ENGAGE 5366, FOCUS_FIRE 9, LOW_HEALTH_RETREAT 4, MORALE_SHAKEN 1222, MORALE_WAVERING 59, NONE 10, OUTNUMBERED 34, OUT_OF_RANGE 89, PAIR_BOUND 658, REFUSE_ATTACK 54, ROUTED_FLEE 2, SEEK_ENEMY 25, SHOOT_AND_MOVE 285, STUCK 5, TARGET_PRIORITY 1807, THREAT_MEMORY 116, TOO_CLOSE 153

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
