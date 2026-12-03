# Simulación Rally - lote 20261203-140530-t363-arma-propia2

Preset `t363-arma-propia2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t363-v-base | 30 | 67 % ± 9 | 33 % ± 9 | 2.5 ± 0.4 | 1.1 ± 0.3 | 13 ± 1 | 356 ± 7 | 144 ± 8 | 0 % ± 0 | 8.3 ± 0.2 | 3.9 ± 0.2 | 0 |
| t363-v-own | 30 | 63 % ± 9 | 37 % ± 9 | 2.8 ± 0.4 | 1.5 ± 0.4 | 13 ± 1 | 352 ± 9 | 138 ± 10 | 0 % ± 0 | 8.9 ± 0.5 | 4.4 ± 0.3 | 0 |
| t363-v-own-butt | 30 | 90 % ± 6 | 10 % ± 6 | 5.0 ± 0.5 | 0.2 ± 0.1 | 12 ± 0 | 380 ± 3 | 96 ± 9 | 0 % ± 0 | 8.8 ± 0.2 | 4.5 ± 0.2 | 0 |
| t363-p-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.3 ± 0.4 | 7 ± 0 | 166 ± 9 | 191 ± 1 | 0 % ± 0 | 19.6 ± 0.2 | 3.7 ± 0.1 | 0 |
| t363-p-own | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.5 | 7 ± 0 | 121 ± 10 | 190 ± 1 | 0 % ± 0 | 20.2 ± 0.1 | 3.7 ± 0.1 | 0 |
| t363-p-own-butt | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.8 ± 0.6 | 7 ± 0 | 130 ± 13 | 186 ± 1 | 0 % ± 0 | 20.0 ± 0.2 | 3.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t363-v-base semilla 37000: sprint → blue (5/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 66 de 66 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t363-v-base: enemy:mob=155 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=3
- t363-v-own: enemy:mob=147 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t363-v-own-butt: enemy:mob=80 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=3
- t363-p-base: enemy:scguns.bullet.annihilated=41 enemy:scguns.bullet.decimated=45 enemy:scguns.bullet.eliminated=62 enemy:scguns.bullet.executed=50 enemy:scguns.bullet.killed=42
- t363-p-own: enemy:scguns.bullet.annihilated=37 enemy:scguns.bullet.decimated=47 enemy:scguns.bullet.eliminated=55 enemy:scguns.bullet.executed=48 enemy:scguns.bullet.killed=52 other(minecraft:pillager):scguns.bullet.decimated=1
- t363-p-own-butt: enemy:scguns.bullet.annihilated=41 enemy:scguns.bullet.decimated=52 enemy:scguns.bullet.eliminated=41 enemy:scguns.bullet.executed=57 enemy:scguns.bullet.killed=48 other(minecraft:pillager):scguns.bullet.annihilated=1

## Motivos de decisión (cambios registrados): ENGAGE 1592, LOW_HEALTH_RETREAT 226, NONE 9, SEEK_ENEMY 19, TOO_CLOSE 646

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
