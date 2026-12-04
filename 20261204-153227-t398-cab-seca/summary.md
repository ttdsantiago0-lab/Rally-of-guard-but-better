# Simulación Rally - lote 20261204-153227-t398-cab-seca

Preset `t398-cab-seca` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t398-p32-lleno | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.2 | 0.0 ± 0.0 | 23 ± 0 | 343 ± 8 | 46 ± 5 | 57 % ± 1 | 31.8 ± 0.5 | 21.1 ± 0.3 | 0 |
| t398-p32-seco | 30 | 43 % ± 9 | 57 % ± 9 | 3.0 ± 0.6 | 1.6 ± 0.4 | 39 ± 3 | 217 ± 7 | 158 ± 16 | 71 % ± 1 | 28.6 ± 0.4 | 15.3 ± 0.8 | 0 |
| t398-p32-espada | 30 | 97 % ± 3 | 3 % ± 3 | 6.1 ± 0.3 | 0.1 ± 0.1 | 24 ± 0 | 289 ± 7 | 88 ± 8 | 72 % ± 2 | 17.8 ± 0.3 | 10.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t398-p32-lleno semilla 40400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 72 de 72 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t398-p32-lleno: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=5
- t398-p32-seco: enemy:scguns.bullet.annihilated=27 enemy:scguns.bullet.decimated=28 enemy:scguns.bullet.eliminated=34 enemy:scguns.bullet.executed=38 enemy:scguns.bullet.killed=23
- t398-p32-espada: enemy:scguns.bullet.annihilated=11 enemy:scguns.bullet.decimated=13 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=12

## Motivos de decisión (cambios registrados): ENGAGE 970, FORMATION_HOLD 107, LOW_HEALTH_RETREAT 117, NONE 129, OUT_OF_RANGE 479, SEEK_ENEMY 81, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
