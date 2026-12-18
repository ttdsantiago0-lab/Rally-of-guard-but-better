# Simulación Rally - lote 20261218-200528-t574-culata

Preset `t574-culata` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t574-v-raw | 30 | 87 % ± 6 | 13 % ± 6 | 4.3 ± 0.4 | 0.3 ± 0.2 | 13 ± 1 | 374 ± 3 | 108 ± 9 | 0 % ± 0 | 8.5 ± 0.2 | 4.4 ± 0.2 | 0 |
| t574-v-off | 30 | 93 % ± 5 | 7 % ± 5 | 4.7 ± 0.3 | 0.2 ± 0.2 | 13 ± 0 | 382 ± 3 | 102 ± 7 | 0 % ± 0 | 8.6 ± 0.2 | 4.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t574-v-raw semilla 82150: sprint → blue (3/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 54 de 54 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t574-v-raw: enemy:mob=97 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=7
- t574-v-off: enemy:mob=97 enemy:scguns.bullet.decimated=1

## Motivos de decisión (cambios registrados): ENGAGE 612, LOW_HEALTH_RETREAT 49, SEEK_ENEMY 7, TOO_CLOSE 423

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
