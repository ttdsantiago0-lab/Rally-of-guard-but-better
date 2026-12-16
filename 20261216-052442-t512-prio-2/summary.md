# Simulación Rally - lote 20261216-052442-t512-prio-2

Preset `t512-prio-2` · velocidad `sprint` · 153 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t512-r0 | 30 | 50 % ± 9 | 50 % ± 9 | 2.1 ± 0.5 | 2.6 ± 0.6 | 13 ± 0 | 317 ± 3 | 320 ± 3 | 94 % ± 1 | 9.4 ± 0.3 | 9.4 ± 0.3 | 2 |
| t512-r5 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.2 ± 0.2 | 13 ± 0 | 248 ± 4 | 337 ± 1 | 84 % ± 1 | 9.2 ± 0.1 | 9.3 ± 0.3 | 0 |
| t512-r5-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 6.1 ± 0.5 | 0.0 ± 0.0 | 12 ± 0 | 334 ± 1 | 284 ± 4 | 88 % ± 1 | 10.8 ± 0.2 | 10.8 ± 0.2 | 0 |
| t512-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.4 | 11 ± 0 | 218 ± 4 | 340 ± 1 | 86 % ± 1 | 8.3 ± 0.1 | 9.3 ± 0.2 | 0 |
| t512-ref-sinprio | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.6 ± 0.4 | 12 ± 0 | 297 ± 4 | 339 ± 1 | 98 % ± 0 | 8.3 ± 0.1 | 8.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t512-r0 semilla 67700: sprint → red (0/3 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 45 de 45 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t512-r0: enemy:arrow=253 enemy:mob=135
- t512-r5: enemy:arrow=425 enemy:mob=25
- t512-r5-sinprio: enemy:arrow=126 enemy:mob=142
- t512-ref: enemy:arrow=341 enemy:mob=109
- t512-ref-sinprio: enemy:arrow=254 enemy:mob=196

## Motivos de decisión (cambios registrados): COUNTERATTACK 57, DEGRADED_BUDGET 13, ENGAGE 8831, FOCUS_FIRE 10, MORALE_SHAKEN 2813, MORALE_WAVERING 301, NONE 23, OUTNUMBERED 40, OUT_OF_RANGE 21, PAIR_BOUND 993, REFUSE_ATTACK 229, ROUTED_FLEE 19, SEEK_ENEMY 51, SHOOT_AND_MOVE 418, TARGET_PRIORITY 1793, THREAT_MEMORY 142, TOO_CLOSE 48

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t512-r0 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
