# Simulación Rally - lote 20261215-092238-t503-anillo

Preset `t503-anillo` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t503-vind80-kite | 30 | 73 % ± 8 | 27 % ± 8 | 2.8 ± 0.4 | 6.7 ± 2.5 | 69 ± 4 | 1999 ± 42 | 175 ± 10 | 91 % ± 1 | 21.8 ± 1.5 | 22.1 ± 2.4 | 0 |
| t503-vind80-ring | 30 | 25 % ± 7 | 75 % ± 7 | 0.6 ± 0.2 | 38.0 ± 4.1 | 65 ± 5 | 1328 ± 81 | 227 ± 4 | 93 % ± 1 | 15.0 ± 0.5 | 15.6 ± 1.4 | 0 |
| t503-pax32-kite | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 35 ± 0 | 864 ± 3 | 10 ± 3 | 57 % ± 1 | 46.5 ± 0.2 | 18.3 ± 1.2 | 0 |
| t503-pax32-ring | 30 | 100 % ± 0 | 0 % ± 0 | 6.7 ± 0.2 | 0.0 ± 0.0 | 39 ± 1 | 771 ± 8 | 61 ± 6 | 52 % ± 1 | 45.6 ± 0.3 | 33.3 ± 1.4 | 0 |
| t503-gvmelee-kite | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 184 ± 1 | 15 ± 2 | 80 % ± 2 | 7.5 ± 0.1 | 5.3 ± 0.0 | 0 |
| t503-gvmelee-ring | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 184 ± 1 | 1 ± 0 | 67 % ± 1 | 14.2 ± 0.2 | 8.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t503-vind80-kite semilla 63100: sprint → red (0/27 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 151 de 151 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t503-vind80-kite: enemy:mob=152 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=3
- t503-vind80-ring: enemy:mob=202 enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=4
- t503-pax32-kite: enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1
- t503-pax32-ring: enemy:scguns.bullet.annihilated=12 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=5

## Motivos de decisión (cambios registrados): ENGAGE 4107, LOW_HEALTH_RETREAT 537, NONE 337, OUT_OF_RANGE 2591, SEEK_ENEMY 243, TOO_CLOSE 440

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t503-vind80-kite: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
