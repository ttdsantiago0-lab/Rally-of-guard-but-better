# Simulación Rally - lote 20261203-164645-t380-lux-arcos

Preset `t380-lux-arcos` · velocidad `sprint` · 131 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t380-lux-a4 | 30 | 50 % ± 0 | 50 % ± 0 | 2.7 ± 0.1 | 1.0 ± 0.0 | 300 ± 0 | 1033 ± 14 | 103 ± 10 | 75 % ± 1 | 21.9 ± 0.5 | 14.8 ± 0.6 | 1 |
| t380-lux-a8 | 30 | 50 % ± 0 | 50 % ± 0 | 5.7 ± 0.3 | 1.0 ± 0.0 | 300 ± 0 | 1225 ± 19 | 177 ± 14 | 70 % ± 1 | 21.3 ± 0.3 | 11.9 ± 0.3 | 2 |
| t380-lux-a12 | 29 | 50 % ± 0 | 50 % ± 0 | 9.5 ± 0.3 | 1.0 ± 0.0 | 300 ± 0 | 1350 ± 21 | 231 ± 21 | 68 % ± 1 | 21.2 ± 0.2 | 11.5 ± 0.3 | 4 |
| t380-lux-a16 | 30 | 50 % ± 0 | 50 % ± 0 | 13.1 ± 0.3 | 1.0 ± 0.0 | 300 ± 0 | 1427 ± 17 | 267 ± 19 | 67 % ± 1 | 21.7 ± 0.4 | 11.5 ± 0.5 | 4 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t380-lux-a4 semilla 39000: sprint → draw (1/1 vivos), normal → draw (2/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t380-lux-a4: enemy:explosion.player=16 enemy:mob=16 env:hotFloor=1 env:onFire=6
- t380-lux-a8: enemy:explosion.player=30 enemy:mob=21 env:hotFloor=1 env:inFire=5 env:onFire=11
- t380-lux-a12: enemy:explosion.player=37 enemy:mob=22 env:hotFloor=1 env:inFire=3 env:onFire=9
- t380-lux-a16: enemy:explosion.player=47 enemy:mob=19 env:hotFloor=3 env:inFire=5 env:onFire=13

## Motivos de decisión (cambios registrados): ENGAGE 12024, FORMATION_HOLD 2, LOW_HEALTH_RETREAT 819, NONE 4715, OUT_OF_RANGE 2680, SEEK_ENEMY 9291, STUCK 167, TOO_CLOSE 146

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t380-lux-a16 - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t380-lux-a12 - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t380-lux-a8 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t380-lux-a4 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t380-lux-a4: 30/30 corridas llegaron al tope de tiempo
- t380-lux-a8: 30/30 corridas llegaron al tope de tiempo
- t380-lux-a12: 29/29 corridas llegaron al tope de tiempo
- t380-lux-a16: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t380-lux-a4 - 18 % de las bajas azules ({enemy:explosion.player=16.0, enemy:mob=16.0, env:hotFloor=1.0, env:onFire=6.0})
- MUERTES QUE NO SON DEL ENEMIGO: t380-lux-a8 - 25 % de las bajas azules ({enemy:explosion.player=30.0, enemy:mob=21.0, env:hotFloor=1.0, env:inFire=5.0, env:onFire=11.0})
- MUERTES QUE NO SON DEL ENEMIGO: t380-lux-a12 - 18 % de las bajas azules ({enemy:explosion.player=37.0, enemy:mob=22.0, env:hotFloor=1.0, env:inFire=3.0, env:onFire=9.0})
- MUERTES QUE NO SON DEL ENEMIGO: t380-lux-a16 - 24 % de las bajas azules ({enemy:explosion.player=47.0, enemy:mob=19.0, env:hotFloor=3.0, env:inFire=5.0, env:onFire=13.0})
