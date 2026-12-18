# Simulación Rally - lote 20261218-170617-t564-vida-aldea

Preset `t564-vida-aldea` · velocidad `sprint` · 9 corridas · 1 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t564-aldea-e4a4 | 8 | 88 % ± 13 | 13 % ± 13 | 3.1 ± 0.6 | 0.8 ± 0.8 | 101 ± 10 | 468 ± 13 | 205 ± 26 | 20 % ± 1 | 29.7 ± 1.8 | 22.1 ± 1.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t564-aldea-e4a4 semilla 80150: sprint → blue (2/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 7 de 7 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t564-aldea-e4a4: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=11

## Motivos de decisión (cambios registrados): ENGAGE 304, LOW_HEALTH_RETREAT 40, NONE 15, OUT_OF_RANGE 183, SEEK_ENEMY 22, STUCK 10, TOO_CLOSE 38

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
