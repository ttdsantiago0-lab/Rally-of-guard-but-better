# Simulación Rally - lote 20261202-132311-t352-culatazo-vida

Preset `t352-culatazo-vida` · velocidad `sprint` · 11 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t352-v16-base | 5 | 40 % ± 24 | 60 % ± 24 | 2.0 ± 1.3 | 1.6 ± 0.7 | 15 ± 2 | 348 ± 19 | 158 ± 25 | 0 % ± 0 | 8.8 ± 0.5 | 3.7 ± 0.5 | 0 |
| t352-v16-butt | 5 | 60 % ± 24 | 40 % ± 24 | 2.4 ± 1.2 | 1.8 ± 1.1 | 13 ± 1 | 340 ± 24 | 152 ± 24 | 0 % ± 0 | 9.0 ± 1.1 | 3.9 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t352-v16-base semilla 35700: sprint → blue (4/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 5 de 5 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t352-v16-base: enemy:mob=29 enemy:scguns.bullet.eliminated=1
- t352-v16-butt: enemy:mob=28

## Motivos de decisión (cambios registrados): ENGAGE 107, LOW_HEALTH_RETREAT 9, SEEK_ENEMY 4, TOO_CLOSE 79

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
