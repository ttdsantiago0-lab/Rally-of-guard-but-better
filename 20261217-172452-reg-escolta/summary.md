# Simulación Rally - lote 20261217-172452-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1174 ± 8 | 0 ± 0 | 93 % ± 1 | 21.0 ± 0.2 | 6.4 ± 0.3 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 688 ± 7 | 11 ± 1 | 81 % ± 2 | 24.6 ± 0.3 | 3.9 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 63 ± 2 | 847 ± 7 | 5 ± 1 | 87 % ± 1 | 19.6 ± 0.3 | 4.5 ± 0.1 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 6.6 ± 0.7 | 26 ± 3 | 104 ± 21 | 11 ± 2 | 0 % ± 0 | 12.2 ± 0.6 | 3.2 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 85 ± 10 | 227 ± 8 | 61 ± 6 | 0 % ± 0 | 13.3 ± 0.9 | 9.5 ± 1.4 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 169 ± 10 | 788 ± 13 | 101 ± 11 | 0 % ± 0 | 17.9 ± 2.7 | 14.2 ± 1.9 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 23 ± 2 | 144 ± 0 | 10 ± 1 | 0 % ± 0 | 8.3 ± 0.1 | 4.7 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 33 ± 2 | 240 ± 0 | 21 ± 3 | 0 % ± 0 | 8.6 ± 0.4 | 6.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 78800: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 1014, FORMATION_HOLD 880, LOW_HEALTH_RETREAT 33, MORALE_SHAKEN 114, MORALE_WAVERING 5, NONE 179, OUT_OF_RANGE 12, RALLIED 1, REFUSE_ATTACK 2, ROUTED_FLEE 2, SEEK_ENEMY 784, STUCK 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
