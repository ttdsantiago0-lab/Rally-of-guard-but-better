# Simulación Rally - lote 20261226-184607-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1169 ± 3 | 0 ± 0 | 92 % ± 1 | 21.3 ± 0.4 | 6.5 ± 0.2 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 694 ± 7 | 8 ± 1 | 84 % ± 2 | 24.0 ± 0.3 | 3.9 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 851 ± 11 | 6 ± 1 | 87 % ± 1 | 20.0 ± 0.3 | 5.0 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 4.1 ± 1.0 | 45 ± 8 | 148 ± 23 | 23 ± 6 | 0 % ± 0 | 11.7 ± 0.6 | 3.8 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.4 | 0.0 ± 0.0 | 96 ± 8 | 252 ± 6 | 71 ± 9 | 0 % ± 0 | 14.0 ± 1.1 | 11.3 ± 1.4 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 190 ± 24 | 781 ± 32 | 90 ± 7 | 0 % ± 0 | 17.9 ± 0.9 | 14.3 ± 1.3 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 2 | 144 ± 0 | 10 ± 1 | 0 % ± 0 | 8.3 ± 0.3 | 4.8 ± 0.4 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 33 ± 2 | 240 ± 0 | 17 ± 3 | 0 % ± 0 | 8.1 ± 0.2 | 6.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 93100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=4

## Motivos de decisión (cambios registrados): ENGAGE 1044, FORMATION_HOLD 857, LOW_HEALTH_RETREAT 44, MORALE_SHAKEN 98, MORALE_WAVERING 28, NONE 174, OUT_OF_RANGE 8, REFUSE_ATTACK 2, ROUTED_FLEE 8, SEEK_ENEMY 819, STUCK 10

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
