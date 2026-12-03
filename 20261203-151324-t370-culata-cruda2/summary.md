# Simulación Rally - lote 20261203-151324-t370-culata-cruda2

Preset `t370-culata-cruda2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t370-v-base | 30 | 63 % ± 9 | 37 % ± 9 | 2.4 ± 0.4 | 1.1 ± 0.3 | 13 ± 0 | 356 ± 7 | 150 ± 9 | 0 % ± 0 | 8.1 ± 0.2 | 4.0 ± 0.1 | 0 |
| t370-v-buttraw | 30 | 87 % ± 6 | 13 % ± 6 | 4.4 ± 0.4 | 0.5 ± 0.3 | 13 ± 0 | 377 ± 5 | 106 ± 9 | 0 % ± 0 | 8.3 ± 0.1 | 4.2 ± 0.1 | 0 |
| t370-p-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 195 ± 0 | 91 ± 3 | 0 % ± 0 | 19.8 ± 0.2 | 5.2 ± 0.1 | 0 |
| t370-p-buttraw | 30 | 90 % ± 6 | 10 % ± 6 | 6.6 ± 0.4 | 0.5 ± 0.3 | 7 ± 0 | 183 ± 6 | 98 ± 7 | 0 % ± 0 | 19.5 ± 0.2 | 5.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t370-v-base semilla 37900: sprint → blue (2/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 102 de 102 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t370-v-base: enemy:mob=164 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2
- t370-v-buttraw: enemy:mob=103 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=2
- t370-p-base: enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=3
- t370-p-buttraw: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=10

## Motivos de decisión (cambios registrados): ENGAGE 1059, LOW_HEALTH_RETREAT 117, NONE 3, SEEK_ENEMY 21, TOO_CLOSE 436

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
