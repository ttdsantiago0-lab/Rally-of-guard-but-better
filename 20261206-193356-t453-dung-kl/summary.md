# Simulación Rally - lote 20261206-193356-t453-dung-kl

Preset `t453-dung-kl` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t453-dung-ac-v24 | 30 | 90 % ± 4 | 10 % ± 4 | 4.0 ± 0.0 | 0.3 ± 0.1 | 68 ± 11 | 630 ± 4 | 104 ± 1 | 82 % ± 1 | 11.9 ± 0.4 | 8.8 ± 0.6 | 0 |
| t453-dung-ac-v24-kl | 30 | 93 % ± 3 | 7 % ± 3 | 3.9 ± 0.1 | 0.2 ± 0.1 | 63 ± 10 | 631 ± 4 | 108 ± 2 | 82 % ± 1 | 10.3 ± 0.8 | 8.9 ± 0.8 | 0 |
| t453-dung-nada-v24 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 22 ± 0 | 659 ± 2 | 103 ± 0 | 93 % ± 1 | 10.4 ± 0.3 | 10.5 ± 0.4 | 0 |
| t453-dung-nada-v24-kl | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 21 ± 0 | 658 ± 2 | 103 ± 0 | 93 % ± 1 | 10.1 ± 0.4 | 10.2 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t453-dung-ac-v24 semilla 52100: sprint → blue (4/0 vivos), normal → draw (4/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t453-dung-ac-v24: enemy:mob=120
- t453-dung-ac-v24-kl: enemy:mob=123
- t453-dung-nada-v24: enemy:mob=120
- t453-dung-nada-v24-kl: enemy:mob=120

## Motivos de decisión (cambios registrados): ENGAGE 1213, LOW_HEALTH_RETREAT 373, NONE 6, OUT_OF_RANGE 59, SEEK_ENEMY 14, TOO_CLOSE 259

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t453-dung-ac-v24: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
