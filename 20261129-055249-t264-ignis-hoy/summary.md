# Simulación Rally - lote 20261129-055249-t264-ignis-hoy

Preset `t264-ignis-hoy` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t264-ignis-a8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 83 ± 1 | 492 ± 3 | 118 ± 7 | 90 % ± 0 | 18.3 ± 0.1 | 14.2 ± 0.2 | 0 |
| t264-ignis-s4a4 | 30 | 100 % ± 0 | 0 % ± 0 | 4.1 ± 0.1 | 0.0 ± 0.0 | 87 ± 5 | 684 ± 38 | 196 ± 12 | 88 % ± 1 | 11.7 ± 0.1 | 10.1 ± 0.2 | 0 |
| t264-ignis-s4a4-nosync | 30 | 100 % ± 0 | 0 % ± 0 | 3.7 ± 0.2 | 0.0 ± 0.0 | 106 ± 3 | 814 ± 28 | 257 ± 10 | 88 % ± 1 | 12.0 ± 0.1 | 10.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t264-ignis-a8 semilla 26300: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t264-ignis-a8: enemy:cataclysm.flame_strike=25 enemy:mob=11 env:onFire=1
- t264-ignis-s4a4: enemy:cataclysm.flame_strike=76 enemy:explosion.player=1 enemy:mob=40 env:inFire=1
- t264-ignis-s4a4-nosync: enemy:cataclysm.flame_strike=67 enemy:indirectMagic=2 enemy:mob=52 env:fall=1 env:inFire=2 env:onFire=5

## Motivos de decisión (cambios registrados): ENGAGE 1136, FORMATION_HOLD 3, LOW_HEALTH_RETREAT 499, NONE 6, OUT_OF_RANGE 1, SEEK_ENEMY 288, STUCK 9, TOO_CLOSE 168

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
