# Simulación Rally - lote 20261215-090943-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1178 ± 5 | 0 ± 0 | 92 % ± 1 | 20.8 ± 0.3 | 6.0 ± 0.3 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 688 ± 6 | 7 ± 2 | 82 % ± 1 | 23.6 ± 0.3 | 4.0 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 849 ± 6 | 6 ± 1 | 87 % ± 1 | 20.3 ± 0.3 | 4.6 ± 0.1 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 6.3 ± 0.7 | 38 ± 7 | 133 ± 21 | 16 ± 6 | 0 % ± 0 | 12.2 ± 0.3 | 3.4 ± 0.3 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 94 % ± 6 | 6 % ± 6 | 7.8 ± 0.2 | 0.1 ± 0.1 | 105 ± 12 | 225 ± 15 | 63 ± 9 | 0 % ± 0 | 15.4 ± 1.5 | 13.3 ± 1.4 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 183 ± 8 | 783 ± 16 | 92 ± 7 | 0 % ± 0 | 16.3 ± 1.2 | 13.4 ± 1.0 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 2 | 144 ± 0 | 9 ± 1 | 0 % ± 0 | 8.2 ± 0.3 | 5.0 ± 0.3 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 34 ± 1 | 240 ± 0 | 19 ± 3 | 0 % ± 0 | 8.2 ± 0.1 | 6.5 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 63100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=2

## Motivos de decisión (cambios registrados): ENGAGE 1141, FORMATION_HOLD 870, LOW_HEALTH_RETREAT 41, MORALE_SHAKEN 210, MORALE_WAVERING 39, NONE 206, OUT_OF_RANGE 5, RALLIED 6, REFUSE_ATTACK 4, ROUTED_FLEE 12, SEEK_ENEMY 841, STUCK 15

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
