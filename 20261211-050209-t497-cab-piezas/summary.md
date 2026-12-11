# Simulación Rally - lote 20261211-050209-t497-cab-piezas

Preset `t497-cab-piezas` · velocidad `sprint` · 152 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t497-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.2 | 0.0 ± 0.0 | 39 ± 2 | 552 ± 24 | 102 ± 4 | 60 % ± 1 | 39.8 ± 0.5 | 17.4 ± 0.8 | 0 |
| t497-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 4.2 ± 0.1 | 0.0 ± 0.0 | 40 ± 2 | 471 ± 30 | 106 ± 5 | 59 % ± 1 | 40.2 ± 0.7 | 15.1 ± 1.0 | 1 |
| t497-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.2 | 0.0 ± 0.0 | 45 ± 2 | 520 ± 26 | 111 ± 5 | 60 % ± 1 | 41.0 ± 0.6 | 15.7 ± 1.1 | 0 |
| t497-notarget | 30 | 97 % ± 3 | 3 % ± 3 | 4.7 ± 0.3 | 0.2 ± 0.2 | 34 ± 2 | 505 ± 24 | 93 ± 5 | 61 % ± 1 | 39.0 ± 0.8 | 19.3 ± 1.1 | 0 |
| t497-noform | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 35 ± 2 | 498 ± 20 | 92 ± 4 | 61 % ± 1 | 38.5 ± 0.8 | 19.0 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t497-full semilla 61700: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 149 de 149 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t497-full: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=25
- t497-indiv: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=27 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=21
- t497-nofire: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=34 enemy:scguns.bullet.killed=21
- t497-notarget: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=24
- t497-noform: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=16

## Motivos de decisión (cambios registrados): ENGAGE 2422, FORMATION_HOLD 190, LOW_HEALTH_RETREAT 252, NONE 207, OUT_OF_RANGE 1853, SEEK_ENEMY 68

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t497-indiv - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
