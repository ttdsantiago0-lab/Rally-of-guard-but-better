# Simulación Rally - lote 20261215-103845-t507-espejo

Preset `t507-espejo` · velocidad `sprint` · 97 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t507-sin | 30 | 47 % ± 9 | 53 % ± 9 | 2.6 ± 0.6 | 2.5 ± 0.5 | 17 ± 2 | 317 ± 3 | 318 ± 4 | 94 % ± 1 | 9.6 ± 0.2 | 9.2 ± 0.4 | 3 |
| t507-coord | 30 | 53 % ± 9 | 47 % ± 9 | 3.3 ± 0.6 | 2.3 ± 0.6 | 12 ± 0 | 317 ± 3 | 313 ± 4 | 93 % ± 1 | 9.7 ± 0.3 | 9.9 ± 0.3 | 3 |
| t507-coord-r5 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.5 ± 0.2 | 13 ± 0 | 243 ± 4 | 338 ± 1 | 84 % ± 1 | 9.2 ± 0.2 | 9.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t507-sin semilla 63500: sprint → red (0/3 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 30 de 30 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t507-sin: enemy:arrow=229 enemy:mob=144
- t507-coord: enemy:arrow=216 enemy:mob=136
- t507-coord-r5: enemy:arrow=427 enemy:mob=23

## Motivos de decisión (cambios registrados): COUNTERATTACK 17, DEGRADED_BUDGET 7, ENGAGE 5756, MORALE_SHAKEN 2523, MORALE_WAVERING 295, NONE 10, OUTNUMBERED 11, PAIR_BOUND 165, REFUSE_ATTACK 248, ROUTED_FLEE 74, SEEK_ENEMY 21, SHOOT_AND_MOVE 54, TARGET_PRIORITY 901, THREAT_MEMORY 36

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t507-coord - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t507-sin - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t507-sin: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
