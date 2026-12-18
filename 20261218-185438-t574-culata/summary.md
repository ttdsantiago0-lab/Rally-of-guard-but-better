# Simulación Rally - lote 20261218-185438-t574-culata

Preset `t574-culata` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t574-v-raw | 30 | 93 % ± 5 | 7 % ± 5 | 5.0 ± 0.3 | 0.3 ± 0.2 | 13 ± 0 | 377 ± 4 | 99 ± 7 | 0 % ± 0 | 8.5 ± 0.3 | 4.2 ± 0.2 | 0 |
| t574-v-off | 30 | 63 % ± 9 | 37 % ± 9 | 2.3 ± 0.4 | 0.9 ± 0.3 | 16 ± 1 | 360 ± 7 | 151 ± 9 | 0 % ± 0 | 8.6 ± 0.3 | 3.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t574-v-raw semilla 81300: sprint → blue (4/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 47 de 47 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t574-v-raw: enemy:mob=89 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t574-v-off: enemy:mob=159 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 590, LOW_HEALTH_RETREAT 47, NONE 4, SEEK_ENEMY 16, TOO_CLOSE 429

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
