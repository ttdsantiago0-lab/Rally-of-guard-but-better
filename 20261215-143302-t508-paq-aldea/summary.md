# Simulación Rally - lote 20261215-143302-t508-paq-aldea

Preset `t508-paq-aldea` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t508-paq-e4a4-def | 30 | 75 % ± 5 | 25 % ± 5 | 4.9 ± 0.2 | 3.2 ± 0.7 | 134 ± 9 | 410 ± 16 | 144 ± 4 | 10 % ± 1 | 37.1 ± 1.1 | 18.9 ± 1.3 | 0 |
| t508-paq-e4a4-paq | 30 | 85 % ± 6 | 15 % ± 6 | 3.6 ± 0.4 | 0.7 ± 0.3 | 109 ± 6 | 496 ± 8 | 194 ± 8 | 19 % ± 1 | 29.4 ± 0.7 | 20.7 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t508-paq-e4a4-def semilla 66500: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t508-paq-e4a4-def: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=18
- t508-paq-e4a4-paq: enemy:scguns.bullet.annihilated=28 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=31 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=24

## Motivos de decisión (cambios registrados): ENGAGE 1907, LOW_HEALTH_RETREAT 308, NONE 126, OUT_OF_RANGE 1249, SEEK_ENEMY 219, STUCK 147, TOO_CLOSE 162

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
