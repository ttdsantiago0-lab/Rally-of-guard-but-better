# Simulación Rally - lote 20261202-110805-t344-cab-reves

Preset `t344-cab-reves` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t344-v32-cab | 30 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.1 | 0.0 ± 0.0 | 39 ± 1 | 828 ± 8 | 132 ± 4 | 84 % ± 1 | 18.7 ± 0.7 | 15.4 ± 0.9 | 0 |
| t344-v32-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 0.0 ± 0.0 | 34 ± 1 | 837 ± 8 | 109 ± 2 | 85 % ± 1 | 14.5 ± 0.8 | 13.3 ± 0.8 | 0 |
| t344-v32-escmont | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 1 | 829 ± 8 | 111 ± 1 | 84 % ± 1 | 15.1 ± 0.5 | 14.4 ± 0.6 | 0 |
| t344-v48-cab | 30 | 83 % ± 7 | 17 % ± 7 | 1.8 ± 0.2 | 2.5 ± 1.3 | 70 ± 3 | 1195 ± 23 | 185 ± 5 | 89 % ± 1 | 17.9 ± 1.0 | 15.0 ± 2.0 | 0 |
| t344-v48-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.3 ± 0.1 | 0.0 ± 0.0 | 54 ± 2 | 1229 ± 11 | 131 ± 4 | 87 % ± 1 | 18.9 ± 1.0 | 23.2 ± 1.5 | 0 |
| t344-v48-escmont | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.2 | 0.0 ± 0.0 | 60 ± 2 | 1224 ± 12 | 130 ± 4 | 81 % ± 1 | 22.6 ± 1.5 | 23.0 ± 1.4 | 0 |
| t344-p48-cab | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.2 | 0.0 ± 0.0 | 24 ± 0 | 366 ± 8 | 48 ± 5 | 59 % ± 1 | 33.0 ± 0.5 | 21.0 ± 0.4 | 0 |
| t344-p48-pie | 30 | 100 % ± 0 | 0 % ± 0 | 4.2 ± 0.3 | 0.0 ± 0.0 | 35 ± 2 | 508 ± 19 | 106 ± 5 | 63 % ± 1 | 39.2 ± 0.6 | 14.7 ± 0.8 | 0 |
| t344-p48-escmont | 30 | 100 % ± 0 | 0 % ± 0 | 6.6 ± 0.2 | 0.0 ± 0.0 | 23 ± 0 | 354 ± 8 | 50 ± 4 | 60 % ± 1 | 32.9 ± 0.4 | 19.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t344-v32-cab semilla 34700: sprint → blue (2/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 265 de 265 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t344-v32-cab: enemy:mob=135
- t344-v32-pie: enemy:mob=117 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t344-v32-escmont: enemy:mob=121
- t344-v48-cab: enemy:mob=186 enemy:scguns.bullet.killed=1
- t344-v48-pie: enemy:mob=132 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=1
- t344-v48-escmont: enemy:mob=139 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t344-p48-cab: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=4
- t344-p48-pie: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=23
- t344-p48-escmont: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=14

## Motivos de decisión (cambios registrados): ENGAGE 3350, FORMATION_HOLD 210, LOW_HEALTH_RETREAT 177, NONE 108, OUT_OF_RANGE 1755, SEEK_ENEMY 125, TOO_CLOSE 222

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
