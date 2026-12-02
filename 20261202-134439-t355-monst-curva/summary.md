# Simulación Rally - lote 20261202-134439-t355-monst-curva

Preset `t355-monst-curva` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t355-monst-b3 | 30 | 100 % ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 0.0 ± 0.0 | 91 ± 2 | 610 ± 3 | 141 ± 4 | 0 % ± 0 | 9.7 ± 0.2 | 5.8 ± 0.2 | 0 |
| t355-monst-b4 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 74 ± 1 | 605 ± 1 | 147 ± 4 | 0 % ± 0 | 9.3 ± 0.2 | 5.7 ± 0.2 | 0 |
| t355-monst-b6 | 30 | 100 % ± 0 | 0 % ± 0 | 5.9 ± 0.1 | 0.0 ± 0.0 | 67 ± 1 | 604 ± 1 | 178 ± 6 | 0 % ± 0 | 9.3 ± 0.2 | 5.5 ± 0.2 | 0 |
| t355-monst-b8 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 61 ± 1 | 605 ± 2 | 188 ± 4 | 0 % ± 0 | 8.8 ± 0.2 | 5.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t355-monst-b3 semilla 36000: sprint → blue (3/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t355-monst-b6: enemy:mob=3 env:onFire=1
- t355-monst-b8: env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 1082, LOW_HEALTH_RETREAT 849, NONE 15, SEEK_ENEMY 505, STUCK 27

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t355-monst-b6 - 25 % de las bajas azules ({enemy:mob=3.0, env:onFire=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t355-monst-b8 - 100 % de las bajas azules ({env:onFire=1.0})
