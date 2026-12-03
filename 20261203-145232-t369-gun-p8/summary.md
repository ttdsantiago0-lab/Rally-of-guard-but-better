# Simulación Rally - lote 20261203-145232-t369-gun-p8

Preset `t369-gun-p8` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t369-p-base | 30 | 90 % ± 6 | 10 % ± 6 | 6.5 ± 0.4 | 0.3 ± 0.2 | 7 ± 0 | 186 ± 4 | 102 ± 6 | 0 % ± 0 | 19.6 ± 0.2 | 5.3 ± 0.2 | 0 |
| t369-p-own | 30 | 97 % ± 3 | 3 % ± 3 | 7.5 ± 0.3 | 0.1 ± 0.1 | 6 ± 0 | 188 ± 4 | 89 ± 4 | 0 % ± 0 | 20.0 ± 0.2 | 5.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t369-p-base semilla 37800: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 56 de 56 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t369-p-base: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=11
- t369-p-own: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=6

## Motivos de decisión (cambios registrados): ENGAGE 488, LOW_HEALTH_RETREAT 95, NONE 6, SEEK_ENEMY 15, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
