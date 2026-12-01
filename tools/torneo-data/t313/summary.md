# Simulación Rally - lote 20261201-002310-t313-caido-puesto

Preset `t313-caido-puesto` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t313-vind-utilitaria-ign | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 9 ± 2 | 17 ± 3 | 13 % ± 6 | 7.9 ± 0.6 | 5.2 ± 0.8 | 0 |
| t313-vind-moralista-ign | 30 | 50 % ± 0 | 50 % ± 0 | 3.8 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 8 ± 2 | 22 ± 5 | 10 % ± 6 | 7.4 ± 0.2 | 5.4 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t313-vind-utilitaria-ign semilla 31300: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t313-vind-moralista-ign: env:inWall=5

## Motivos de decisión (cambios registrados): INSTRUCTION 244, ORDER_OVERRIDE 244

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t313-vind-utilitaria-ign: 30/30 corridas llegaron al tope de tiempo
- t313-vind-moralista-ign: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t313-vind-moralista-ign - 100 % de las bajas azules ({env:inWall=5.0})
