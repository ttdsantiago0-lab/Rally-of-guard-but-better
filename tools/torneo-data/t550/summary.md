# Simulación Rally - lote 20261217-042129-t550-cab-techo

Preset `t550-cab-techo` · velocidad `sprint` · 125 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t550-cab-p112-def | 30 | 100 % ± 0 | 0 % ± 0 | 4.2 ± 0.1 | 0.0 ± 0.0 | 39 ± 2 | 548 ± 26 | 101 ± 3 | 59 % ± 1 | 40.1 ± 0.6 | 18.1 ± 0.9 | 0 |
| t550-cab-p112-paq | 30 | 100 % ± 0 | 0 % ± 0 | 4.2 ± 0.2 | 0.0 ± 0.0 | 37 ± 2 | 526 ± 24 | 103 ± 5 | 59 % ± 1 | 40.0 ± 0.8 | 19.1 ± 0.9 | 0 |
| t550-cab-p144-def | 30 | 97 % ± 3 | 3 % ± 3 | 3.6 ± 0.2 | 1.2 ± 1.2 | 54 ± 3 | 716 ± 30 | 118 ± 5 | 64 % ± 1 | 43.2 ± 0.7 | 18.0 ± 1.7 | 1 |
| t550-cab-p144-paq | 30 | 90 % ± 6 | 10 % ± 6 | 3.2 ± 0.2 | 0.9 ± 0.6 | 54 ± 3 | 678 ± 24 | 126 ± 7 | 61 % ± 1 | 42.8 ± 0.7 | 18.2 ± 1.5 | 3 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t550-cab-p112-def semilla 76700: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 116 de 116 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t550-cab-p112-def: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=22
- t550-cab-p112-paq: enemy:scguns.bullet.annihilated=27 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=16
- t550-cab-p144-def: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=29
- t550-cab-p144-paq: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=29 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=37 enemy:scguns.bullet.killed=30

## Motivos de decisión (cambios registrados): ENGAGE 2319, FORMATION_HOLD 155, LOW_HEALTH_RETREAT 193, NONE 189, OUT_OF_RANGE 1821, SEEK_ENEMY 67, STUCK 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t550-cab-p144-paq - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t550-cab-p144-def - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
