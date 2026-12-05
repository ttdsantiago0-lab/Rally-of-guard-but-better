# Simulación Rally - lote 20261205-060239-t404-qr-aldea

Preset `t404-qr-aldea` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t404-e4a4 | 30 | 78 % ± 5 | 22 % ± 5 | 4.9 ± 0.2 | 2.1 ± 0.6 | 134 ± 8 | 430 ± 14 | 137 ± 4 | 13 % ± 1 | 36.3 ± 1.0 | 20.6 ± 1.1 | 0 |
| t404-e4a4-off | 30 | 68 % ± 4 | 32 % ± 4 | 5.0 ± 0.2 | 3.6 ± 0.7 | 148 ± 8 | 413 ± 12 | 136 ± 5 | 12 % ± 1 | 38.3 ± 1.1 | 20.2 ± 1.3 | 0 |
| t404-s4a4 | 30 | 85 % ± 4 | 15 % ± 4 | 5.1 ± 0.3 | 1.8 ± 0.6 | 130 ± 7 | 446 ± 14 | 142 ± 6 | 14 % ± 1 | 35.9 ± 0.8 | 21.5 ± 1.0 | 0 |
| t404-s4a4-off | 30 | 77 % ± 5 | 23 % ± 5 | 5.3 ± 0.3 | 2.2 ± 0.5 | 135 ± 8 | 439 ± 12 | 138 ± 6 | 13 % ± 1 | 36.2 ± 1.0 | 20.9 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t404-e4a4 semilla 42200: sprint → blue (7/0 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t404-e4a4: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=13 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=15
- t404-e4a4-off: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=17
- t404-s4a4: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=12 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=23
- t404-s4a4-off: enemy:scguns.bullet.annihilated=13 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=12

## Motivos de decisión (cambios registrados): ENGAGE 2892, LOW_HEALTH_RETREAT 487, NONE 258, OUT_OF_RANGE 1991, SEEK_ENEMY 325, STUCK 311

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t404-e4a4-off: 19/30 corridas llegaron al tope de tiempo
- t404-e4a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
