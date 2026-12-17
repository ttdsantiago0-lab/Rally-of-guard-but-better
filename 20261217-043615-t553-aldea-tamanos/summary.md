# Simulación Rally - lote 20261217-043615-t553-aldea-tamanos

Preset `t553-aldea-tamanos` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t553-mix-pax24 | 30 | 90 % ± 6 | 10 % ± 6 | 4.2 ± 0.4 | 0.6 ± 0.4 | 59 ± 3 | 417 ± 12 | 188 ± 8 | 57 % ± 1 | 17.0 ± 0.6 | 12.7 ± 0.6 | 0 |
| t553-mix-pax36 | 30 | 60 % ± 9 | 40 % ± 9 | 2.4 ± 0.4 | 3.0 ± 0.9 | 70 ± 3 | 476 ± 18 | 243 ± 8 | 60 % ± 1 | 18.7 ± 0.7 | 13.6 ± 0.8 | 0 |
| t553-mix-pax40 | 30 | 53 % ± 9 | 47 % ± 9 | 2.3 ± 0.4 | 3.0 ± 0.7 | 73 ± 3 | 484 ± 17 | 247 ± 8 | 62 % ± 1 | 17.6 ± 0.6 | 12.4 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t553-mix-pax24 semilla 77300: sprint → blue (5/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 61 de 61 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t553-mix-pax24: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=32 enemy:scguns.bullet.killed=23
- t553-mix-pax36: enemy:scguns.bullet.annihilated=40 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=36 enemy:scguns.bullet.executed=36 enemy:scguns.bullet.killed=35
- t553-mix-pax40: enemy:scguns.bullet.annihilated=38 enemy:scguns.bullet.decimated=34 enemy:scguns.bullet.eliminated=33 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=43

## Motivos de decisión (cambios registrados): ENGAGE 2182, LOW_HEALTH_RETREAT 487, NONE 32, OUT_OF_RANGE 848, SEEK_ENEMY 331, STUCK 80, TOO_CLOSE 524, UNIT_BROKEN 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
