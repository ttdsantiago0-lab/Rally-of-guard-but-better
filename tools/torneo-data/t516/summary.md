# Simulación Rally - lote 20261216-060059-t516-mob-prio-duro

Preset `t516-mob-prio-duro` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t516-skel48-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 46 ± 1 | 434 ± 9 | 55 ± 3 | 79 % ± 2 | 17.9 ± 0.4 | 15.7 ± 0.5 | 0 |
| t516-skel48-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 46 ± 1 | 450 ± 10 | 57 ± 3 | 83 % ± 1 | 17.5 ± 0.3 | 15.1 ± 0.5 | 0 |
| t516-skel72-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.1 | 0.0 ± 0.0 | 47 ± 1 | 458 ± 11 | 61 ± 3 | 84 % ± 1 | 17.3 ± 0.4 | 15.2 ± 0.6 | 0 |
| t516-skel72-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 47 ± 1 | 447 ± 8 | 63 ± 3 | 83 % ± 1 | 17.1 ± 0.3 | 15.4 ± 0.6 | 0 |
| t516-creeper44-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 40 ± 1 | 799 ± 26 | 16 ± 4 | 96 % ± 1 | 15.3 ± 0.6 | 15.2 ± 0.7 | 0 |
| t516-creeper44-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 41 ± 1 | 842 ± 25 | 13 ± 3 | 96 % ± 1 | 15.6 ± 0.8 | 14.5 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t516-skel48-base semilla 68700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t516-skel48-base: enemy:arrow=6
- t516-skel48-sinprio: enemy:arrow=5
- t516-skel72-base: enemy:arrow=12
- t516-skel72-sinprio: enemy:arrow=9
- t516-creeper44-base: enemy:explosion.player=10
- t516-creeper44-sinprio: enemy:explosion.player=6

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, COVER_AVAILABLE 27, ENGAGE 3908, FOCUS_FIRE 413, FORMATION_HOLD 122, LOW_HEALTH_RETREAT 452, MORALE_SHAKEN 9, NONE 97, OUTNUMBERED 5322, OUT_OF_RANGE 1309, PAIR_BOUND 678, SEEK_ENEMY 4536, SHOOT_AND_MOVE 554, STUCK 1, TARGET_PRIORITY 2018, THREAT_MEMORY 8, TOO_CLOSE 18

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
