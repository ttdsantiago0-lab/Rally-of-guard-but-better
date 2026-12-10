# Simulación Rally - lote 20261210-055151-t489-cab-grupo-2

Preset `t489-cab-grupo-2` · velocidad `sprint` · 92 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t489-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.2 | 0.0 ± 0.0 | 36 ± 2 | 499 ± 23 | 100 ± 4 | 59 % ± 1 | 39.1 ± 0.6 | 17.3 ± 0.7 | 1 |
| t489-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 45 ± 3 | 515 ± 27 | 110 ± 4 | 59 % ± 1 | 41.4 ± 0.6 | 16.3 ± 1.6 | 0 |
| t489-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.2 | 0.0 ± 0.0 | 38 ± 2 | 452 ± 25 | 102 ± 5 | 58 % ± 1 | 39.3 ± 0.6 | 16.2 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t489-full semilla 59800: sprint → blue (1/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t489-full: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=23
- t489-indiv: enemy:scguns.bullet.annihilated=36 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=22
- t489-nofire: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=26

## Motivos de decisión (cambios registrados): ENGAGE 1495, FORMATION_HOLD 106, LOW_HEALTH_RETREAT 149, NONE 113, OUT_OF_RANGE 1164, SEEK_ENEMY 43, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t489-full - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
