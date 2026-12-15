# Simulación Rally - lote 20261215-122444-t332-ignis-curva

Preset `t332-ignis-curva` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t332-ignis-a4 | 30 | 97 % ± 3 | 3 % ± 3 | 2.6 ± 0.2 | 0.0 ± 0.0 | 100 ± 2 | 510 ± 5 | 98 ± 4 | 88 % ± 0 | 18.6 ± 0.1 | 14.9 ± 0.3 | 0 |
| t332-ignis-a6 | 30 | 100 % ± 0 | 0 % ± 0 | 4.7 ± 0.2 | 0.0 ± 0.0 | 85 ± 1 | 496 ± 4 | 115 ± 7 | 90 % ± 1 | 18.2 ± 0.1 | 14.4 ± 0.2 | 0 |
| t332-ignis-a8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 81 ± 1 | 488 ± 3 | 130 ± 5 | 89 % ± 0 | 18.3 ± 0.1 | 14.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t332-ignis-a4 semilla 65300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t332-ignis-a4: enemy:cataclysm.flame_strike=24 enemy:mob=15 env:onFire=2
- t332-ignis-a6: enemy:cataclysm.flame_strike=29 enemy:mob=9 env:onFire=2
- t332-ignis-a8: enemy:cataclysm.flame_strike=32 enemy:explosion.player=2 enemy:mob=10 env:fall=1 env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 953, FORMATION_HOLD 3, LOW_HEALTH_RETREAT 264, NONE 14, OUT_OF_RANGE 8, SEEK_ENEMY 108, STUCK 6, TOO_CLOSE 267

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
