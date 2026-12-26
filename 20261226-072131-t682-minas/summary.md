# Simulación Rally - lote 20261226-072131-t682-minas

Preset `t682-minas` · velocidad `sprint` · 49 corridas · 3 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=1}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t682-minas | 16 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 178 ± 5 | 27 ± 2 | 0 % ± 0 | 2.6 ± 0.1 | 3.2 ± 0.2 | 0 |
| t682-minas-off | 16 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 181 ± 3 | 25 ± 2 | 0 % ± 0 | 2.8 ± 0.1 | 3.3 ± 0.3 | 0 |
| t682-sin | 16 | 94 % ± 6 | 6 % ± 6 | 3.6 ± 0.3 | 0.2 ± 0.2 | 14 ± 1 | 194 ± 2 | 35 ± 5 | 0 % ± 0 | 2.9 ± 0.2 | 3.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t682-minas semilla 94300: sprint → blue (4/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 47 de 47 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t682-minas-off: env:explosion=8
- t682-sin: enemy:mob=4

## Motivos de decisión (cambios registrados): ENGAGE 223, LOW_HEALTH_RETREAT 43, MORALE_SHAKEN 56, MORALE_WAVERING 1, NONE 1, SEEK_ENEMY 10

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t682-minas-off - 100 % de las bajas azules ({env:explosion=8.0})
