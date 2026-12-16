# Simulación Rally - lote 20261216-093323-t509-paq-ignis

Preset `t509-paq-ignis` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-ignis-a6-def | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 85 ± 1 | 494 ± 3 | 101 ± 6 | 90 % ± 0 | 18.4 ± 0.1 | 14.2 ± 0.3 | 0 |
| t509-paq-ignis-a6-paq | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 85 ± 1 | 490 ± 3 | 100 ± 5 | 89 % ± 0 | 18.2 ± 0.1 | 14.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-ignis-a6-def semilla 73900: sprint → blue (5/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-ignis-a6-def: enemy:cataclysm.flame_strike=34 enemy:mob=6 env:onFire=1
- t509-paq-ignis-a6-paq: enemy:cataclysm.flame_strike=29 enemy:mob=10 env:onFire=3

## Motivos de decisión (cambios registrados): ENGAGE 591, FORMATION_HOLD 5, LOW_HEALTH_RETREAT 142, NONE 7, OUT_OF_RANGE 4, SEEK_ENEMY 53, TOO_CLOSE 143

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
