# Simulación Rally - lote 20261227-173816-t693-reg-claves

Preset `t693-reg-claves` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t693-avance | 30 | 100 % ± 0 | 0 % ± 0 | 9.0 ± 0.4 | 0.0 ± 0.0 | 114 ± 0 | 369 ± 1 | 229 ± 5 | 87 % ± 1 | 36.6 ± 0.0 | 6.4 ± 0.0 | 0 |
| t693-lanza | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 148 ± 0 | 21 ± 1 | 0 % ± 0 | 2.6 ± 0.1 | 2.8 ± 0.1 | 0 |
| t693-minas | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 13 ± 1 | 185 ± 3 | 30 ± 2 | 0 % ± 0 | 3.0 ± 0.2 | 3.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t693-avance semilla 96100: sprint → blue (10/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t693-avance: enemy:arrow=191 enemy:mob=19
- t693-minas: enemy:mob=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 118, DEGRADED_BUDGET 2, ENGAGE 2455, FORMATION_HOLD 2100, INSTRUCTION 5373, LOW_HEALTH_RETREAT 39, MORALE_SHAKEN 122, MORALE_WAVERING 6, OUT_OF_RANGE 5, PAIR_BOUND 285, REFUSE_ATTACK 1, ROUTED_FLEE 1, SEEK_ENEMY 928, SHOOT_AND_MOVE 114, TARGET_PRIORITY 1411, THREAT_MEMORY 107, TOO_CLOSE 154

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
