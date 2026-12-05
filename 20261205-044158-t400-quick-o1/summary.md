# Simulación Rally - lote 20261205-044158-t400-quick-o1

Preset `t400-quick-o1` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t400-o1-pax48 | 30 | 97 % ± 3 | 3 % ± 3 | 5.2 ± 0.3 | 0.1 ± 0.1 | 47 ± 1 | 1244 ± 11 | 118 ± 9 | 70 % ± 1 | 44.7 ± 0.6 | 18.9 ± 1.8 | 0 |
| t400-o1-pax48-q | 30 | 97 % ± 3 | 3 % ± 3 | 4.5 ± 0.4 | 0.3 ± 0.3 | 48 ± 1 | 1232 ± 12 | 125 ± 10 | 69 % ± 1 | 45.1 ± 0.7 | 22.8 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t400-o1-pax48 semilla 40600: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t400-o1-pax48: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=16
- t400-o1-pax48-q: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=28 enemy:scguns.bullet.killed=23

## Motivos de decisión (cambios registrados): ENGAGE 2626, LOW_HEALTH_RETREAT 93, NONE 227, OUT_OF_RANGE 2519, SEEK_ENEMY 8

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
