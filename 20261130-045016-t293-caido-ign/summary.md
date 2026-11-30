# Simulación Rally - lote 20261130-045016-t293-caido-ign

Preset `t293-caido-ign` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t293-vind-utilitaria | 30 | 50 % ± 0 | 50 % ± 0 | 3.1 ± 0.1 | 7.9 ± 0.0 | 120 ± 0 | 10 ± 2 | 111 ± 16 | 10 % ± 6 | 8.8 ± 0.4 | 4.6 ± 0.7 | 0 |
| t293-vind-utilitaria-ign | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 7.9 ± 0.1 | 120 ± 0 | 9 ± 3 | 18 ± 3 | 10 % ± 5 | 7.4 ± 0.1 | 4.7 ± 0.5 | 0 |
| t293-vind-moralista | 30 | 50 % ± 0 | 50 % ± 0 | 3.1 ± 0.1 | 7.9 ± 0.0 | 120 ± 0 | 10 ± 2 | 105 ± 15 | 3 % ± 3 | 8.0 ± 0.1 | 2.9 ± 0.3 | 0 |
| t293-vind-moralista-ign | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 7.9 ± 0.0 | 120 ± 0 | 13 ± 3 | 21 ± 3 | 10 % ± 6 | 7.3 ± 0.2 | 5.4 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t293-vind-utilitaria semilla 29500: sprint → draw (3/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t293-vind-utilitaria: enemy:mob=26
- t293-vind-moralista: enemy:mob=25 env:inWall=1
- t293-vind-moralista-ign: env:inWall=1

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 484

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t293-vind-utilitaria: 30/30 corridas llegaron al tope de tiempo
- t293-vind-utilitaria-ign: 30/30 corridas llegaron al tope de tiempo
- t293-vind-moralista: 30/30 corridas llegaron al tope de tiempo
- t293-vind-moralista-ign: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t293-vind-moralista-ign - 100 % de las bajas azules ({env:inWall=1.0})
