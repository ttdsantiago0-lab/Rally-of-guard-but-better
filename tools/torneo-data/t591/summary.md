# Simulación Rally - lote 20261219-034917-t591-gap

Preset `t591-gap` · velocidad `sprint` · 152 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t591-g-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.8 ± 0.4 | 11 ± 0 | 217 ± 5 | 340 ± 1 | 85 % ± 1 | 8.3 ± 0.2 | 8.9 ± 0.2 | 0 |
| t591-g4 | 30 | 37 % ± 9 | 63 % ± 9 | 1.2 ± 0.4 | 3.2 ± 0.5 | 22 ± 1 | 430 ± 5 | 330 ± 6 | 87 % ± 1 | 13.6 ± 0.2 | 8.4 ± 0.2 | 0 |
| t591-g5 | 30 | 77 % ± 8 | 23 % ± 8 | 2.6 ± 0.4 | 0.9 ± 0.4 | 23 ± 1 | 448 ± 5 | 315 ± 6 | 86 % ± 1 | 14.2 ± 0.2 | 8.6 ± 0.3 | 1 |
| t591-g6 | 30 | 77 % ± 8 | 23 % ± 8 | 2.9 ± 0.4 | 1.1 ± 0.4 | 23 ± 1 | 447 ± 4 | 307 ± 6 | 85 % ± 1 | 14.6 ± 0.2 | 9.1 ± 0.3 | 0 |
| t591-g7 | 30 | 83 % ± 7 | 17 % ± 7 | 4.1 ± 0.4 | 0.7 ± 0.3 | 21 ± 0 | 445 ± 3 | 286 ± 8 | 84 % ± 1 | 15.0 ± 0.2 | 9.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t591-g-ref semilla 82800: sprint → red (0/12 vivos), normal → red (0/16 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 82 de 82 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t591-g-ref: enemy:arrow=330 enemy:mob=120
- t591-g4: enemy:arrow=357 enemy:mob=57
- t591-g5: enemy:arrow=317 enemy:mob=55
- t591-g6: enemy:arrow=305 enemy:mob=58
- t591-g7: enemy:arrow=270 enemy:mob=56

## Motivos de decisión (cambios registrados): COUNTERATTACK 129, DEGRADED_BUDGET 6, ENGAGE 11609, FOCUS_FIRE 165, MORALE_SHAKEN 2315, MORALE_WAVERING 521, NONE 39, OUTNUMBERED 26, OUT_OF_RANGE 338, PAIR_BOUND 2027, REFUSE_ATTACK 517, ROUTED_FLEE 192, SEEK_ENEMY 66, SHOOT_AND_MOVE 1039, TARGET_PRIORITY 6172, THREAT_MEMORY 124, TOO_CLOSE 204, UNIT_BROKEN 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t591-g5 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
