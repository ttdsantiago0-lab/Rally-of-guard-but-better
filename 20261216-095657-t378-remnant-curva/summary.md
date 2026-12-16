# Simulación Rally - lote 20261216-095657-t378-remnant-curva

Preset `t378-remnant-curva` · velocidad `sprint` · 143 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t378-rem-b2 | 30 | 93 % ± 5 | 7 % ± 5 | 1.9 ± 0.1 | 0.1 ± 0.0 | 83 ± 3 | 489 ± 6 | 110 ± 4 | 0 % ± 0 | 7.0 ± 0.2 | 3.0 ± 0.3 | 1 |
| t378-rem-b4 | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 65 ± 1 | 483 ± 1 | 135 ± 5 | 0 % ± 0 | 6.5 ± 0.2 | 3.1 ± 0.1 | 1 |
| t378-rem-b6 | 28 | 100 % ± 0 | 0 % ± 0 | 5.9 ± 0.1 | 0.0 ± 0.0 | 64 ± 0 | 481 ± 1 | 175 ± 6 | 0 % ± 0 | 6.4 ± 0.2 | 3.0 ± 0.2 | 7 |
| t378-rem-b8 | 23 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 63 ± 0 | 481 ± 1 | 249 ± 6 | 0 % ± 0 | 6.7 ± 0.2 | 3.4 ± 0.1 | 22 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t378-rem-b2 semilla 74300: sprint → draw (1/1 vivos), normal → blue (1/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 109 de 109 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t378-rem-b2: enemy:indirectMagic=1 enemy:mob=3
- t378-rem-b4: enemy:indirectMagic=2 enemy:mob=2
- t378-rem-b6: enemy:indirectMagic=2 enemy:mob=2
- t378-rem-b8: enemy:mob=8

## Motivos de decisión (cambios registrados): ENGAGE 1836, LOW_HEALTH_RETREAT 876, NONE 8, SEEK_ENEMY 560, STUCK 680

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t378-rem-b2 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t378-rem-b8 - 22 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t378-rem-b6 - 7 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t378-rem-b4 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
