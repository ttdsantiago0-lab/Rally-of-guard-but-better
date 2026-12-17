# Simulación Rally - lote 20261217-045637-t554-blaze-prio

Preset `t554-blaze-prio` · velocidad `sprint` · 121 corridas · 4 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=2}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t554-z24b8-base | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.3 | 0.0 ± 0.0 | 45 ± 5 | 740 ± 6 | 50 ± 4 | 89 % ± 1 | 16.2 ± 0.9 | 14.4 ± 1.3 | 0 |
| t554-z24b8-prio | 30 | 97 % ± 3 | 3 % ± 3 | 6.9 ± 0.3 | 0.1 ± 0.1 | 44 ± 4 | 729 ± 5 | 49 ± 5 | 89 % ± 1 | 15.6 ± 0.7 | 14.1 ± 0.9 | 0 |
| t554-z32b12-base | 30 | 52 % ± 9 | 48 % ± 9 | 2.5 ± 0.5 | 5.3 ± 1.2 | 89 ± 5 | 820 ± 27 | 110 ± 5 | 92 % ± 1 | 17.0 ± 0.5 | 19.9 ± 1.0 | 0 |
| t554-z32b12-prio | 30 | 67 % ± 9 | 33 % ± 9 | 2.7 ± 0.4 | 3.0 ± 0.9 | 88 ± 5 | 849 ± 17 | 108 ± 5 | 91 % ± 1 | 17.0 ± 0.7 | 20.3 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t554-z24b8-base semilla 77500: sprint → blue (5/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 95 de 95 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t554-z24b8-base: enemy:fireball=7 enemy:mob=11 env:inFire=2 env:onFire=8
- t554-z24b8-prio: enemy:fireball=5 enemy:mob=3 env:onFire=11
- t554-z32b12-base: enemy:fireball=49 enemy:mob=28 env:inFire=1 env:onFire=56 other(minecraft:small_fireball):onFire=1
- t554-z32b12-prio: enemy:fireball=52 enemy:mob=22 env:inFire=2 env:onFire=53

## Motivos de decisión (cambios registrados): COUNTERATTACK 20, COVER_AVAILABLE 28, ENGAGE 3229, FOCUS_FIRE 1216, FORMATION_HOLD 113, LOW_HEALTH_RETREAT 897, MORALE_SHAKEN 121, MORALE_WAVERING 32, NONE 455, OUTNUMBERED 3727, OUT_OF_RANGE 879, PAIR_BOUND 870, ROUTED_FLEE 8, SEEK_ENEMY 3154, SHOOT_AND_MOVE 563, STUCK 36, TARGET_PRIORITY 744, THREAT_MEMORY 25, TOO_CLOSE 44

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t554-z24b8-base - 36 % de las bajas azules ({enemy:fireball=7.0, enemy:mob=11.0, env:inFire=2.0, env:onFire=8.0})
- MUERTES QUE NO SON DEL ENEMIGO: t554-z24b8-prio - 58 % de las bajas azules ({enemy:fireball=5.0, enemy:mob=3.0, env:onFire=11.0})
- MUERTES QUE NO SON DEL ENEMIGO: t554-z32b12-base - 43 % de las bajas azules ({enemy:fireball=49.0, enemy:mob=28.0, env:inFire=1.0, env:onFire=56.0, other(minecraft:small_fireball):onFire=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t554-z32b12-prio - 43 % de las bajas azules ({enemy:fireball=52.0, enemy:mob=22.0, env:inFire=2.0, env:onFire=53.0})
