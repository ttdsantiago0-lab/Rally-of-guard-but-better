# Simulación Rally - lote 20261207-053450-t465-cab-comp144b

Preset `t465-cab-comp144b` · velocidad `sprint` · 92 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t465-e4a4 | 30 | 80 % ± 7 | 20 % ± 7 | 2.7 ± 0.3 | 4.2 ± 2.1 | 57 ± 3 | 746 ± 28 | 145 ± 9 | 65 % ± 2 | 41.8 ± 0.4 | 20.3 ± 1.5 | 0 |
| t465-e6a2 | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.3 | 0.0 ± 0.0 | 38 ± 1 | 358 ± 9 | 141 ± 4 | 62 % ± 1 | 27.1 ± 0.8 | 17.7 ± 0.8 | 0 |
| t465-e8 | 30 | 27 % ± 8 | 73 % ± 8 | 1.1 ± 0.4 | 7.1 ± 1.2 | 31 ± 1 | 109 ± 11 | 195 ± 6 | 0 % ± 0 | 10.2 ± 0.2 | 5.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t465-e4a4 semilla 54300: sprint → red (0/42 vivos), normal → draw (1/12 vivos)
- t465-e4a4 semilla 62077: sprint → ? (0/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 62 de 62 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t465-e4a4: enemy:scguns.bullet.annihilated=26 enemy:scguns.bullet.decimated=40 enemy:scguns.bullet.eliminated=31 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=38 env:inWall=1
- t465-e6a2: enemy:scguns.bullet.annihilated=27 enemy:scguns.bullet.decimated=38 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=31 enemy:scguns.bullet.killed=29
- t465-e8: enemy:scguns.bullet.annihilated=45 enemy:scguns.bullet.decimated=39 enemy:scguns.bullet.eliminated=42 enemy:scguns.bullet.executed=44 enemy:scguns.bullet.killed=38

## Motivos de decisión (cambios registrados): ENGAGE 1281, FORMATION_HOLD 171, LOW_HEALTH_RETREAT 234, NONE 74, OUT_OF_RANGE 703, SEEK_ENEMY 75, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t465-e4a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
