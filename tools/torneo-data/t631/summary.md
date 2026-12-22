# Simulación Rally - lote 20261222-051028-t631-rojo-orden

Preset `t631-rojo-orden` · velocidad `sprint` · 91 corridas · 1 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t631-drv | 30 | 97 % ± 3 | 3 % ± 3 | 12.0 ± 0.5 | 0.3 ± 0.3 | 31 ± 1 | 454 ± 5 | 134 ± 10 | 80 % ± 1 | 32.1 ± 0.5 | 10.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t631-drv semilla 86900: sprint → blue (13/0 vivos), normal → blue (10/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 29 de 29 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t631-drv: enemy:arrow=80 enemy:mob=11

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 1674, FOCUS_FIRE 33, FORMATION_HOLD 1629, INSTRUCTION 2565, MORALE_SHAKEN 620, MORALE_WAVERING 184, NONE 1206, OUT_OF_RANGE 340, PAIR_BOUND 97, REFUSE_ATTACK 173, ROUTED_FLEE 74, SEEK_ENEMY 67, SHOOT_AND_MOVE 71, STUCK 3, TARGET_PRIORITY 319, THREAT_MEMORY 4, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t631-avz - 60 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
