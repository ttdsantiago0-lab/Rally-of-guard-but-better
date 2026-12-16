# Simulación Rally - lote 20261216-094535-t509-paq-aldea

Preset `t509-paq-aldea` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-aldea-def | 30 | 97 % ± 2 | 3 % ± 2 | 6.5 ± 0.2 | 0.4 ± 0.3 | 75 ± 6 | 323 ± 8 | 99 ± 5 | 12 % ± 1 | 31.7 ± 0.5 | 24.6 ± 0.3 | 0 |
| t509-paq-aldea-paq | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.3 | 0.0 ± 0.0 | 63 ± 2 | 326 ± 4 | 93 ± 7 | 16 % ± 1 | 26.9 ± 0.4 | 22.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-aldea-def semilla 74100: sprint → blue (6/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-aldea-def: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=7
- t509-paq-aldea-paq: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=10 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=7

## Motivos de decisión (cambios registrados): ENGAGE 1428, LOW_HEALTH_RETREAT 145, NONE 52, OUT_OF_RANGE 884, SEEK_ENEMY 160, STUCK 83, TOO_CLOSE 100

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
