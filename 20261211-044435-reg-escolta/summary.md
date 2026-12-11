# Simulación Rally - lote 20261211-044435-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 65 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1175 ± 5 | 0 ± 0 | 95 % ± 0 | 17.6 ± 0.3 | 7.1 ± 0.2 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 668 ± 6 | 10 ± 2 | 84 % ± 1 | 22.3 ± 0.3 | 3.8 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 94 % ± 6 | 6 % ± 6 | 8.0 ± 0.0 | 0.1 ± 0.1 | 57 ± 4 | 788 ± 30 | 7 ± 2 | 89 % ± 1 | 17.6 ± 0.3 | 5.5 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.8 ± 0.8 | 30 ± 5 | 92 ± 13 | 13 ± 4 | 0 % ± 0 | 12.4 ± 0.4 | 3.3 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 92 ± 9 | 214 ± 13 | 59 ± 6 | 0 % ± 0 | 15.3 ± 1.4 | 11.2 ± 1.8 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 187 ± 13 | 784 ± 14 | 105 ± 9 | 0 % ± 0 | 16.3 ± 1.3 | 14.0 ± 1.1 | 0 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 1 | 144 ± 0 | 11 ± 1 | 0 % ± 0 | 8.1 ± 0.1 | 4.4 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 2 | 240 ± 0 | 19 ± 2 | 0 % ± 0 | 7.6 ± 0.4 | 6.4 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 61100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): ENGAGE 1157, FORMATION_HOLD 836, LOW_HEALTH_RETREAT 51, MORALE_SHAKEN 229, MORALE_WAVERING 43, NONE 185, RALLIED 4, REFUSE_ATTACK 1, ROUTED_FLEE 10, SEEK_ENEMY 829, STUCK 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
