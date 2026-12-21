# Simulación Rally - lote 20261221-024256-t617-limpia

Preset `t617-limpia` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t617-ctl | 30 | 30 % ± 5 | 70 % ± 5 | 5.8 ± 0.9 | 8.9 ± 0.3 | 116 ± 15 | 278 ± 6 | 256 ± 16 | 85 % ± 1 | 17.9 ± 0.7 | 4.7 ± 0.1 | 0 |
| t617-ctl-c | 30 | 32 % ± 4 | 68 % ± 4 | 6.4 ± 0.9 | 9.2 ± 0.3 | 121 ± 14 | 269 ± 7 | 245 ± 16 | 85 % ± 1 | 18.3 ± 0.8 | 4.8 ± 0.1 | 0 |
| t617-unit-c | 30 | 18 % ± 4 | 82 % ± 4 | 2.9 ± 0.8 | 8.9 ± 0.3 | 79 ± 14 | 284 ± 6 | 303 ± 13 | 84 % ± 1 | 18.5 ± 0.7 | 4.5 ± 0.1 | 0 |
| t617-avz-c | 30 | 42 % ± 3 | 58 % ± 3 | 11.6 ± 1.0 | 7.4 ± 0.5 | 154 ± 11 | 337 ± 9 | 117 ± 21 | 81 % ± 1 | 15.3 ± 0.6 | 5.3 ± 0.1 | 0 |
| t617-rout-unit-c | 30 | 50 % ± 8 | 50 % ± 8 | 7.2 ± 1.2 | 4.4 ± 1.0 | 67 ± 12 | 384 ± 18 | 213 ± 23 | 79 % ± 2 | 34.2 ± 3.1 | 6.1 ± 0.4 | 0 |
| t617-rout-avz-c | 30 | 70 % ± 9 | 30 % ± 9 | 9.0 ± 1.2 | 3.2 ± 0.9 | 34 ± 2 | 405 ± 17 | 171 ± 24 | 75 % ± 1 | 25.6 ± 1.1 | 6.3 ± 0.2 | 0 |
| t617-avz | 30 | 33 % ± 4 | 67 % ± 4 | 8.1 ± 1.1 | 7.8 ± 0.5 | 127 ± 14 | 315 ± 11 | 197 ± 23 | 82 % ± 1 | 16.8 ± 0.5 | 5.3 ± 0.2 | 0 |
| t617-rout-avz | 30 | 73 % ± 8 | 27 % ± 8 | 8.2 ± 1.0 | 2.6 ± 0.8 | 35 ± 2 | 415 ± 16 | 200 ± 22 | 76 % ± 1 | 26.7 ± 1.1 | 5.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t617-ctl semilla 83600: sprint → red (0/7 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 154 de 154 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t617-ctl: enemy:arrow=220 enemy:mob=57
- t617-ctl-c: enemy:arrow=208 enemy:mob=51
- t617-unit-c: enemy:arrow=272 enemy:mob=90
- t617-avz-c: enemy:arrow=75 enemy:mob=28
- t617-rout-unit-c: enemy:arrow=183 enemy:mob=50
- t617-rout-avz-c: enemy:arrow=125 enemy:mob=55
- t617-avz: enemy:arrow=158 enemy:mob=48
- t617-rout-avz: enemy:arrow=150 enemy:mob=53

## Motivos de decisión (cambios registrados): COUNTERATTACK 95, DEGRADED_BUDGET 2, ENGAGE 15762, FOCUS_FIRE 1444, FORMATION_HOLD 2694, INSTRUCTION 17543, MORALE_SHAKEN 3082, MORALE_WAVERING 247, NONE 135, OUTNUMBERED 2, OUT_OF_RANGE 3353, PAIR_BOUND 2127, REFUSE_ATTACK 226, ROUTED_FLEE 2377, SEEK_ENEMY 9911, SHOOT_AND_MOVE 1451, STUCK 2, TARGET_PRIORITY 5472, THREAT_MEMORY 129, TOO_CLOSE 220, UNIT_BROKEN 185

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t617-ctl: 18/30 corridas llegaron al tope de tiempo
- t617-ctl-c: 19/30 corridas llegaron al tope de tiempo
- t617-avz-c: 25/30 corridas llegaron al tope de tiempo
- t617-avz: 20/30 corridas llegaron al tope de tiempo
