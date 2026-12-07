# Simulación Rally - lote 20261207-074956-t473-cab-techo160

Preset `t473-cab-techo160` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t473-e6a2-160 | 30 | 93 % ± 5 | 7 % ± 5 | 2.7 ± 0.3 | 0.2 ± 0.2 | 41 ± 2 | 367 ± 11 | 148 ± 6 | 62 % ± 1 | 28.6 ± 0.7 | 16.1 ± 0.8 | 1 |
| t473-e6a2-176 | 30 | 87 % ± 6 | 13 % ± 6 | 1.9 ± 0.2 | 1.0 ± 0.6 | 48 ± 2 | 410 ± 14 | 159 ± 3 | 64 % ± 1 | 30.8 ± 0.7 | 15.9 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t473-e6a2-160 semilla 55700: sprint → blue (2/0 vivos), normal → red (0/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 54 de 54 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t473-e6a2-160: enemy:scguns.bullet.annihilated=35 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=31 enemy:scguns.bullet.executed=32 enemy:scguns.bullet.killed=29
- t473-e6a2-176: enemy:scguns.bullet.annihilated=36 enemy:scguns.bullet.decimated=47 enemy:scguns.bullet.eliminated=31 enemy:scguns.bullet.executed=37 enemy:scguns.bullet.killed=32 env:inWall=1

## Motivos de decisión (cambios registrados): ENGAGE 769, FORMATION_HOLD 120, LOW_HEALTH_RETREAT 155, NONE 30, OUT_OF_RANGE 377, SEEK_ENEMY 43, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t473-e6a2-160 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t473-e6a2-160: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
