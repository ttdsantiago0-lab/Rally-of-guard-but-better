# Simulación Rally - lote 20261216-051532-t511-r5-prio

Preset `t511-r5-prio` · velocidad `sprint` · 125 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t511-r0 | 29 | 62 % ± 9 | 38 % ± 9 | 2.6 ± 0.5 | 1.5 ± 0.5 | 16 ± 2 | 325 ± 3 | 317 ± 3 | 95 % ± 1 | 9.7 ± 0.2 | 9.2 ± 0.5 | 4 |
| t511-r5 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 5.6 ± 0.4 | 14 ± 0 | 254 ± 6 | 340 ± 2 | 83 % ± 1 | 9.7 ± 0.2 | 9.1 ± 0.2 | 0 |
| t511-r5-real | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 6.1 ± 0.4 | 14 ± 0 | 261 ± 5 | 335 ± 1 | 87 % ± 1 | 9.3 ± 0.2 | 9.9 ± 0.3 | 0 |
| t511-r5-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 6.3 ± 0.5 | 0.0 ± 0.0 | 12 ± 0 | 332 ± 1 | 283 ± 5 | 88 % ± 1 | 10.7 ± 0.3 | 10.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t511-r0 semilla 67300: sprint → red (0/8 vivos), normal → draw (1/1 vivos)
- t511-r0 semilla 75077: sprint → ? (0/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 50 de 50 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t511-r0: enemy:arrow=228 enemy:mob=133
- t511-r5: enemy:arrow=430 enemy:mob=17
- t511-r5-real: enemy:arrow=384 enemy:mob=64
- t511-r5-sinprio: enemy:arrow=133 enemy:mob=127

## Motivos de decisión (cambios registrados): COUNTERATTACK 95, DEGRADED_BUDGET 4, ENGAGE 7216, FOCUS_FIRE 11, MORALE_SHAKEN 2437, MORALE_WAVERING 267, NONE 14, OUTNUMBERED 20, OUT_OF_RANGE 27, PAIR_BOUND 681, REFUSE_ATTACK 218, ROUTED_FLEE 43, SEEK_ENEMY 26, SHOOT_AND_MOVE 294, TARGET_PRIORITY 1890, THREAT_MEMORY 127

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t511-r0 - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t511-r0: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
