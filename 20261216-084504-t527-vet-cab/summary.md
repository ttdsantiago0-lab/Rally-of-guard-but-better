# Simulación Rally - lote 20261216-084504-t527-vet-cab

Preset `t527-vet-cab` · velocidad `sprint` · 94 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t527-cab-r5 | 30 | 97 % ± 3 | 3 % ± 3 | 3.5 ± 0.2 | 0.3 ± 0.3 | 48 ± 2 | 517 ± 24 | 126 ± 6 | 63 % ± 1 | 43.7 ± 0.4 | 18.6 ± 1.3 | 2 |
| t527-cab-r5o | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.2 | 0.0 ± 0.0 | 44 ± 3 | 552 ± 25 | 109 ± 6 | 63 % ± 1 | 41.1 ± 0.8 | 19.2 ± 1.5 | 1 |
| t527-cab-r5h | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.2 | 0.0 ± 0.0 | 38 ± 2 | 519 ± 20 | 99 ± 5 | 63 % ± 1 | 39.8 ± 0.6 | 16.7 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t527-cab-r5 semilla 72700: sprint → draw (1/10 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t527-cab-r5: enemy:scguns.bullet.annihilated=28 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=35 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=30 env:inWall=1
- t527-cab-r5o: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=25
- t527-cab-r5h: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=33 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=21

## Motivos de decisión (cambios registrados): COVER_AVAILABLE 11, ENGAGE 1113, FOCUS_FIRE 118, FORMATION_HOLD 125, LOW_HEALTH_RETREAT 249, NONE 102, OUTNUMBERED 377, OUT_OF_RANGE 1434, PAIR_BOUND 3, SEEK_ENEMY 246, SHOOT_AND_MOVE 70, TARGET_PRIORITY 1593

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t527-cab-r5 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t527-cab-r5o - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
