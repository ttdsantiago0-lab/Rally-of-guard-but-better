# Simulación Rally - lote 20261203-160013-t374-lux-curva

Preset `t374-lux-curva` · velocidad `sprint` · 151 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t374-lux-b2 | 30 | 8 % ± 3 | 92 % ± 3 | 0.2 ± 0.1 | 1.0 ± 0.0 | 261 ± 6 | 924 ± 27 | 214 ± 3 | 0 % ± 0 | 9.4 ± 0.3 | 4.8 ± 0.2 | 5 |
| t374-lux-b4 | 29 | 33 % ± 4 | 67 % ± 4 | 1.2 ± 0.2 | 1.0 ± 0.0 | 289 ± 3 | 1386 ± 39 | 410 ± 6 | 0 % ± 0 | 10.2 ± 0.4 | 7.2 ± 0.3 | 9 |
| t374-lux-b8 | 27 | 48 % ± 2 | 52 % ± 2 | 4.3 ± 0.4 | 1.0 ± 0.0 | 300 ± 0 | 1713 ± 41 | 809 ± 16 | 0 % ± 0 | 11.5 ± 0.5 | 8.8 ± 0.4 | 15 |
| t374-lux-b6 | 29 | 38 % ± 4 | 62 % ± 4 | 2.6 ± 0.3 | 1.0 ± 0.0 | 293 ± 3 | 1577 ± 34 | 606 ± 10 | 0 % ± 0 | 10.5 ± 0.5 | 7.7 ± 0.4 | 5 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t374-lux-b2 semilla 38400: sprint → draw (2/1 vivos), normal → draw (2/1 vivos)
- t374-lux-b2 semilla 46177: sprint → red (0/1 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 72 de 72 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t374-lux-b2: enemy:mob=42 env:onFire=13
- t374-lux-b4: enemy:explosion.player=1 enemy:mob=59 env:inFire=1 env:onFire=20
- t374-lux-b8: enemy:explosion.player=3 enemy:mob=68 env:onFire=29
- t374-lux-b6: enemy:explosion.player=3 enemy:mob=73 env:onFire=24

## Motivos de decisión (cambios registrados): ENGAGE 4905, LOW_HEALTH_RETREAT 2988, NONE 680, SEEK_ENEMY 2840, STUCK 3054

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t374-lux-b2 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t374-lux-b6 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t374-lux-b4 - 9 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t374-lux-b8 - 15 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t374-lux-b4: 19/29 corridas llegaron al tope de tiempo
- t374-lux-b8: 26/27 corridas llegaron al tope de tiempo
- t374-lux-b6: 22/29 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t374-lux-b2 - 24 % de las bajas azules ({enemy:mob=42.0, env:onFire=13.0})
- MUERTES QUE NO SON DEL ENEMIGO: t374-lux-b4 - 26 % de las bajas azules ({enemy:explosion.player=1.0, enemy:mob=59.0, env:inFire=1.0, env:onFire=20.0})
- MUERTES QUE NO SON DEL ENEMIGO: t374-lux-b8 - 29 % de las bajas azules ({enemy:explosion.player=3.0, enemy:mob=68.0, env:onFire=29.0})
- MUERTES QUE NO SON DEL ENEMIGO: t374-lux-b6 - 24 % de las bajas azules ({enemy:explosion.player=3.0, enemy:mob=73.0, env:onFire=24.0})
