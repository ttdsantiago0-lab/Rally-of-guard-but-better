# Simulación Rally - lote 20261206-090514-t452-cab-comp144

Preset `t452-cab-comp144` · velocidad `sprint` · 111 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t452-e4a4 | 30 | 80 % ± 7 | 20 % ± 7 | 2.7 ± 0.3 | 2.4 ± 1.0 | 59 ± 3 | 767 ± 27 | 143 ± 8 | 64 % ± 1 | 42.6 ± 0.6 | 19.1 ± 1.7 | 1 |
| t452-e2a6 | 28 | 36 % ± 9 | 64 % ± 9 | 1.6 ± 0.4 | 28.5 ± 5.7 | 56 ± 2 | 1274 ± 37 | 189 ± 12 | 79 % ± 2 | 42.3 ± 0.6 | 20.0 ± 1.7 | 6 |
| t452-a8 | 24 | 10 % ± 4 | 90 % ± 4 | 0.4 ± 0.2 | 63.7 ± 6.5 | 77 ± 11 | 1656 ± 60 | 231 ± 8 | 88 % ± 1 | 38.9 ± 0.9 | 22.7 ± 2.3 | 21 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t452-e4a4 semilla 51700: sprint → blue (2/0 vivos), normal → draw (2/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t452-e4a4: enemy:scguns.bullet.annihilated=38 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=31 enemy:scguns.bullet.executed=31 enemy:scguns.bullet.killed=36
- t452-e2a6: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=40 enemy:scguns.bullet.eliminated=40 enemy:scguns.bullet.executed=35 enemy:scguns.bullet.killed=33 env:inWall=2
- t452-a8: enemy:scguns.bullet.annihilated=37 enemy:scguns.bullet.decimated=38 enemy:scguns.bullet.eliminated=32 enemy:scguns.bullet.executed=40 enemy:scguns.bullet.killed=33 env:inWall=2

## Motivos de decisión (cambios registrados): ENGAGE 3097, FORMATION_HOLD 67, LOW_HEALTH_RETREAT 295, NONE 120, OUT_OF_RANGE 2468, SEEK_ENEMY 51, STUCK 22

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t452-a8 - 21 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t452-e2a6 - 6 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t452-e4a4 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t452-e4a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
