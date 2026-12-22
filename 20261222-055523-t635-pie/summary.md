# Simulación Rally - lote 20261222-055523-t635-pie

Preset `t635-pie` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t635-avz-sc | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.5 | 119 ± 0 | 282 ± 11 | 340 ± 1 | 90 % ± 1 | 40.2 ± 0.1 | 5.8 ± 0.0 | 0 |
| t635-avz-sc-en | 30 | 10 % ± 4 | 90 % ± 4 | 1.0 ± 0.4 | 6.4 ± 0.5 | 123 ± 4 | 378 ± 9 | 333 ± 9 | 82 % ± 1 | 44.5 ± 0.5 | 4.9 ± 0.1 | 0 |
| t635-avz-sc-enf | 30 | 15 % ± 5 | 85 % ± 5 | 1.2 ± 0.5 | 5.2 ± 0.4 | 131 ± 5 | 410 ± 5 | 328 ± 10 | 82 % ± 1 | 44.0 ± 0.6 | 4.7 ± 0.1 | 0 |
| t635-avz-enf | 30 | 60 % ± 4 | 40 % ± 4 | 8.4 ± 0.2 | 4.9 ± 0.6 | 160 ± 7 | 402 ± 9 | 160 ± 2 | 82 % ± 1 | 38.2 ± 1.4 | 4.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t635-avz-sc semilla 87300: sprint → red (0/9 vivos), normal → red (0/13 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 43 de 43 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t635-avz-sc: enemy:arrow=283 enemy:mob=167
- t635-avz-sc-en: enemy:arrow=377 enemy:mob=44
- t635-avz-sc-enf: enemy:arrow=370 enemy:mob=43
- t635-avz-enf: enemy:arrow=174 enemy:mob=24

## Motivos de decisión (cambios registrados): COUNTERATTACK 19, ENGAGE 10179, FOCUS_FIRE 122, FORMATION_HOLD 15285, INSTRUCTION 24938, MORALE_SHAKEN 1070, MORALE_WAVERING 89, OUT_OF_RANGE 867, PAIR_BOUND 153, RALLIED 4, REFUSE_ATTACK 83, ROUTED_FLEE 40, SEEK_ENEMY 3290, SHOOT_AND_MOVE 232, STUCK 3, TARGET_PRIORITY 1455, THREAT_MEMORY 64, TOO_CLOSE 177, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t635-avz-enf: 24/30 corridas llegaron al tope de tiempo
