# Simulación Rally - lote 20261218-172942-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1171 ± 6 | 0 ± 0 | 91 % ± 1 | 21.6 ± 0.3 | 6.7 ± 0.4 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 699 ± 5 | 9 ± 2 | 84 % ± 1 | 23.7 ± 0.3 | 3.7 ± 0.2 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 94 % ± 6 | 6 % ± 6 | 8.0 ± 0.0 | 0.3 ± 0.3 | 63 ± 2 | 842 ± 14 | 5 ± 1 | 85 % ± 1 | 20.0 ± 0.3 | 5.2 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.8 ± 1.4 | 38 ± 7 | 119 ± 23 | 19 ± 6 | 0 % ± 0 | 13.0 ± 0.5 | 3.9 ± 0.4 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 83 ± 5 | 224 ± 12 | 62 ± 6 | 0 % ± 0 | 13.2 ± 0.8 | 9.4 ± 1.0 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 178 ± 16 | 772 ± 8 | 99 ± 12 | 0 % ± 0 | 15.9 ± 1.2 | 13.2 ± 1.7 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 23 ± 1 | 144 ± 0 | 8 ± 1 | 0 % ± 0 | 8.1 ± 0.2 | 5.0 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 34 ± 1 | 240 ± 0 | 18 ± 2 | 0 % ± 0 | 7.9 ± 0.4 | 6.3 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 80500: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1

## Motivos de decisión (cambios registrados): ENGAGE 1079, FORMATION_HOLD 873, LOW_HEALTH_RETREAT 37, MORALE_SHAKEN 132, MORALE_WAVERING 17, NONE 170, OUT_OF_RANGE 4, RALLIED 1, REFUSE_ATTACK 1, ROUTED_FLEE 7, SEEK_ENEMY 866, STUCK 8

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
