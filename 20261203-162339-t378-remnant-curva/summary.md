# Simulación Rally - lote 20261203-162339-t378-remnant-curva

Preset `t378-remnant-curva` · velocidad `sprint` · 143 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t378-rem-b2 | 30 | 83 % ± 7 | 17 % ± 7 | 1.6 ± 0.1 | 0.2 ± 0.1 | 81 ± 3 | 479 ± 6 | 107 ± 6 | 0 % ± 0 | 6.8 ± 0.4 | 2.3 ± 0.2 | 0 |
| t378-rem-b4 | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 65 ± 1 | 483 ± 1 | 133 ± 5 | 0 % ± 0 | 6.7 ± 0.2 | 3.3 ± 0.2 | 1 |
| t378-rem-b6 | 28 | 100 % ± 0 | 0 % ± 0 | 5.9 ± 0.1 | 0.0 ± 0.0 | 64 ± 1 | 482 ± 1 | 185 ± 6 | 0 % ± 0 | 6.5 ± 0.2 | 3.2 ± 0.2 | 9 |
| t378-rem-b8 | 22 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 64 ± 0 | 481 ± 0 | 241 ± 7 | 0 % ± 0 | 6.4 ± 0.2 | 3.0 ± 0.2 | 22 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t378-rem-b2 semilla 38800: sprint → blue (2/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 105 de 105 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t378-rem-b2: enemy:indirectMagic=4 enemy:mob=9
- t378-rem-b4: enemy:indirectMagic=4 enemy:mob=2
- t378-rem-b6: enemy:indirectMagic=1 enemy:mob=3
- t378-rem-b8: enemy:indirectMagic=2 enemy:mob=4

## Motivos de decisión (cambios registrados): ENGAGE 1783, LOW_HEALTH_RETREAT 856, NONE 4, SEEK_ENEMY 447, STUCK 753

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t378-rem-b6 - 9 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t378-rem-b8 - 22 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t378-rem-b4 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
