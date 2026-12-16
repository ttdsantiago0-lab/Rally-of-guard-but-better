# Simulación Rally - lote 20261216-081354-t527-vet-cab

Preset `t527-vet-cab` · velocidad `sprint` · 92 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t527-cab-r5 | 30 | 93 % ± 5 | 7 % ± 5 | 3.4 ± 0.3 | 0.6 ± 0.6 | 50 ± 3 | 566 ± 37 | 132 ± 8 | 66 % ± 1 | 42.6 ± 0.7 | 18.3 ± 1.1 | 1 |
| t527-cab-r5o | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.2 | 0.0 ± 0.0 | 40 ± 2 | 554 ± 27 | 102 ± 5 | 64 % ± 1 | 40.1 ± 0.7 | 17.7 ± 1.1 | 0 |
| t527-cab-r5h | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.2 | 0.0 ± 0.0 | 38 ± 2 | 508 ± 23 | 98 ± 4 | 60 % ± 1 | 39.4 ± 0.6 | 18.9 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t527-cab-r5 semilla 71500: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t527-cab-r5: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=31 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=31 enemy:scguns.bullet.killed=20
- t527-cab-r5o: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=28
- t527-cab-r5h: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=26 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=25

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, COVER_AVAILABLE 12, ENGAGE 1160, FOCUS_FIRE 84, FORMATION_HOLD 111, LOW_HEALTH_RETREAT 248, NONE 129, OUTNUMBERED 311, OUT_OF_RANGE 1537, PAIR_BOUND 5, SEEK_ENEMY 186, SHOOT_AND_MOVE 62, STUCK 7, TARGET_PRIORITY 1749

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t527-cab-r5 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
