# Simulación Rally - lote 20261219-162040-t603-anillo2

Preset `t603-anillo2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t603-vind80-kite | 30 | 83 % ± 7 | 17 % ± 7 | 3.5 ± 0.4 | 6.0 ± 2.5 | 66 ± 3 | 2036 ± 43 | 150 ± 11 | 90 % ± 1 | 22.7 ± 1.8 | 23.9 ± 2.6 | 0 |
| t603-vind80-ring | 30 | 30 % ± 8 | 70 % ± 8 | 0.7 ± 0.2 | 36.1 ± 4.5 | 67 ± 6 | 1364 ± 91 | 217 ± 5 | 93 % ± 1 | 15.5 ± 0.6 | 18.7 ± 1.7 | 0 |
| t603-vind80-ringStop | 30 | 77 % ± 8 | 23 % ± 8 | 3.3 ± 0.4 | 6.2 ± 2.8 | 68 ± 4 | 1992 ± 53 | 163 ± 11 | 89 % ± 1 | 18.7 ± 0.7 | 20.9 ± 1.5 | 0 |
| t603-pax32-kite | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 36 ± 1 | 860 ± 2 | 19 ± 4 | 57 % ± 1 | 46.1 ± 0.3 | 18.2 ± 1.2 | 0 |
| t603-pax32-ring | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 39 ± 1 | 790 ± 9 | 67 ± 7 | 51 % ± 1 | 45.8 ± 0.7 | 36.7 ± 1.5 | 0 |
| t603-pax32-ringStop | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.1 | 0.0 ± 0.0 | 37 ± 1 | 841 ± 5 | 29 ± 5 | 55 % ± 1 | 46.5 ± 0.4 | 23.1 ± 1.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t603-vind80-kite semilla 83800: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 149 de 149 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t603-vind80-kite: enemy:mob=132 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=1
- t603-vind80-ring: enemy:mob=192 enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=5
- t603-vind80-ringStop: enemy:mob=117 enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=2
- t603-pax32-kite: enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=2
- t603-pax32-ring: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=7
- t603-pax32-ringStop: enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 4547, LOW_HEALTH_RETREAT 195, NONE 522, OUT_OF_RANGE 3802, SEEK_ENEMY 74, TOO_CLOSE 394, UNIT_BROKEN 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
