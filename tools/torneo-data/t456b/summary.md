# Simulación Rally - lote 20261207-043113-t456b-o3-planta

Preset `t456b-o3-planta` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t456b-casa-compacta | 30 | 50 % ± 0 | 50 % ± 0 | 5.4 ± 0.2 | 79.5 ± 0.2 | 120 ± 0 | 42 ± 7 | 79 ± 7 | 53 % ± 9 | 4.6 ± 0.1 | 3.7 ± 0.5 | 0 |
| t456b-casa-planta | 30 | 35 % ± 4 | 65 % ± 4 | 1.8 ± 0.3 | 61.2 ± 2.5 | 102 ± 6 | 714 ± 73 | 181 ± 7 | 50 % ± 4 | 9.9 ± 0.7 | 13.4 ± 2.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t456b-casa-compacta semilla 52700: sprint → draw (4/80 vivos), normal → draw (5/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 51 de 51 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t456b-casa-compacta: enemy:mob=69 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=2
- t456b-casa-planta: enemy:mob=174 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=3

## Motivos de decisión (cambios registrados): ENGAGE 753, FORMATION_HOLD 4, INSTRUCTION 728, LOW_HEALTH_RETREAT 32, ORDER_OVERRIDE 488, OUT_OF_RANGE 151, SEEK_ENEMY 55, TOO_CLOSE 421

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t456b-casa-compacta: 30/30 corridas llegaron al tope de tiempo
- t456b-casa-planta: 21/30 corridas llegaron al tope de tiempo
