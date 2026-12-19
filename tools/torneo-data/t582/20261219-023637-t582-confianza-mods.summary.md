# Simulación Rally - lote 20261219-023637-t582-confianza-mods

Preset `t582-confianza-mods` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t582-pax48 | 30 | 93 % ± 5 | 7 % ± 5 | 4.6 ± 0.4 | 0.4 ± 0.3 | 48 ± 2 | 1239 ± 10 | 126 ± 10 | 71 % ± 1 | 44.9 ± 0.6 | 23.3 ± 1.7 | 0 |
| t582-ignis | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.3 | 0.0 ± 0.0 | 83 ± 1 | 494 ± 2 | 123 ± 9 | 90 % ± 0 | 18.4 ± 0.1 | 14.8 ± 0.2 | 0 |
| t582-v12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 10 ± 0 | 303 ± 4 | 88 ± 4 | 88 % ± 1 | 13.1 ± 0.8 | 9.1 ± 0.5 | 0 |
| t582-tremor | 30 | 100 % ± 0 | 0 % ± 0 | 13.7 ± 0.2 | 0.0 ± 0.0 | 59 ± 2 | 733 ± 19 | 128 ± 6 | 0 % ± 0 | 32.8 ± 0.7 | 27.0 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t582-pax48 semilla 82400: sprint → blue (5/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 118 de 118 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t582-pax48: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=18
- t582-ignis: enemy:cataclysm.flame_strike=32 enemy:mob=11 env:fall=1
- t582-v12: enemy:mob=87 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t582-tremor: enemy:mob=16 enemy:tremorzilla_beam=52 env:radiation=1

## Motivos de decisión (cambios registrados): ENGAGE 2782, LOW_HEALTH_RETREAT 474, NONE 812, OUT_OF_RANGE 1323, SEEK_ENEMY 810, STUCK 15, TOO_CLOSE 93

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
