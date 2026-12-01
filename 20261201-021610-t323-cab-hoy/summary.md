# Simulación Rally - lote 20261201-021610-t323-cab-hoy

Preset `t323-cab-hoy` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t323-p32-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.2 | 0.0 ± 0.0 | 23 ± 0 | 326 ± 7 | 47 ± 4 | 54 % ± 1 | 31.4 ± 0.4 | 21.3 ± 0.3 | 0 |
| t323-p32-nosync | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.2 | 0.0 ± 0.0 | 23 ± 0 | 338 ± 7 | 51 ± 3 | 55 % ± 1 | 31.8 ± 0.3 | 21.7 ± 0.2 | 0 |
| t323-p48-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 6.7 ± 0.2 | 0.0 ± 0.0 | 25 ± 1 | 360 ± 8 | 50 ± 5 | 55 % ± 1 | 32.7 ± 0.5 | 21.3 ± 0.3 | 0 |
| t323-p48-nosync | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.2 | 0.0 ± 0.0 | 24 ± 0 | 364 ± 6 | 51 ± 3 | 58 % ± 1 | 32.4 ± 0.4 | 21.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t323-p32-hoy semilla 32300: sprint → blue (7/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t323-p32-hoy: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=7
- t323-p32-nosync: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=10
- t323-p48-hoy: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=11
- t323-p48-nosync: enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=11

## Motivos de decisión (cambios registrados): ENGAGE 1234, FORMATION_HOLD 153, LOW_HEALTH_RETREAT 101, NONE 37, OUT_OF_RANGE 815, SEEK_ENEMY 97

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
