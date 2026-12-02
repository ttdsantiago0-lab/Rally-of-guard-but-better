# Simulación Rally - lote 20261202-104621-t343-aldea-lejos2

Preset `t343-aldea-lejos2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t343-aldea32-s4a4-base | 30 | 73 % ± 5 | 27 % ± 5 | 5.0 ± 0.3 | 3.6 ± 0.8 | 142 ± 8 | 405 ± 17 | 140 ± 5 | 8 % ± 1 | 37.5 ± 1.2 | 19.4 ± 1.3 | 0 |
| t343-aldea32-s4a4-lejos | 30 | 62 % ± 6 | 38 % ± 6 | 2.6 ± 0.4 | 4.6 ± 0.9 | 145 ± 8 | 410 ± 20 | 199 ± 8 | 13 % ± 1 | 32.0 ± 1.9 | 16.4 ± 1.7 | 0 |
| t343-juego-base | 30 | 92 % ± 3 | 8 % ± 3 | 6.9 ± 0.2 | 0.5 ± 0.2 | 93 ± 8 | 314 ± 6 | 87 ± 5 | 11 % ± 1 | 32.2 ± 0.7 | 23.9 ± 0.7 | 0 |
| t343-juego-lejos | 30 | 92 % ± 4 | 8 % ± 4 | 5.5 ± 0.3 | 0.6 ± 0.3 | 80 ± 8 | 323 ± 9 | 133 ± 8 | 15 % ± 1 | 26.5 ± 1.5 | 22.1 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t343-aldea32-s4a4-base semilla 34600: sprint → blue (5/0 vivos), normal → draw (4/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 115 de 115 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t343-aldea32-s4a4-base: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=22
- t343-aldea32-s4a4-lejos: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=34 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=43 enemy:scguns.bullet.killed=27
- t343-juego-base: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=9
- t343-juego-lejos: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=11 enemy:scguns.bullet.executed=14 enemy:scguns.bullet.killed=14

## Motivos de decisión (cambios registrados): ENGAGE 2394, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 466, NONE 186, OUT_OF_RANGE 1478, SEEK_ENEMY 373, STUCK 245, TOO_CLOSE 26, UNIT_BROKEN 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t343-aldea32-s4a4-base: 16/30 corridas llegaron al tope de tiempo
- t343-aldea32-s4a4-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
