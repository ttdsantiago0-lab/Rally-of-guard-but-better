# Simulación Rally - lote 20261223-033557-t652-vida

Preset `t652-vida` · velocidad `sprint` · 17 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t652-def | 8 | 38 % ± 13 | 63 % ± 13 | 7.3 ± 2.2 | 3.6 ± 1.4 | 103 ± 29 | 393 ± 31 | 229 ± 36 | 80 % ± 2 | 39.1 ± 6.5 | 4.9 ± 0.2 | 0 |
| t652-off | 8 | 25 % ± 9 | 75 % ± 9 | 4.6 ± 1.8 | 9.3 ± 0.5 | 100 ± 30 | 277 ± 12 | 279 ± 30 | 85 % ± 2 | 17.1 ± 1.2 | 4.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t652-def semilla 90750: sprint → draw (9/1 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 9 de 9 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t652-def: enemy:arrow=51 enemy:mob=11
- t652-off: enemy:arrow=68 enemy:mob=15

## Motivos de decisión (cambios registrados): COUNTERATTACK 4, ENGAGE 1000, FOCUS_FIRE 121, FORMATION_HOLD 107, INSTRUCTION 255, MORALE_SHAKEN 231, MORALE_WAVERING 15, NONE 10, OUT_OF_RANGE 206, PAIR_BOUND 103, REFUSE_ATTACK 13, ROUTED_FLEE 119, SEEK_ENEMY 25, SHOOT_AND_MOVE 95, TARGET_PRIORITY 315, THREAT_MEMORY 11, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t652-def: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
