# Simulación Rally - lote 20261218-170648-t565-confianza-mods

Preset `t565-confianza-mods` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t565-pax48 | 30 | 93 % ± 5 | 7 % ± 5 | 4.5 ± 0.4 | 0.4 ± 0.3 | 48 ± 2 | 1221 ± 17 | 125 ± 9 | 71 % ± 1 | 45.1 ± 0.7 | 20.4 ± 1.9 | 0 |
| t565-ignis | 30 | 100 % ± 0 | 0 % ± 0 | 6.4 ± 0.2 | 0.0 ± 0.0 | 84 ± 1 | 496 ± 4 | 121 ± 6 | 89 % ± 0 | 18.4 ± 0.1 | 14.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t565-pax48 semilla 80300: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t565-pax48: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=18
- t565-ignis: enemy:cataclysm.flame_strike=29 enemy:explosion.player=1 enemy:mob=17 env:onFire=2

## Motivos de decisión (cambios registrados): ENGAGE 1732, FORMATION_HOLD 7, LOW_HEALTH_RETREAT 141, NONE 117, OUT_OF_RANGE 1290, SEEK_ENEMY 45, TOO_CLOSE 77

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
