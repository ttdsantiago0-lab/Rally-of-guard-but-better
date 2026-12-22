# Simulación Rally - lote 20261222-053318-t633-avanza

Preset `t633-avanza` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t633-drv | 30 | 95 % ± 4 | 5 % ± 4 | 11.2 ± 0.7 | 0.4 ± 0.3 | 39 ± 5 | 452 ± 4 | 155 ± 12 | 80 % ± 1 | 32.2 ± 0.3 | 9.6 ± 0.4 | 0 |
| t633-avz | 30 | 50 % ± 0 | 50 % ± 0 | 15.0 ± 0.0 | 20.0 ± 0.0 | 180 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 28.0 ± 0.0 | 5.8 ± 0.0 | 0 |
| t633-avz-sc | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 10.3 ± 0.6 | 118 ± 1 | 277 ± 11 | 341 ± 1 | 91 % ± 1 | 40.2 ± 0.1 | 5.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t633-drv semilla 87300: sprint → blue (15/0 vivos), normal → blue (14/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t633-drv: enemy:arrow=97 enemy:mob=17
- t633-avz-sc: enemy:arrow=282 enemy:mob=166

## Motivos de decisión (cambios registrados): COUNTERATTACK 14, ENGAGE 4297, FOCUS_FIRE 31, FORMATION_HOLD 8812, INSTRUCTION 14086, MORALE_SHAKEN 648, MORALE_WAVERING 204, NONE 6, OUT_OF_RANGE 344, PAIR_BOUND 259, REFUSE_ATTACK 195, ROUTED_FLEE 106, SEEK_ENEMY 2728, SHOOT_AND_MOVE 119, TARGET_PRIORITY 1054, THREAT_MEMORY 48, TOO_CLOSE 178, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t633-avz: 30/30 corridas llegaron al tope de tiempo
