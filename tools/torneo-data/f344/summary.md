# Simulación Rally - lote 20261203-142747-t368-culata-cruda

Preset `t368-culata-cruda` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t368-v-base | 30 | 57 % ± 9 | 43 % ± 9 | 2.8 ± 0.5 | 1.4 ± 0.4 | 13 ± 1 | 346 ± 9 | 141 ± 11 | 0 % ± 0 | 8.7 ± 0.3 | 4.1 ± 0.2 | 0 |
| t368-v-own-butt | 30 | 93 % ± 5 | 7 % ± 5 | 4.9 ± 0.4 | 0.2 ± 0.1 | 14 ± 1 | 379 ± 4 | 96 ± 9 | 0 % ± 0 | 8.6 ± 0.2 | 4.5 ± 0.2 | 0 |
| t368-v-buttraw | 30 | 87 % ± 6 | 13 % ± 6 | 4.5 ± 0.4 | 0.4 ± 0.2 | 14 ± 0 | 377 ± 4 | 108 ± 9 | 0 % ± 0 | 8.8 ± 0.3 | 4.2 ± 0.2 | 0 |
| t368-p-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.2 | 0.0 ± 0.0 | 7 ± 0 | 195 ± 0 | 97 ± 5 | 0 % ± 0 | 19.4 ± 0.2 | 5.3 ± 0.2 | 0 |
| t368-p-buttraw | 30 | 93 % ± 5 | 7 % ± 5 | 6.9 ± 0.4 | 0.1 ± 0.1 | 7 ± 1 | 190 ± 3 | 99 ± 6 | 0 % ± 0 | 20.2 ± 0.3 | 5.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t368-v-base semilla 37600: sprint → red (0/5 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 129 de 129 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t368-v-base: enemy:mob=147 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t368-v-own-butt: enemy:mob=85 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=4
- t368-v-buttraw: enemy:mob=98 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=1
- t368-p-base: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=8
- t368-p-buttraw: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=5

## Motivos de decisión (cambios registrados): ENGAGE 1395, LOW_HEALTH_RETREAT 187, NONE 4, SEEK_ENEMY 35, TOO_CLOSE 629

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
