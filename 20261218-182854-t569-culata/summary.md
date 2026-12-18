# Simulación Rally - lote 20261218-182854-t569-culata

Preset `t569-culata` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t569-v-juego | 30 | 90 % ± 6 | 10 % ± 6 | 4.2 ± 0.4 | 0.2 ± 0.1 | 13 ± 0 | 373 ± 3 | 111 ± 9 | 0 % ± 0 | 8.4 ± 0.2 | 4.2 ± 0.2 | 0 |
| t569-v-off | 30 | 73 % ± 8 | 27 % ± 8 | 3.0 ± 0.4 | 0.8 ± 0.3 | 14 ± 0 | 367 ± 6 | 144 ± 8 | 0 % ± 0 | 8.5 ± 0.2 | 4.1 ± 0.2 | 0 |
| t569-p-juego | 30 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 6 ± 0 | 195 ± 0 | 87 ± 3 | 0 % ± 0 | 19.5 ± 0.3 | 5.1 ± 0.1 | 0 |
| t569-p-off | 30 | 77 % ± 8 | 23 % ± 8 | 5.7 ± 0.6 | 0.9 ± 0.3 | 8 ± 1 | 174 ± 7 | 112 ± 8 | 0 % ± 0 | 20.0 ± 0.4 | 5.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t569-v-juego semilla 80800: sprint → blue (2/0 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 102 de 102 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t569-v-juego: enemy:mob=104 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t569-v-off: enemy:mob=147 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=1
- t569-p-juego: enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=5 enemy:scguns.bullet.killed=1
- t569-p-off: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=14 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=15

## Motivos de decisión (cambios registrados): ENGAGE 1074, LOW_HEALTH_RETREAT 157, NONE 9, SEEK_ENEMY 29, TOO_CLOSE 450

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t569-v-juego: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
