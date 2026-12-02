# Simulación Rally - lote 20261202-100150-t340-aldea-lejos

Preset `t340-aldea-lejos` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t340-aldea32-s4a4-base | 30 | 60 % ± 4 | 40 % ± 4 | 4.6 ± 0.2 | 4.3 ± 0.6 | 163 ± 6 | 398 ± 12 | 142 ± 4 | 7 % ± 0 | 39.3 ± 1.0 | 18.3 ± 1.2 | 0 |
| t340-aldea32-s4a4-lejos | 30 | 73 % ± 5 | 27 % ± 5 | 3.9 ± 0.3 | 3.0 ± 0.7 | 130 ± 9 | 439 ± 15 | 180 ± 6 | 12 % ± 1 | 32.4 ± 1.5 | 22.8 ± 1.0 | 0 |
| t340-aldea32-s6a6-base | 30 | 93 % ± 3 | 7 % ± 3 | 9.0 ± 0.3 | 0.3 ± 0.1 | 92 ± 7 | 492 ± 8 | 160 ± 6 | 8 % ± 1 | 33.5 ± 0.6 | 24.1 ± 0.6 | 0 |
| t340-aldea32-s6a6-lejos | 30 | 98 % ± 2 | 2 % ± 2 | 8.7 ± 0.4 | 0.2 ± 0.2 | 79 ± 4 | 506 ± 7 | 181 ± 9 | 10 % ± 1 | 29.1 ± 0.7 | 25.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t340-aldea32-s4a4-base semilla 34200: sprint → blue (7/0 vivos), normal → draw (4/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t340-aldea32-s4a4-base: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=22
- t340-aldea32-s4a4-lejos: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=30 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=20
- t340-aldea32-s6a6-base: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=15
- t340-aldea32-s6a6-lejos: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=30 enemy:scguns.bullet.killed=11

## Motivos de decisión (cambios registrados): ENGAGE 3063, LOW_HEALTH_RETREAT 487, NONE 255, OUT_OF_RANGE 2000, SEEK_ENEMY 396, STUCK 316, TOO_CLOSE 21

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t340-aldea32-s4a4-base: 24/30 corridas llegaron al tope de tiempo
- t340-aldea32-s4a4-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
