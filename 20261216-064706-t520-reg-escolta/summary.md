# Simulación Rally - lote 20261216-064706-t520-reg-escolta

Preset `t520-reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t520-frp-t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1159 ± 5 | 0 ± 0 | 93 % ± 1 | 20.4 ± 0.3 | 5.6 ± 0.1 | 0 |
| t520-frp-t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 688 ± 6 | 8 ± 2 | 82 % ± 1 | 24.2 ± 0.3 | 4.2 ± 0.2 | 0 |
| t520-frp-t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 851 ± 7 | 5 ± 1 | 87 % ± 1 | 19.7 ± 0.3 | 4.5 ± 0.2 | 0 |
| t520-frp-t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.9 ± 0.5 | 25 ± 1 | 102 ± 8 | 10 ± 3 | 0 % ± 0 | 11.9 ± 0.3 | 3.3 ± 0.2 | 0 |
| t520-frp-t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 90 ± 10 | 243 ± 11 | 61 ± 5 | 0 % ± 0 | 16.9 ± 2.0 | 12.3 ± 1.8 | 0 |
| t520-frp-t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 161 ± 13 | 759 ± 11 | 76 ± 10 | 0 % ± 0 | 15.4 ± 1.0 | 11.4 ± 1.5 | 0 |
| t520-frp-t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 23 ± 1 | 144 ± 0 | 9 ± 2 | 0 % ± 0 | 8.4 ± 0.1 | 4.6 ± 0.2 | 0 |
| t520-frp-t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 33 ± 2 | 240 ± 0 | 21 ± 2 | 0 % ± 0 | 8.0 ± 0.2 | 6.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t520-frp-t17-escolta-zombis-linea-defender semilla 69700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 1004, FORMATION_HOLD 875, LOW_HEALTH_RETREAT 31, MORALE_SHAKEN 108, MORALE_WAVERING 22, NONE 191, OUT_OF_RANGE 6, RALLIED 2, REFUSE_ATTACK 3, ROUTED_FLEE 5, SEEK_ENEMY 775, STUCK 8, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
