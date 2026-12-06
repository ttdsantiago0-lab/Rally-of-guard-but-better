# Simulación Rally - lote 20261205-092722-t422-cab-seca48

Preset `t422-cab-seca48` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t422-p48-lleno | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.2 | 0.0 ± 0.0 | 24 ± 0 | 381 ± 7 | 51 ± 4 | 59 % ± 1 | 31.6 ± 0.3 | 21.2 ± 0.2 | 0 |
| t422-p48-seco | 30 | 20 % ± 7 | 80 % ± 7 | 1.4 ± 0.5 | 2.2 ± 0.4 | 46 ± 3 | 218 ± 7 | 202 ± 14 | 78 % ± 1 | 29.1 ± 0.5 | 13.8 ± 0.6 | 0 |
| t422-p48-espada | 30 | 87 % ± 6 | 13 % ± 6 | 5.0 ± 0.5 | 0.3 ± 0.2 | 27 ± 1 | 314 ± 6 | 112 ± 12 | 78 % ± 1 | 16.7 ± 0.3 | 9.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t422-p48-lleno semilla 45200: sprint → blue (4/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 62 de 62 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t422-p48-lleno: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=5
- t422-p48-seco: enemy:scguns.bullet.annihilated=40 enemy:scguns.bullet.decimated=39 enemy:scguns.bullet.eliminated=36 enemy:scguns.bullet.executed=44 enemy:scguns.bullet.killed=40
- t422-p48-espada: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=19

## Motivos de decisión (cambios registrados): ENGAGE 997, FORMATION_HOLD 120, LOW_HEALTH_RETREAT 135, NONE 127, OUT_OF_RANGE 505, SEEK_ENEMY 94

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
