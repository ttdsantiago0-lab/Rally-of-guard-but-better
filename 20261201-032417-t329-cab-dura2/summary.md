# Simulación Rally - lote 20261201-032417-t329-cab-dura2

Preset `t329-cab-dura2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t329-p112-cab | 30 | 100 % ± 0 | 0 % ± 0 | 4.7 ± 0.2 | 0.0 ± 0.0 | 35 ± 2 | 481 ± 21 | 90 ± 4 | 58 % ± 1 | 38.9 ± 0.8 | 18.0 ± 0.9 | 0 |
| t329-p112-pie | 30 | 47 % ± 9 | 53 % ± 9 | 1.1 ± 0.3 | 13.2 ± 3.4 | 54 ± 3 | 785 ± 25 | 199 ± 9 | 77 % ± 2 | 40.7 ± 0.6 | 17.4 ± 1.5 | 0 |
| t329-p144-cab | 30 | 97 % ± 3 | 3 % ± 3 | 3.2 ± 0.2 | 0.8 ± 0.8 | 61 ± 5 | 737 ± 25 | 130 ± 6 | 63 % ± 1 | 42.9 ± 0.4 | 17.6 ± 1.7 | 0 |
| t329-p144-pie | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 48.3 ± 4.8 | 46 ± 2 | 793 ± 29 | 214 ± 5 | 84 % ± 1 | 38.4 ± 0.3 | 13.1 ± 1.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t329-p112-cab semilla 33100: sprint → blue (5/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 75 de 75 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t329-p112-cab: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=22
- t329-p112-pie: enemy:scguns.bullet.annihilated=51 enemy:scguns.bullet.decimated=44 enemy:scguns.bullet.eliminated=40 enemy:scguns.bullet.executed=32 enemy:scguns.bullet.killed=39
- t329-p144-cab: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=32 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=24 env:inWall=2
- t329-p144-pie: enemy:scguns.bullet.annihilated=43 enemy:scguns.bullet.decimated=53 enemy:scguns.bullet.eliminated=41 enemy:scguns.bullet.executed=54 enemy:scguns.bullet.killed=42

## Motivos de decisión (cambios registrados): ENGAGE 2599, FORMATION_HOLD 72, LOW_HEALTH_RETREAT 218, NONE 145, OUT_OF_RANGE 1936, SEEK_ENEMY 44

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
