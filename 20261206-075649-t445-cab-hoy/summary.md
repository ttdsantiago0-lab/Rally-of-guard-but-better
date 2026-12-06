# Simulación Rally - lote 20261206-075649-t445-cab-hoy

Preset `t445-cab-hoy` · velocidad `sprint` · 125 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t445-p112-def | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 39 ± 2 | 523 ± 22 | 92 ± 4 | 59 % ± 1 | 39.2 ± 0.6 | 17.5 ± 1.0 | 0 |
| t445-p112-off | 30 | 97 % ± 3 | 3 % ± 3 | 4.4 ± 0.3 | 0.1 ± 0.1 | 36 ± 2 | 483 ± 22 | 100 ± 6 | 60 % ± 1 | 38.6 ± 0.7 | 18.3 ± 1.0 | 1 |
| t445-p144-def | 30 | 87 % ± 6 | 13 % ± 6 | 3.1 ± 0.3 | 2.5 ± 1.3 | 57 ± 4 | 725 ± 30 | 132 ± 8 | 65 % ± 1 | 41.7 ± 0.7 | 17.5 ± 1.9 | 1 |
| t445-p144-off | 30 | 87 % ± 6 | 13 % ± 6 | 3.1 ± 0.3 | 2.3 ± 1.3 | 52 ± 2 | 670 ± 25 | 132 ± 7 | 62 % ± 1 | 42.0 ± 0.4 | 16.5 ± 1.7 | 2 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t445-p112-def semilla 50700: sprint → blue (6/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 111 de 111 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t445-p112-def: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=13 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=19
- t445-p112-off: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=20
- t445-p144-def: enemy:scguns.bullet.annihilated=32 enemy:scguns.bullet.decimated=27 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=38 enemy:scguns.bullet.killed=26
- t445-p144-off: enemy:scguns.bullet.annihilated=28 enemy:scguns.bullet.decimated=37 enemy:scguns.bullet.eliminated=32 enemy:scguns.bullet.executed=31 enemy:scguns.bullet.killed=19

## Motivos de decisión (cambios registrados): ENGAGE 2410, FORMATION_HOLD 171, LOW_HEALTH_RETREAT 208, NONE 149, OUT_OF_RANGE 1834, SEEK_ENEMY 68, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t445-p144-off - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t445-p144-def - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t445-p112-off - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
