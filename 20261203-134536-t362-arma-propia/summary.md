# Simulación Rally - lote 20261203-134536-t362-arma-propia

Preset `t362-arma-propia` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t362-base | 30 | 63 % ± 9 | 37 % ± 9 | 2.6 ± 0.4 | 1.5 ± 0.4 | 13 ± 0 | 344 ± 9 | 144 ± 9 | 0 % ± 0 | 8.4 ± 0.2 | 4.0 ± 0.1 | 0 |
| t362-own | 30 | 47 % ± 9 | 53 % ± 9 | 2.1 ± 0.4 | 1.8 ± 0.4 | 13 ± 0 | 342 ± 8 | 157 ± 8 | 0 % ± 0 | 8.3 ± 0.2 | 3.8 ± 0.2 | 0 |
| t362-own-butt | 30 | 97 % ± 3 | 3 % ± 3 | 5.2 ± 0.4 | 0.1 ± 0.1 | 13 ± 0 | 378 ± 3 | 91 ± 9 | 0 % ± 0 | 8.7 ± 0.3 | 4.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t362-base semilla 36800: sprint → blue (4/0 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 62 de 62 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t362-base: enemy:mob=154 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=1
- t362-own: enemy:mob=168 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=3
- t362-own-butt: enemy:mob=79 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.executed=3

## Motivos de decisión (cambios registrados): ENGAGE 887, LOW_HEALTH_RETREAT 65, SEEK_ENEMY 10, TOO_CLOSE 643

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t362-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
