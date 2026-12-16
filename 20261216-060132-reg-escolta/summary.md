# Simulación Rally - lote 20261216-060132-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1167 ± 7 | 0 ± 0 | 92 % ± 1 | 21.5 ± 0.4 | 6.3 ± 0.3 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 689 ± 5 | 13 ± 2 | 83 % ± 2 | 24.1 ± 0.3 | 3.8 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 94 % ± 6 | 6 % ± 6 | 8.0 ± 0.0 | 0.3 ± 0.3 | 60 ± 3 | 841 ± 14 | 4 ± 1 | 87 % ± 1 | 20.1 ± 0.3 | 4.7 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 56 % ± 6 | 44 % ± 6 | 8.0 ± 0.0 | 4.8 ± 1.3 | 36 ± 7 | 110 ± 20 | 16 ± 4 | 0 % ± 0 | 12.2 ± 0.5 | 3.5 ± 0.3 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 93 ± 10 | 254 ± 14 | 55 ± 5 | 0 % ± 0 | 14.2 ± 1.0 | 10.8 ± 1.8 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 193 ± 10 | 803 ± 21 | 108 ± 9 | 0 % ± 0 | 17.1 ± 1.3 | 14.9 ± 1.3 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 1 | 144 ± 0 | 11 ± 2 | 0 % ± 0 | 8.6 ± 0.2 | 4.3 ± 0.3 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 33 ± 2 | 240 ± 0 | 20 ± 2 | 0 % ± 0 | 7.6 ± 0.2 | 6.4 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 69100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): ENGAGE 1090, FORMATION_HOLD 857, LOW_HEALTH_RETREAT 50, MORALE_SHAKEN 146, MORALE_WAVERING 16, NONE 189, OUT_OF_RANGE 3, RALLIED 1, ROUTED_FLEE 1, SEEK_ENEMY 872, STUCK 13, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
