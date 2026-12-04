# Simulación Rally - lote 20261204-122937-t388-lux-sync

Preset `t388-lux-sync` · velocidad `sprint` · 102 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t388-lux-a16-def | 30 | 50 % ± 0 | 50 % ± 0 | 13.2 ± 0.5 | 1.0 ± 0.0 | 300 ± 0 | 1434 ± 22 | 298 ± 26 | 67 % ± 1 | 21.2 ± 0.3 | 11.4 ± 0.3 | 3 |
| t388-lux-a16-sync | 28 | 50 % ± 0 | 50 % ± 0 | 12.4 ± 0.4 | 1.0 ± 0.0 | 300 ± 0 | 1031 ± 21 | 337 ± 28 | 61 % ± 1 | 21.5 ± 0.5 | 11.5 ± 0.6 | 6 |
| t388-lux-a16-off | 29 | 50 % ± 0 | 50 % ± 0 | 12.8 ± 0.5 | 1.0 ± 0.0 | 300 ± 0 | 1452 ± 16 | 328 ± 31 | 68 % ± 1 | 21.2 ± 0.3 | 11.4 ± 0.4 | 5 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t388-lux-a16-def semilla 39800: sprint → draw (14/1 vivos), normal → draw (16/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 87 de 87 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t388-lux-a16-def: enemy:explosion.player=43 enemy:mob=21 env:hotFloor=2 env:inFire=1 env:onFire=17
- t388-lux-a16-sync: enemy:explosion.player=52 enemy:mob=24 env:explosion=2 env:inFire=3 env:onFire=19
- t388-lux-a16-off: enemy:explosion.player=54 enemy:mob=22 env:hotFloor=1 env:inFire=3 env:onFire=14

## Motivos de decisión (cambios registrados): ENGAGE 14576, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 1045, NONE 5498, OUT_OF_RANGE 3333, SEEK_ENEMY 11388, STUCK 457, TOO_CLOSE 166

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t388-lux-a16-off - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t388-lux-a16-def - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t388-lux-a16-sync - 6 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t388-lux-a16-def: 30/30 corridas llegaron al tope de tiempo
- t388-lux-a16-sync: 28/28 corridas llegaron al tope de tiempo
- t388-lux-a16-off: 29/29 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t388-lux-a16-def - 24 % de las bajas azules ({enemy:explosion.player=43.0, enemy:mob=21.0, env:hotFloor=2.0, env:inFire=1.0, env:onFire=17.0})
- MUERTES QUE NO SON DEL ENEMIGO: t388-lux-a16-sync - 24 % de las bajas azules ({enemy:explosion.player=52.0, enemy:mob=24.0, env:explosion=2.0, env:inFire=3.0, env:onFire=19.0})
- MUERTES QUE NO SON DEL ENEMIGO: t388-lux-a16-off - 19 % de las bajas azules ({enemy:explosion.player=54.0, enemy:mob=22.0, env:hotFloor=1.0, env:inFire=3.0, env:onFire=14.0})
