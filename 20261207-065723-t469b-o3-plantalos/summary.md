# Simulación Rally - lote 20261207-065723-t469b-o3-plantalos

Preset `t469b-o3-plantalos` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t469b-casa-compacta | 30 | 50 % ± 0 | 50 % ± 0 | 5.2 ± 0.2 | 79.6 ± 0.2 | 120 ± 0 | 49 ± 9 | 91 ± 10 | 48 % ± 9 | 4.8 ± 0.1 | 5.1 ± 0.7 | 0 |
| t469b-casa-plantalos | 30 | 45 % ± 3 | 55 % ± 3 | 2.1 ± 0.3 | 65.7 ± 1.8 | 115 ± 3 | 605 ± 54 | 171 ± 8 | 45 % ± 4 | 7.9 ± 0.3 | 17.0 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t469b-casa-compacta semilla 54900: sprint → draw (7/80 vivos), normal → draw (5/79 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t469b-casa-compacta: enemy:mob=72 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=2
- t469b-casa-plantalos: enemy:mob=164 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 664, INSTRUCTION 712, LOW_HEALTH_RETREAT 47, ORDER_OVERRIDE 488, OUT_OF_RANGE 184, SEEK_ENEMY 69, STUCK 2, TOO_CLOSE 362

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t469b-casa-compacta: 30/30 corridas llegaron al tope de tiempo
- t469b-casa-plantalos: 27/30 corridas llegaron al tope de tiempo
