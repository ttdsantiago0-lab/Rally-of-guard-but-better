# Simulación Rally - lote 20261226-024107-t664-firme

Preset `t664-firme` · velocidad `sprint` · 153 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t664-avz-sc-enf | 30 | 23 % ± 7 | 77 % ± 7 | 1.8 ± 0.6 | 4.7 ± 0.6 | 126 ± 5 | 412 ± 9 | 316 ± 12 | 83 % ± 1 | 44.8 ± 0.7 | 4.8 ± 0.1 | 0 |
| t664-avz-sc-enf-r8 | 30 | 18 % ± 6 | 82 % ± 6 | 1.1 ± 0.4 | 4.3 ± 0.4 | 133 ± 5 | 421 ± 8 | 334 ± 5 | 84 % ± 1 | 43.7 ± 0.4 | 4.7 ± 0.1 | 0 |
| t664-avz-sc-enf-r10 | 30 | 23 % ± 7 | 77 % ± 7 | 1.6 ± 0.6 | 3.9 ± 0.4 | 125 ± 4 | 437 ± 6 | 326 ± 9 | 82 % ± 1 | 44.6 ± 0.6 | 4.8 ± 0.1 | 0 |
| t664-m80 | 30 | 100 % ± 0 | 0 % ± 0 | 12.6 ± 0.3 | 0.0 ± 0.0 | 30 ± 0 | 458 ± 1 | 119 ± 5 | 80 % ± 1 | 32.4 ± 0.2 | 10.7 ± 0.1 | 2 |
| t664-m80-r8 | 30 | 97 % ± 3 | 3 % ± 3 | 11.7 ± 0.5 | 0.2 ± 0.2 | 33 ± 1 | 456 ± 2 | 140 ± 9 | 79 % ± 1 | 32.8 ± 0.3 | 10.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t664-avz-sc-enf semilla 87300: sprint → red (0/7 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 87 de 87 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t664-avz-sc-enf: enemy:arrow=343 enemy:mob=52
- t664-avz-sc-enf-r8: enemy:arrow=389 enemy:mob=28
- t664-avz-sc-enf-r10: enemy:arrow=364 enemy:mob=37
- t664-m80: enemy:arrow=62 enemy:mob=10
- t664-m80-r8: enemy:arrow=90 enemy:mob=8

## Motivos de decisión (cambios registrados): COUNTERATTACK 34, ENGAGE 11295, FOCUS_FIRE 198, FORMATION_HOLD 11645, INSTRUCTION 18330, MORALE_SHAKEN 2453, MORALE_WAVERING 497, NONE 3, OUT_OF_RANGE 1612, PAIR_BOUND 196, RALLIED 1, REFUSE_ATTACK 545, ROUTED_FLEE 373, SEEK_ENEMY 2017, SHOOT_AND_MOVE 305, TARGET_PRIORITY 1713, THREAT_MEMORY 54, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t664-m80 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
