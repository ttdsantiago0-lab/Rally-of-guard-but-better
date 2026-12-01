# Simulación Rally - lote 20261201-023837-t326-cab-dura

Preset `t326-cab-dura` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t326-p64-cab | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 25 ± 0 | 376 ± 9 | 52 ± 5 | 58 % ± 1 | 32.8 ± 0.4 | 20.8 ± 0.4 | 0 |
| t326-p64-pie | 30 | 93 % ± 5 | 7 % ± 5 | 3.9 ± 0.3 | 0.6 ± 0.4 | 39 ± 3 | 542 ± 30 | 121 ± 9 | 63 % ± 1 | 39.1 ± 0.8 | 17.0 ± 1.0 | 0 |
| t326-p80-cab | 30 | 100 % ± 0 | 0 % ± 0 | 6.4 ± 0.2 | 0.0 ± 0.0 | 26 ± 1 | 380 ± 8 | 64 ± 4 | 59 % ± 1 | 34.3 ± 0.5 | 20.4 ± 0.6 | 0 |
| t326-p80-pie | 30 | 83 % ± 7 | 17 % ± 7 | 2.8 ± 0.3 | 2.0 ± 1.1 | 49 ± 2 | 668 ± 23 | 148 ± 9 | 66 % ± 1 | 41.8 ± 0.6 | 17.0 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t326-p64-cab semilla 32600: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 113 de 113 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t326-p64-cab: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=6
- t326-p64-pie: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=27 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=20
- t326-p80-cab: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=10
- t326-p80-pie: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=31 enemy:scguns.bullet.eliminated=34 enemy:scguns.bullet.executed=28 enemy:scguns.bullet.killed=34

## Motivos de decisión (cambios registrados): ENGAGE 2086, FORMATION_HOLD 86, LOW_HEALTH_RETREAT 188, NONE 140, OUT_OF_RANGE 1622, SEEK_ENEMY 66

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
