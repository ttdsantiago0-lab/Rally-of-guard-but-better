# Simulación Rally - lote 20261203-151322-t371-harb-curva

Preset `t371-harb-curva` · velocidad `sprint` · 129 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t371-harb-b3 | 30 | 100 % ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 0.0 ± 0.0 | 70 ± 1 | 526 ± 3 | 44 ± 3 | 0 % ± 0 | 7.0 ± 0.3 | 3.7 ± 0.4 | 0 |
| t371-harb-b4 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 68 ± 2 | 522 ± 4 | 46 ± 4 | 0 % ± 0 | 6.9 ± 0.2 | 3.0 ± 0.2 | 2 |
| t371-harb-b6 | 30 | 100 % ± 0 | 0 % ± 0 | 6.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 1 | 516 ± 2 | 60 ± 6 | 0 % ± 0 | 8.0 ± 0.3 | 3.5 ± 0.2 | 5 |
| t371-harb-b2 | 29 | 100 % ± 0 | 0 % ± 0 | 2.0 ± 0.0 | 0.0 ± 0.0 | 81 ± 2 | 548 ± 5 | 46 ± 3 | 0 % ± 0 | 5.8 ± 0.2 | 2.6 ± 0.2 | 2 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t371-harb-b2 semilla 38000: sprint → draw (2/1 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t371-harb-b2: env:wither=1

## Motivos de decisión (cambios registrados): ENGAGE 765, LOW_HEALTH_RETREAT 177, NONE 2, SEEK_ENEMY 114, STUCK 183

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t371-harb-b2 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t371-harb-b4 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t371-harb-b6 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t371-harb-b2 - 100 % de las bajas azules ({env:wither=1.0})
