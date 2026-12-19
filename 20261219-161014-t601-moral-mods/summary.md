# Simulación Rally - lote 20261219-161014-t601-moral-mods

Preset `t601-moral-mods` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t601-pax48-off | 30 | 93 % ± 5 | 7 % ± 5 | 4.9 ± 0.4 | 0.6 ± 0.5 | 45 ± 1 | 1237 ± 13 | 113 ± 11 | 69 % ± 1 | 44.5 ± 0.5 | 21.4 ± 1.7 | 0 |
| t601-pax48-m50 | 30 | 97 % ± 3 | 3 % ± 3 | 4.7 ± 0.3 | 0.5 ± 0.5 | 48 ± 1 | 1232 ± 14 | 120 ± 10 | 69 % ± 1 | 45.5 ± 0.6 | 19.9 ± 1.6 | 0 |
| t601-pax48-m75 | 30 | 77 % ± 8 | 23 % ± 8 | 4.4 ± 0.5 | 4.1 ± 1.6 | 45 ± 2 | 1175 ± 34 | 130 ± 12 | 70 % ± 1 | 44.4 ± 0.7 | 20.2 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t601-pax48-off semilla 83600: sprint → blue (5/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 80 de 80 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t601-pax48-off: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=20
- t601-pax48-m50: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=19
- t601-pax48-m75: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=17

## Motivos de decisión (cambios registrados): ENGAGE 3939, LOW_HEALTH_RETREAT 171, MORALE_SHAKEN 160, MORALE_WAVERING 27, NONE 337, OUT_OF_RANGE 3754, REFUSE_ATTACK 6, ROUTED_FLEE 36, SEEK_ENEMY 5

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
