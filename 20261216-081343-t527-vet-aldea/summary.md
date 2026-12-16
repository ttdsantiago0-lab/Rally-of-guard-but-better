# Simulación Rally - lote 20261216-081343-t527-vet-aldea

Preset `t527-vet-aldea` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t527-aldea-r5 | 30 | 85 % ± 4 | 15 % ± 4 | 6.4 ± 0.3 | 1.5 ± 0.5 | 112 ± 9 | 279 ± 11 | 102 ± 7 | 16 % ± 1 | 35.2 ± 1.1 | 24.5 ± 0.8 | 0 |
| t527-aldea-r5o | 30 | 88 % ± 4 | 12 % ± 4 | 6.7 ± 0.2 | 0.7 ± 0.3 | 98 ± 9 | 313 ± 7 | 105 ± 6 | 16 % ± 1 | 32.4 ± 0.7 | 24.0 ± 0.8 | 0 |
| t527-aldea-r5h | 30 | 98 % ± 2 | 2 % ± 2 | 7.2 ± 0.2 | 0.1 ± 0.1 | 78 ± 4 | 339 ± 6 | 87 ± 6 | 19 % ± 1 | 32.2 ± 0.4 | 24.7 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t527-aldea-r5 semilla 71500: sprint → draw (4/6 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t527-aldea-r5: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=10
- t527-aldea-r5o: enemy:scguns.bullet.annihilated=11 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=7
- t527-aldea-r5h: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=5 enemy:scguns.bullet.killed=5

## Motivos de decisión (cambios registrados): COUNTERATTACK 19, ENGAGE 2792, FOCUS_FIRE 62, LOW_HEALTH_RETREAT 400, NONE 205, OUTNUMBERED 386, OUT_OF_RANGE 3301, PAIR_BOUND 7, SEEK_ENEMY 420, SHOOT_AND_MOVE 43, STUCK 129, TARGET_PRIORITY 4615, THREAT_MEMORY 105

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t527-aldea-r5: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
