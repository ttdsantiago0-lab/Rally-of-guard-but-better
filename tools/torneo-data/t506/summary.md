# Simulación Rally - lote 20261215-102610-t506-cab-piezas-2

Preset `t506-cab-piezas-2` · velocidad `sprint` · 93 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t506-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.2 | 0.0 ± 0.0 | 36 ± 1 | 504 ± 16 | 94 ± 3 | 60 % ± 1 | 39.8 ± 0.6 | 17.6 ± 0.8 | 1 |
| t506-notarget | 30 | 100 % ± 0 | 0 % ± 0 | 4.7 ± 0.2 | 0.0 ± 0.0 | 36 ± 2 | 492 ± 22 | 95 ± 5 | 59 % ± 1 | 38.4 ± 0.6 | 17.6 ± 1.1 | 0 |
| t506-noform | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.2 | 0.0 ± 0.0 | 35 ± 1 | 489 ± 18 | 93 ± 3 | 59 % ± 1 | 38.9 ± 0.6 | 16.5 ± 0.9 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t506-full semilla 63300: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t506-full: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=16
- t506-notarget: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=14 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=25
- t506-noform: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=21

## Motivos de decisión (cambios registrados): ENGAGE 1357, FORMATION_HOLD 114, LOW_HEALTH_RETREAT 132, NONE 133, OUT_OF_RANGE 1035, SEEK_ENEMY 34

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t506-noform - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t506-full - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
