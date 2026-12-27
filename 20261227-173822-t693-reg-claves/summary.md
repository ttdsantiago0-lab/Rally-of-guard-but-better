# Simulación Rally - lote 20261227-173822-t693-reg-claves

Preset `t693-reg-claves` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t693-avance | 30 | 100 % ± 0 | 0 % ± 0 | 8.3 ± 0.4 | 0.0 ± 0.0 | 115 ± 0 | 368 ± 1 | 244 ± 6 | 88 % ± 1 | 36.5 ± 0.0 | 6.4 ± 0.0 | 0 |
| t693-lanza | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 148 ± 1 | 21 ± 1 | 0 % ± 0 | 2.6 ± 0.1 | 2.8 ± 0.1 | 0 |
| t693-minas | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 180 ± 3 | 30 ± 1 | 0 % ± 0 | 2.9 ± 0.1 | 3.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t693-avance semilla 96600: sprint → blue (6/0 vivos), normal → blue (10/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t693-avance: enemy:arrow=199 enemy:mob=33
- t693-lanza: enemy:mob=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 97, DEGRADED_BUDGET 1, ENGAGE 2521, FORMATION_HOLD 2210, INSTRUCTION 5476, LOW_HEALTH_RETREAT 48, MORALE_SHAKEN 114, MORALE_WAVERING 1, OUT_OF_RANGE 13, PAIR_BOUND 310, REFUSE_ATTACK 1, SEEK_ENEMY 924, SHOOT_AND_MOVE 144, TARGET_PRIORITY 1415, THREAT_MEMORY 120, TOO_CLOSE 155

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
