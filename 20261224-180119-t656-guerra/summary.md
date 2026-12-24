# Simulación Rally - lote 20261224-180119-t656-guerra

Preset `t656-guerra` · velocidad `sprint` · 152 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t656-avz-sc-enf | 30 | 25 % ± 7 | 75 % ± 7 | 1.8 ± 0.5 | 4.2 ± 0.4 | 129 ± 5 | 422 ± 7 | 321 ± 10 | 84 % ± 1 | 43.8 ± 0.6 | 4.8 ± 0.1 | 0 |
| t656-avz-sc-w | 30 | 5 % ± 4 | 95 % ± 4 | 0.2 ± 0.2 | 6.4 ± 0.5 | 83 ± 3 | 371 ± 10 | 345 ± 4 | 80 % ± 1 | 54.3 ± 0.2 | 6.0 ± 0.1 | 0 |
| t656-avz-sc-enf-w | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.1 ± 0.4 | 81 ± 1 | 369 ± 7 | 347 ± 1 | 80 % ± 1 | 54.4 ± 0.2 | 6.0 ± 0.1 | 0 |
| t656-m80 | 30 | 100 % ± 0 | 0 % ± 0 | 12.0 ± 0.4 | 0.0 ± 0.0 | 33 ± 1 | 457 ± 1 | 135 ± 8 | 80 % ± 1 | 32.8 ± 0.3 | 10.0 ± 0.3 | 1 |
| t656-m80-w | 30 | 93 % ± 5 | 7 % ± 5 | 11.2 ± 0.6 | 0.3 ± 0.2 | 35 ± 3 | 450 ± 4 | 151 ± 12 | 80 % ± 1 | 32.8 ± 0.4 | 10.0 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t656-avz-sc-enf semilla 87300: sprint → draw (3/5 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 70 de 70 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t656-avz-sc-enf: enemy:arrow=372 enemy:mob=25
- t656-avz-sc-w: enemy:arrow=421 enemy:mob=22
- t656-avz-sc-enf-w: enemy:arrow=429 enemy:mob=21
- t656-m80: enemy:arrow=81 enemy:mob=9
- t656-m80-w: enemy:arrow=105 enemy:mob=10

## Motivos de decisión (cambios registrados): COUNTERATTACK 5, ENGAGE 9937, FOCUS_FIRE 190, FORMATION_HOLD 11293, INSTRUCTION 15948, MORALE_SHAKEN 2170, MORALE_WAVERING 465, NONE 4, OUT_OF_RANGE 1527, PAIR_BOUND 204, REFUSE_ATTACK 486, ROUTED_FLEE 284, SEEK_ENEMY 1300, SHOOT_AND_MOVE 365, STUCK 1, TARGET_PRIORITY 972, THREAT_MEMORY 18, UNIT_BROKEN 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t656-m80 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t656-avz-sc-enf: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
