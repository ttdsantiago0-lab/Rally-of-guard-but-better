# Simulación Rally - lote 20261215-105144-t508-espejo-r5

Preset `t508-espejo-r5` · velocidad `sprint` · 93 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t508-coord | 30 | 63 % ± 9 | 37 % ± 9 | 2.9 ± 0.5 | 1.5 ± 0.5 | 13 ± 0 | 323 ± 3 | 314 ± 3 | 94 % ± 1 | 9.6 ± 0.2 | 10.3 ± 0.3 | 2 |
| t508-coord-r5 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.1 ± 0.2 | 14 ± 0 | 249 ± 5 | 339 ± 1 | 84 % ± 1 | 9.4 ± 0.2 | 9.1 ± 0.3 | 0 |
| t508-r5r5 | 30 | 100 % ± 0 | 0 % ± 0 | 6.3 ± 0.2 | 0.0 ± 0.0 | 16 ± 0 | 344 ± 1 | 247 ± 4 | 77 % ± 1 | 15.6 ± 0.3 | 9.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t508-coord semilla 63700: sprint → blue (3/0 vivos), normal → red (0/9 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 49 de 49 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t508-coord: enemy:arrow=220 enemy:mob=142
- t508-coord-r5: enemy:arrow=433 enemy:mob=17
- t508-r5r5: enemy:arrow=219 enemy:mob=43

## Motivos de decisión (cambios registrados): COUNTERATTACK 55, DEGRADED_BUDGET 6, ENGAGE 5845, FOCUS_FIRE 68, MORALE_SHAKEN 1520, MORALE_WAVERING 141, NONE 5, OUTNUMBERED 29, OUT_OF_RANGE 157, PAIR_BOUND 804, REFUSE_ATTACK 101, ROUTED_FLEE 19, SEEK_ENEMY 15, SHOOT_AND_MOVE 422, TARGET_PRIORITY 2687, THREAT_MEMORY 101, TOO_CLOSE 18

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t508-coord - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t508-coord: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
