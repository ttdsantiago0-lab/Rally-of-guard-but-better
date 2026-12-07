# Simulación Rally - lote 20261207-070611-t471-cab-techo62

Preset `t471-cab-techo62` · velocidad `sprint` · 108 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t471-e4a4-176 | 30 | 72 % ± 8 | 28 % ± 8 | 2.3 ± 0.3 | 8.6 ± 2.8 | 60 ± 5 | 818 ± 25 | 158 ± 8 | 69 % ± 2 | 41.3 ± 0.5 | 20.4 ± 1.8 | 9 |
| t471-e6a2-176 | 29 | 79 % ± 8 | 21 % ± 8 | 1.9 ± 0.3 | 1.1 ± 0.5 | 46 ± 2 | 411 ± 16 | 165 ± 5 | 65 % ± 2 | 30.3 ± 0.8 | 15.8 ± 1.1 | 5 |
| t471-e6a2-208 | 29 | 52 % ± 9 | 48 % ± 9 | 0.9 ± 0.2 | 6.7 ± 1.6 | 54 ± 2 | 451 ± 19 | 187 ± 5 | 68 % ± 2 | 32.6 ± 0.7 | 13.5 ± 1.2 | 5 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t471-e4a4-176 semilla 55100: sprint → draw (1/43 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t471-e4a4-176: enemy:scguns.bullet.annihilated=33 enemy:scguns.bullet.decimated=31 enemy:scguns.bullet.eliminated=46 enemy:scguns.bullet.executed=32 enemy:scguns.bullet.killed=26 env:inWall=2
- t471-e6a2-176: enemy:scguns.bullet.annihilated=40 enemy:scguns.bullet.decimated=39 enemy:scguns.bullet.eliminated=40 enemy:scguns.bullet.executed=29 enemy:scguns.bullet.killed=28
- t471-e6a2-208: enemy:scguns.bullet.annihilated=39 enemy:scguns.bullet.decimated=36 enemy:scguns.bullet.eliminated=39 enemy:scguns.bullet.executed=45 enemy:scguns.bullet.killed=45 env:inWall=2

## Motivos de decisión (cambios registrados): ENGAGE 1920, FORMATION_HOLD 184, LOW_HEALTH_RETREAT 257, NONE 76, OUT_OF_RANGE 1216, SEEK_ENEMY 54, STUCK 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t471-e4a4-176 - 9 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t471-e6a2-208 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t471-e6a2-176 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
