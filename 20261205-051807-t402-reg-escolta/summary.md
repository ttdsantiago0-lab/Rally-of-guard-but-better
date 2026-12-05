# Simulación Rally - lote 20261205-051807-t402-reg-escolta

Preset `t402-reg-escolta` · velocidad `sprint` · 66 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t402-q-t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1167 ± 5 | 0 ± 0 | 92 % ± 1 | 21.3 ± 0.3 | 6.1 ± 0.3 | 0 |
| t402-q-t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 677 ± 9 | 10 ± 2 | 81 % ± 2 | 24.1 ± 0.3 | 4.1 ± 0.2 | 0 |
| t402-q-t17-escolta-mezcla-linea-defender | 8 | 94 % ± 6 | 6 % ± 6 | 8.0 ± 0.0 | 0.1 ± 0.1 | 63 ± 2 | 843 ± 6 | 4 ± 1 | 88 % ± 1 | 20.3 ± 0.3 | 4.9 ± 0.2 | 0 |
| t402-q-t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.6 ± 1.2 | 39 ± 8 | 116 ± 14 | 12 ± 2 | 0 % ± 0 | 12.7 ± 0.4 | 3.7 ± 0.2 | 0 |
| t402-q-t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 105 ± 11 | 210 ± 9 | 53 ± 5 | 0 % ± 0 | 16.5 ± 1.7 | 11.5 ± 1.8 | 0 |
| t402-q-t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 155 ± 9 | 777 ± 16 | 92 ± 5 | 0 % ± 0 | 16.7 ± 1.6 | 13.3 ± 0.8 | 1 |
| t402-q-t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 1 | 144 ± 0 | 9 ± 1 | 0 % ± 0 | 8.0 ± 0.2 | 4.7 ± 0.2 | 0 |
| t402-q-t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 34 ± 1 | 240 ± 0 | 23 ± 4 | 0 % ± 0 | 8.1 ± 0.2 | 5.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t402-q-t17-escolta-zombis-linea-defender semilla 41200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t402-q-t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1

## Motivos de decisión (cambios registrados): ENGAGE 1049, FORMATION_HOLD 871, LOW_HEALTH_RETREAT 46, MORALE_SHAKEN 107, MORALE_WAVERING 20, NONE 211, OUT_OF_RANGE 9, RALLIED 3, ROUTED_FLEE 6, SEEK_ENEMY 859, STUCK 13

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t402-q-t19-testudo-mezcla-escudo-testudocarga - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
