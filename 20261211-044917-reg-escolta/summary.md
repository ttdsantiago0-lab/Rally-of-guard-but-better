# Simulación Rally - lote 20261211-044917-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 68 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1159 ± 7 | 0 ± 0 | 93 % ± 1 | 20.6 ± 0.2 | 6.0 ± 0.2 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 679 ± 8 | 6 ± 1 | 83 % ± 2 | 24.4 ± 0.3 | 3.8 ± 0.2 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 63 ± 2 | 828 ± 9 | 4 ± 1 | 87 % ± 1 | 20.1 ± 0.3 | 4.7 ± 0.1 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 6.0 ± 0.8 | 30 ± 5 | 109 ± 12 | 11 ± 2 | 0 % ± 0 | 12.5 ± 0.7 | 3.6 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 88 % ± 8 | 13 % ± 8 | 7.3 ± 0.4 | 0.5 ± 0.4 | 96 ± 20 | 214 ± 15 | 77 ± 16 | 0 % ± 0 | 11.8 ± 0.5 | 11.1 ± 3.1 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 179 ± 8 | 796 ± 22 | 97 ± 10 | 0 % ± 0 | 15.2 ± 1.4 | 14.4 ± 1.1 | 3 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 1 | 144 ± 0 | 11 ± 2 | 0 % ± 0 | 7.8 ± 0.2 | 4.6 ± 0.3 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 32 ± 2 | 240 ± 0 | 22 ± 3 | 0 % ± 0 | 8.1 ± 0.2 | 6.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 61200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=6
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): ENGAGE 1289, FORMATION_HOLD 889, LOW_HEALTH_RETREAT 48, MORALE_SHAKEN 218, MORALE_WAVERING 48, NONE 233, OUT_OF_RANGE 7, RALLIED 5, REFUSE_ATTACK 1, ROUTED_FLEE 20, SEEK_ENEMY 899, STUCK 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t19-testudo-mezcla-escudo-testudocarga - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
