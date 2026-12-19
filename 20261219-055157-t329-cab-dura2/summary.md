# Simulación Rally - lote 20261219-055157-t329-cab-dura2

Preset `t329-cab-dura2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t329-p112-cab | 30 | 97 % ± 3 | 3 % ± 3 | 4.4 ± 0.3 | 0.4 ± 0.4 | 38 ± 2 | 537 ± 27 | 99 ± 5 | 62 % ± 1 | 39.3 ± 0.7 | 17.4 ± 1.0 | 0 |
| t329-p112-pie | 30 | 30 % ± 9 | 70 % ± 9 | 0.7 ± 0.2 | 18.1 ± 3.3 | 53 ± 3 | 778 ± 25 | 201 ± 6 | 77 % ± 1 | 39.8 ± 0.6 | 18.0 ± 1.6 | 0 |
| t329-p144-cab | 30 | 87 % ± 6 | 13 % ± 6 | 3.0 ± 0.3 | 1.5 ± 0.8 | 54 ± 3 | 711 ± 25 | 134 ± 7 | 63 % ± 1 | 41.9 ± 0.6 | 18.2 ± 1.7 | 0 |
| t329-p144-pie | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.1 | 39.1 ± 3.5 | 51 ± 2 | 876 ± 25 | 230 ± 5 | 85 % ± 1 | 38.6 ± 0.4 | 16.1 ± 1.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t329-p112-cab semilla 33600: sprint → blue (7/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 66 de 66 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t329-p112-cab: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=21 env:inWall=1
- t329-p112-pie: enemy:scguns.bullet.annihilated=47 enemy:scguns.bullet.decimated=34 enemy:scguns.bullet.eliminated=43 enemy:scguns.bullet.executed=46 enemy:scguns.bullet.killed=48
- t329-p144-cab: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=36 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=32 enemy:scguns.bullet.killed=33
- t329-p144-pie: enemy:scguns.bullet.annihilated=47 enemy:scguns.bullet.decimated=45 enemy:scguns.bullet.eliminated=51 enemy:scguns.bullet.executed=55 enemy:scguns.bullet.killed=37

## Motivos de decisión (cambios registrados): ENGAGE 2709, FORMATION_HOLD 81, LOW_HEALTH_RETREAT 255, NONE 143, OUT_OF_RANGE 2056, SEEK_ENEMY 44, STUCK 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
