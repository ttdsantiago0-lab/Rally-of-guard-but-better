# Simulación Rally - lote 20261219-173533-t609-fuga

Preset `t609-fuga` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t609-ctl | 30 | 27 % ± 5 | 73 % ± 5 | 5.5 ± 1.0 | 8.9 ± 0.2 | 106 ± 15 | 278 ± 6 | 259 ± 16 | 85 % ± 1 | 19.3 ± 0.6 | 4.6 ± 0.1 | 0 |
| t609-bf | 30 | 10 % ± 4 | 90 % ± 4 | 1.7 ± 0.7 | 10.6 ± 0.5 | 56 ± 12 | 259 ± 7 | 322 ± 11 | 90 % ± 1 | 18.0 ± 0.7 | 3.3 ± 0.3 | 0 |
| t609-plan | 30 | 18 % ± 4 | 82 % ± 4 | 3.3 ± 0.8 | 9.6 ± 0.4 | 83 ± 14 | 265 ± 6 | 302 ± 11 | 88 % ± 1 | 20.5 ± 0.8 | 6.4 ± 0.9 | 0 |
| t609-noscn | 30 | 23 % ± 5 | 77 % ± 5 | 4.4 ± 0.9 | 9.9 ± 0.3 | 98 ± 14 | 258 ± 6 | 283 ± 14 | 90 % ± 1 | 22.5 ± 1.0 | 5.7 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t609-ctl semilla 83600: sprint → draw (14/10 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 47 de 47 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t609-ctl: enemy:arrow=225 enemy:mob=59
- t609-bf: enemy:arrow=294 enemy:mob=104
- t609-plan: enemy:arrow=287 enemy:mob=65
- t609-noscn: enemy:arrow=264 enemy:mob=53

## Motivos de decisión (cambios registrados): COUNTERATTACK 41, DEGRADED_BUDGET 1, ENGAGE 7254, FOCUS_FIRE 175, FORMATION_HOLD 840, INSTRUCTION 2311, MORALE_SHAKEN 2021, MORALE_WAVERING 414, NONE 311, ORDER_OVERRIDE 810, OUTNUMBERED 3, OUT_OF_RANGE 1056, PAIR_BOUND 747, RALLIED 283, REFUSE_ATTACK 223, ROUTED_FLEE 1077, SEEK_ENEMY 921, SHOOT_AND_MOVE 446, STUCK 4, TARGET_PRIORITY 2279, THREAT_MEMORY 83, TOO_CLOSE 72, UNIT_BROKEN 49

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t609-ctl: 16/30 corridas llegaron al tope de tiempo
- t609-ctl: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
