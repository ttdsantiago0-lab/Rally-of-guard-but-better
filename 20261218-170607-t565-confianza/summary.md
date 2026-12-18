# Simulación Rally - lote 20261218-170607-t565-confianza

Preset `t565-confianza` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t565-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.9 ± 0.3 | 11 ± 0 | 213 ± 3 | 340 ± 1 | 85 % ± 1 | 8.1 ± 0.1 | 9.5 ± 0.3 | 0 |
| t565-num | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 7.1 ± 0.3 | 13 ± 0 | 225 ± 7 | 344 ± 1 | 85 % ± 1 | 9.4 ± 0.3 | 9.1 ± 0.3 | 0 |
| t565-espejo | 30 | 100 % ± 0 | 0 % ± 0 | 6.2 ± 0.5 | 0.0 ± 0.0 | 12 ± 0 | 332 ± 1 | 283 ± 4 | 87 % ± 1 | 10.7 ± 0.2 | 10.9 ± 0.2 | 0 |
| t565-pelear | 30 | 32 % ± 6 | 68 % ± 6 | 1.0 ± 0.2 | 28.5 ± 4.0 | 95 ± 6 | 1643 ± 87 | 180 ± 5 | 93 % ± 1 | 14.8 ± 1.8 | 20.0 ± 2.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t565-ref semilla 80300: sprint → red (0/13 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 48 de 48 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t565-ref: enemy:arrow=334 enemy:mob=116
- t565-num: enemy:arrow=401 enemy:mob=48
- t565-espejo: enemy:arrow=128 enemy:mob=136
- t565-pelear: enemy:mob=209

## Motivos de decisión (cambios registrados): COUNTERATTACK 57, DEGRADED_BUDGET 8, ENGAGE 5333, FOCUS_FIRE 5, LOW_HEALTH_RETREAT 1, MORALE_SHAKEN 1178, MORALE_WAVERING 65, NONE 8, OUTNUMBERED 41, OUT_OF_RANGE 97, PAIR_BOUND 672, REFUSE_ATTACK 56, ROUTED_FLEE 5, SEEK_ENEMY 31, SHOOT_AND_MOVE 270, STUCK 1, TARGET_PRIORITY 1814, THREAT_MEMORY 119, TOO_CLOSE 159

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
