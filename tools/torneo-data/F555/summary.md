# Simulación Rally - lote 20261217-053358-t555-cab-144

Preset `t555-cab-144` · velocidad `sprint` · 67 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t550-cab-p144-def | 30 | 93 % ± 5 | 7 % ± 5 | 3.4 ± 0.2 | 0.6 ± 0.5 | 50 ± 2 | 699 ± 28 | 126 ± 6 | 63 % ± 1 | 42.3 ± 0.6 | 18.7 ± 1.5 | 3 |
| t550-cab-p144-paq | 30 | 90 % ± 6 | 10 % ± 6 | 3.3 ± 0.3 | 0.8 ± 0.4 | 53 ± 3 | 691 ± 29 | 128 ± 8 | 62 % ± 1 | 42.0 ± 0.4 | 16.9 ± 1.7 | 3 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t550-cab-p144-def semilla 77900: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 55 de 55 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t550-cab-p144-def: enemy:scguns.bullet.annihilated=29 enemy:scguns.bullet.decimated=31 enemy:scguns.bullet.eliminated=33 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=23 env:inWall=2
- t550-cab-p144-paq: enemy:scguns.bullet.annihilated=33 enemy:scguns.bullet.decimated=30 enemy:scguns.bullet.eliminated=29 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=30

## Motivos de decisión (cambios registrados): ENGAGE 1482, FORMATION_HOLD 86, LOW_HEALTH_RETREAT 96, NONE 121, OUT_OF_RANGE 1158, SEEK_ENEMY 22

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t550-cab-p144-def - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t550-cab-p144-paq - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
