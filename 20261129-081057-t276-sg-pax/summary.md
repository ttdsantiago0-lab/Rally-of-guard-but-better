# Simulación Rally - lote 20261129-081057-t276-sg-pax

Preset `t276-sg-pax` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t276-a4p16-on | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 8.9 ± 0.7 | 31 ± 1 | 199 ± 10 | 95 ± 2 | 32 % ± 1 | 40.0 ± 0.2 | 9.5 ± 0.8 | 0 |
| t276-a4p16-off | 30 | 63 % ± 9 | 37 % ± 9 | 1.3 ± 0.2 | 2.3 ± 0.6 | 31 ± 1 | 371 ± 9 | 72 ± 5 | 62 % ± 1 | 41.1 ± 0.3 | 9.3 ± 0.9 | 0 |
| t276-a4p8-on | 30 | 87 % ± 6 | 13 % ± 6 | 2.1 ± 0.2 | 0.6 ± 0.3 | 33 ± 1 | 202 ± 6 | 56 ± 5 | 29 % ± 1 | 41.8 ± 0.3 | 12.3 ± 1.1 | 0 |
| t276-a4p8-off | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 20 ± 0 | 216 ± 1 | 7 ± 2 | 54 % ± 1 | 44.1 ± 0.3 | 7.3 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t276-a4p16-on semilla 27600: sprint → red (0/6 vivos), normal → red (0/13 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 76 de 76 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t276-a4p16-on: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=26
- t276-a4p16-off: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=14
- t276-a4p8-on: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=12 enemy:scguns.bullet.eliminated=11 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=8
- t276-a4p8-off: enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1

## Motivos de decisión (cambios registrados): ENGAGE 1658, LOW_HEALTH_RETREAT 136, NONE 52, OUT_OF_RANGE 1326, SEEK_ENEMY 5

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
