# Simulación Rally - lote 20261226-063250-t680-minas

Preset `t680-minas` · velocidad `sprint` · 25 corridas · 3 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=1}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t680-minas | 8 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 178 ± 5 | 30 ± 2 | 0 % ± 0 | 2.7 ± 0.1 | 2.8 ± 0.1 | 0 |
| t680-sin | 8 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.3 | 0.0 ± 0.0 | 14 ± 2 | 194 ± 5 | 32 ± 7 | 0 % ± 0 | 2.9 ± 0.3 | 3.7 ± 0.6 | 0 |
| t680-off | 8 | 88 % ± 13 | 13 % ± 13 | 3.4 ± 0.5 | 0.6 ± 0.6 | 14 ± 1 | 190 ± 3 | 37 ± 8 | 0 % ± 0 | 3.0 ± 0.2 | 3.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t680-minas semilla 94300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 23 de 23 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t680-minas: env:explosion=3
- t680-off: enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 117, LOW_HEALTH_RETREAT 27, MORALE_SHAKEN 36, MORALE_WAVERING 1, ROUTED_FLEE 1, SEEK_ENEMY 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t680-minas - 100 % de las bajas azules ({env:explosion=3.0})
