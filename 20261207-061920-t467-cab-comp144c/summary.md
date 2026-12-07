# Simulación Rally - lote 20261207-061920-t467-cab-comp144c

Preset `t467-cab-comp144c` · velocidad `sprint` · 95 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t467-e4a4 | 30 | 87 % ± 6 | 13 % ± 6 | 3.2 ± 0.3 | 2.5 ± 1.8 | 48 ± 2 | 652 ± 25 | 128 ± 8 | 62 % ± 1 | 41.5 ± 0.4 | 18.2 ± 1.2 | 0 |
| t467-e5a3 | 30 | 90 % ± 6 | 10 % ± 6 | 3.1 ± 0.3 | 1.3 ± 0.9 | 42 ± 2 | 470 ± 20 | 131 ± 5 | 62 % ± 1 | 36.0 ± 0.7 | 15.0 ± 1.1 | 3 |
| t467-e6a2 | 30 | 100 % ± 0 | 0 % ± 0 | 3.0 ± 0.3 | 0.0 ± 0.0 | 38 ± 1 | 348 ± 8 | 143 ± 5 | 60 % ± 1 | 27.3 ± 0.6 | 18.3 ± 0.7 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t467-e4a4 semilla 54700: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 83 de 83 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t467-e4a4: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=29 enemy:scguns.bullet.eliminated=30 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=31 env:inWall=1
- t467-e5a3: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=29 enemy:scguns.bullet.eliminated=29 enemy:scguns.bullet.executed=28 enemy:scguns.bullet.killed=31
- t467-e6a2: enemy:scguns.bullet.annihilated=26 enemy:scguns.bullet.decimated=33 enemy:scguns.bullet.eliminated=41 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=27

## Motivos de decisión (cambios registrados): ENGAGE 1488, FORMATION_HOLD 137, LOW_HEALTH_RETREAT 204, NONE 88, OUT_OF_RANGE 1002, SEEK_ENEMY 55, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t467-e5a3 - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t467-e6a2 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
