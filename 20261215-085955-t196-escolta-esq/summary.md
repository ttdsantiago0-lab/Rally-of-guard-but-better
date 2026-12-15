# Simulación Rally - lote 20261215-085955-t196-escolta-esq

Preset `t196-escolta-esq` · velocidad `sprint` · 31 corridas · 1 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-esqueletos-escudo-defender | 30 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.0 ± 0.5 | 36 ± 3 | 119 ± 10 | 16 ± 2 | 0 % ± 0 | 11.8 ± 0.2 | 3.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-esqueletos-escudo-defender semilla 62400: sprint → draw (8/7 vivos), normal → draw (8/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 30 de 30 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 330, FORMATION_HOLD 264, LOW_HEALTH_RETREAT 1, MORALE_SHAKEN 1, SEEK_ENEMY 390, STUCK 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
