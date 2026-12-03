# Simulación Rally - lote 20261203-155950-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 94 % ± 6 | 6 % ± 6 | 8.0 ± 0.0 | 0.3 ± 0.3 | 65 ± 0 | 1164 ± 8 | 0 ± 0 | 92 % ± 1 | 20.1 ± 0.4 | 7.1 ± 0.4 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 678 ± 6 | 14 ± 1 | 85 % ± 1 | 22.1 ± 0.2 | 4.6 ± 0.3 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 842 ± 7 | 8 ± 2 | 87 % ± 1 | 19.5 ± 0.2 | 5.1 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.3 ± 1.1 | 39 ± 7 | 110 ± 11 | 12 ± 2 | 0 % ± 0 | 12.3 ± 0.2 | 3.6 ± 0.3 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 94 % ± 6 | 6 % ± 6 | 7.8 ± 0.2 | 0.1 ± 0.1 | 94 ± 16 | 236 ± 10 | 69 ± 13 | 0 % ± 0 | 12.7 ± 1.1 | 9.7 ± 1.8 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 189 ± 23 | 794 ± 17 | 92 ± 8 | 0 % ± 0 | 17.4 ± 1.2 | 16.1 ± 2.0 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 1 | 144 ± 0 | 9 ± 1 | 0 % ± 0 | 8.2 ± 0.2 | 4.5 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 34 ± 2 | 240 ± 0 | 19 ± 3 | 0 % ± 0 | 8.0 ± 0.2 | 5.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 38300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=2

## Motivos de decisión (cambios registrados): ENGAGE 1155, FORMATION_HOLD 895, LOW_HEALTH_RETREAT 53, MORALE_SHAKEN 167, MORALE_WAVERING 34, NONE 183, OUT_OF_RANGE 6, RALLIED 2, REFUSE_ATTACK 13, ROUTED_FLEE 17, SEEK_ENEMY 884, STUCK 10, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
