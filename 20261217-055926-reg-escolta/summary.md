# Simulación Rally - lote 20261217-055926-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1167 ± 5 | 0 ± 0 | 92 % ± 1 | 21.1 ± 0.3 | 6.3 ± 0.1 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 693 ± 7 | 8 ± 1 | 84 % ± 1 | 23.6 ± 0.2 | 4.0 ± 0.2 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 63 ± 2 | 851 ± 5 | 5 ± 1 | 88 % ± 1 | 19.8 ± 0.3 | 4.8 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.1 ± 0.8 | 35 ± 6 | 152 ± 32 | 16 ± 5 | 0 % ± 0 | 11.8 ± 0.5 | 3.8 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 90 ± 12 | 258 ± 11 | 60 ± 6 | 0 % ± 0 | 13.9 ± 1.2 | 10.6 ± 1.7 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.3 | 0.0 ± 0.0 | 193 ± 12 | 790 ± 18 | 105 ± 16 | 0 % ± 0 | 17.0 ± 0.8 | 18.0 ± 1.7 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 28 ± 2 | 144 ± 0 | 13 ± 2 | 0 % ± 0 | 7.5 ± 0.2 | 4.3 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 31 ± 2 | 240 ± 0 | 17 ± 2 | 0 % ± 0 | 8.5 ± 0.4 | 6.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 78300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=3
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): ENGAGE 1088, FORMATION_HOLD 868, LOW_HEALTH_RETREAT 53, MORALE_SHAKEN 159, MORALE_WAVERING 48, NONE 158, OUT_OF_RANGE 11, RALLIED 2, REFUSE_ATTACK 2, ROUTED_FLEE 18, SEEK_ENEMY 812, STUCK 12

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
