# Simulación Rally - lote 20261220-164444-t613-rout

Preset `t613-rout` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t613-ctl | 30 | 20 % ± 5 | 80 % ± 5 | 3.5 ± 0.9 | 8.1 ± 0.4 | 85 ± 14 | 291 ± 8 | 290 ± 15 | 85 % ± 1 | 20.6 ± 0.8 | 4.6 ± 0.1 | 0 |
| t613-sim | 30 | 52 % ± 8 | 48 % ± 8 | 6.1 ± 1.0 | 3.6 ± 0.8 | 64 ± 11 | 388 ± 15 | 251 ± 16 | 80 % ± 1 | 33.0 ± 2.8 | 4.8 ± 0.1 | 0 |
| t613-game | 30 | 42 % ± 9 | 58 % ± 9 | 5.0 ± 1.0 | 4.6 ± 0.8 | 45 ± 9 | 371 ± 15 | 263 ± 17 | 80 % ± 1 | 27.7 ± 2.4 | 4.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t613-ctl semilla 84700: sprint → draw (12/10 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 44 de 44 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t613-ctl: enemy:arrow=279 enemy:mob=65
- t613-sim: enemy:arrow=209 enemy:mob=59
- t613-game: enemy:arrow=243 enemy:mob=57

## Motivos de decisión (cambios registrados): COUNTERATTACK 17, DEGRADED_BUDGET 2, ENGAGE 5517, FOCUS_FIRE 601, FORMATION_HOLD 486, INSTRUCTION 1365, MORALE_SHAKEN 1347, MORALE_WAVERING 99, NONE 57, OUT_OF_RANGE 1133, PAIR_BOUND 617, REFUSE_ATTACK 88, ROUTED_FLEE 572, SEEK_ENEMY 153, SHOOT_AND_MOVE 443, TARGET_PRIORITY 1793, THREAT_MEMORY 80, TOO_CLOSE 44

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t613-ctl: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
