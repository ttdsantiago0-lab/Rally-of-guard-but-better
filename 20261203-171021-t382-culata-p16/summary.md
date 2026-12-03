# Simulación Rally - lote 20261203-171021-t382-culata-p16

Preset `t382-culata-p16` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t382-p16-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.7 ± 0.5 | 7 ± 0 | 120 ± 10 | 186 ± 1 | 0 % ± 0 | 20.3 ± 0.2 | 3.7 ± 0.2 | 0 |
| t382-p16-buttraw | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.6 ± 0.5 | 7 ± 0 | 113 ± 10 | 188 ± 1 | 0 % ± 0 | 20.0 ± 0.2 | 3.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t382-p16-base semilla 39200: sprint → red (0/7 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t382-p16-base: enemy:scguns.bullet.annihilated=44 enemy:scguns.bullet.decimated=51 enemy:scguns.bullet.eliminated=46 enemy:scguns.bullet.executed=51 enemy:scguns.bullet.killed=48
- t382-p16-buttraw: enemy:scguns.bullet.annihilated=53 enemy:scguns.bullet.decimated=33 enemy:scguns.bullet.eliminated=58 enemy:scguns.bullet.executed=40 enemy:scguns.bullet.killed=56

## Motivos de decisión (cambios registrados): ENGAGE 483, LOW_HEALTH_RETREAT 123, NONE 1, SEEK_ENEMY 8

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
