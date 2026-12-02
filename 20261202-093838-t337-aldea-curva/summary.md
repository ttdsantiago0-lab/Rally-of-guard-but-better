# Simulación Rally - lote 20261202-093838-t337-aldea-curva

Preset `t337-aldea-curva` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t337-aldea32-s4a4 | 30 | 77 % ± 5 | 23 % ± 5 | 5.4 ± 0.3 | 3.1 ± 0.7 | 133 ± 8 | 415 ± 14 | 136 ± 5 | 12 % ± 1 | 36.1 ± 1.1 | 21.4 ± 0.9 | 0 |
| t337-aldea32-s5a5 | 30 | 92 % ± 3 | 8 % ± 3 | 7.3 ± 0.3 | 0.5 ± 0.2 | 101 ± 7 | 477 ± 10 | 151 ± 6 | 11 % ± 1 | 33.8 ± 0.8 | 23.6 ± 0.9 | 0 |
| t337-aldea32-s6a6 | 30 | 92 % ± 3 | 8 % ± 3 | 9.9 ± 0.3 | 0.7 ± 0.4 | 88 ± 8 | 488 ± 10 | 143 ± 6 | 11 % ± 1 | 32.2 ± 0.5 | 25.2 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t337-aldea32-s4a4 semilla 34000: sprint → draw (5/9 vivos), normal → draw (4/11 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t337-aldea32-s4a4: enemy:scguns.bullet.annihilated=13 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=16
- t337-aldea32-s5a5: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=19
- t337-aldea32-s6a6: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=9 enemy:scguns.bullet.eliminated=13 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=14

## Motivos de decisión (cambios registrados): ENGAGE 2481, LOW_HEALTH_RETREAT 370, NONE 195, OUT_OF_RANGE 1660, SEEK_ENEMY 335, STUCK 288

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
