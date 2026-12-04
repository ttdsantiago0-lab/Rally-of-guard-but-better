# Simulación Rally - lote 20261204-155448-t399-pie-seca

Preset `t399-pie-seca` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t399-o1-lleno | 30 | 97 % ± 3 | 3 % ± 3 | 4.5 ± 0.4 | 0.3 ± 0.3 | 50 ± 2 | 1224 ± 9 | 132 ± 10 | 70 % ± 1 | 44.5 ± 0.6 | 18.2 ± 1.5 | 0 |
| t399-o1-seco | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 36.2 ± 0.6 | 17 ± 0 | 316 ± 7 | 198 ± 2 | 80 % ± 1 | 40.9 ± 0.2 | 7.3 ± 0.2 | 0 |
| t399-o1-espada | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 25.2 ± 0.9 | 13 ± 0 | 325 ± 10 | 198 ± 2 | 82 % ± 1 | 39.9 ± 0.3 | 7.8 ± 0.3 | 0 |
| t399-o2-lleno | 30 | 98 % ± 2 | 2 % ± 2 | 6.9 ± 0.2 | 0.1 ± 0.1 | 69 ± 4 | 319 ± 7 | 82 ± 5 | 12 % ± 1 | 31.9 ± 0.4 | 24.8 ± 0.3 | 0 |
| t399-o2-seco | 30 | 67 % ± 8 | 33 % ± 8 | 3.7 ± 0.5 | 2.8 ± 0.7 | 87 ± 7 | 233 ± 14 | 173 ± 11 | 14 % ± 1 | 29.3 ± 1.4 | 21.2 ± 1.0 | 0 |
| t399-o2-espada | 30 | 92 % ± 5 | 8 % ± 5 | 3.9 ± 0.3 | 0.3 ± 0.2 | 69 ± 6 | 295 ± 6 | 200 ± 8 | 16 % ± 1 | 11.4 ± 0.3 | 6.2 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t399-o1-lleno semilla 40500: sprint → blue (6/0 vivos), normal → red (0/13 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 108 de 108 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t399-o1-lleno: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=29
- t399-o1-seco: enemy:scguns.bullet.annihilated=48 enemy:scguns.bullet.decimated=37 enemy:scguns.bullet.eliminated=50 enemy:scguns.bullet.executed=52 enemy:scguns.bullet.killed=53
- t399-o1-espada: enemy:scguns.bullet.annihilated=54 enemy:scguns.bullet.decimated=40 enemy:scguns.bullet.eliminated=51 enemy:scguns.bullet.executed=41 enemy:scguns.bullet.killed=54
- t399-o2-lleno: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=9
- t399-o2-seco: enemy:scguns.bullet.annihilated=27 enemy:scguns.bullet.decimated=36 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=28 enemy:scguns.bullet.killed=19
- t399-o2-espada: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=29 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=30 enemy:scguns.bullet.killed=24

## Motivos de decisión (cambios registrados): ENGAGE 3700, LOW_HEALTH_RETREAT 407, NONE 382, OUT_OF_RANGE 2547, SEEK_ENEMY 270, STUCK 125

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t399-o1-lleno: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
