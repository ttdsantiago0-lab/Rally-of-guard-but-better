# Simulación Rally - lote 20261202-093808-t338-cab-vindi

Preset `t338-cab-vindi` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t338-v32-cab | 30 | 97 % ± 3 | 3 % ± 3 | 3.2 ± 0.2 | 0.4 ± 0.4 | 41 ± 1 | 826 ± 11 | 139 ± 6 | 83 % ± 1 | 18.7 ± 0.7 | 14.8 ± 0.9 | 0 |
| t338-v32-pie | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 36 ± 1 | 823 ± 8 | 107 ± 2 | 82 % ± 1 | 16.6 ± 0.9 | 14.7 ± 0.8 | 0 |
| t338-v48-cab | 30 | 70 % ± 9 | 30 % ± 9 | 1.6 ± 0.2 | 7.1 ± 2.1 | 63 ± 3 | 1112 ± 37 | 193 ± 7 | 90 % ± 1 | 17.2 ± 0.9 | 15.3 ± 1.9 | 0 |
| t338-v48-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.3 ± 0.1 | 0.0 ± 0.0 | 56 ± 1 | 1238 ± 11 | 129 ± 4 | 84 % ± 1 | 19.9 ± 1.2 | 20.7 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t338-v32-cab semilla 34100: sprint → red (0/12 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 110 de 110 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t338-v32-cab: enemy:mob=143
- t338-v32-pie: enemy:mob=114 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2
- t338-v48-cab: enemy:mob=190 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=1
- t338-v48-pie: enemy:mob=137 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=3

## Motivos de decisión (cambios registrados): ENGAGE 1322, FORMATION_HOLD 77, LOW_HEALTH_RETREAT 67, NONE 51, OUT_OF_RANGE 453, SEEK_ENEMY 40, TOO_CLOSE 166, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t338-v32-cab: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
