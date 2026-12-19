# Simulación Rally - lote 20261219-023716-t582-confianza-mods

Preset `t582-confianza-mods` · velocidad `sprint` · 122 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t582-pax48 | 30 | 97 % ± 3 | 3 % ± 3 | 4.9 ± 0.4 | 0.4 ± 0.4 | 47 ± 1 | 1238 ± 12 | 127 ± 10 | 70 % ± 1 | 45.0 ± 0.8 | 23.5 ± 1.5 | 0 |
| t582-ignis | 30 | 100 % ± 0 | 0 % ± 0 | 6.6 ± 0.1 | 0.0 ± 0.0 | 83 ± 1 | 497 ± 5 | 130 ± 6 | 89 % ± 0 | 18.5 ± 0.1 | 14.8 ± 0.3 | 0 |
| t582-v12 | 30 | 100 % ± 0 | 0 % ± 0 | 5.4 ± 0.2 | 0.0 ± 0.0 | 10 ± 0 | 310 ± 3 | 81 ± 3 | 87 % ± 1 | 12.0 ± 0.6 | 9.8 ± 0.5 | 0 |
| t582-tremor | 30 | 100 % ± 0 | 0 % ± 0 | 13.3 ± 0.3 | 0.0 ± 0.0 | 59 ± 2 | 712 ± 11 | 133 ± 7 | 0 % ± 0 | 33.2 ± 0.9 | 27.2 ± 0.9 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t582-pax48 semilla 82450: sprint → blue (6/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t582-pax48: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=16
- t582-ignis: enemy:cataclysm.flame_strike=33 enemy:explosion.player=1 enemy:mob=7 env:onFire=1
- t582-v12: enemy:mob=73 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t582-tremor: enemy:mob=11 enemy:tremorzilla_beam=67 env:fall=1 env:radiation=3

## Motivos de decisión (cambios registrados): ENGAGE 2685, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 440, NONE 773, OUT_OF_RANGE 1254, SEEK_ENEMY 665, STUCK 15, TOO_CLOSE 67

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t582-tremor - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
