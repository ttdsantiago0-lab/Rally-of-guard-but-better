# Simulación Rally - lote 20261218-185444-t573-aa

Preset `t573-aa` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t573-v-a | 30 | 57 % ± 9 | 43 % ± 9 | 2.6 ± 0.5 | 1.7 ± 0.4 | 12 ± 0 | 339 ± 7 | 142 ± 10 | 0 % ± 0 | 8.3 ± 0.1 | 4.1 ± 0.2 | 0 |
| t573-v-b | 30 | 67 % ± 9 | 33 % ± 9 | 2.5 ± 0.4 | 1.2 ± 0.3 | 13 ± 0 | 355 ± 7 | 147 ± 9 | 0 % ± 0 | 8.5 ± 0.3 | 3.9 ± 0.2 | 0 |
| t573-p-a | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.2 | 0.0 ± 0.0 | 7 ± 0 | 195 ± 0 | 93 ± 4 | 0 % ± 0 | 20.0 ± 0.2 | 5.5 ± 0.1 | 0 |
| t573-p-b | 30 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.2 | 0.0 ± 0.0 | 6 ± 0 | 192 ± 2 | 87 ± 3 | 0 % ± 0 | 19.3 ± 0.2 | 5.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t573-v-a semilla 80800: sprint → red (0/3 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 97 de 97 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t573-v-a: enemy:mob=158 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2
- t573-v-b: enemy:mob=157 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=3
- t573-p-a: enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=3
- t573-p-b: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2

## Motivos de decisión (cambios registrados): ENGAGE 1062, LOW_HEALTH_RETREAT 131, SEEK_ENEMY 14, TOO_CLOSE 430

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t573-v-a: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
