# Simulación Rally - lote 20261217-042053-t549-reg-escolta

Preset `t549-reg-escolta` · velocidad `sprint` · 67 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t549-pqp-t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1169 ± 7 | 0 ± 0 | 91 % ± 1 | 20.7 ± 0.2 | 6.6 ± 0.5 | 0 |
| t549-pqp-t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 692 ± 9 | 10 ± 2 | 85 % ± 2 | 23.9 ± 0.2 | 3.9 ± 0.2 | 0 |
| t549-pqp-t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 856 ± 3 | 3 ± 2 | 86 % ± 1 | 20.0 ± 0.3 | 5.0 ± 0.2 | 0 |
| t549-pqp-t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.6 ± 0.9 | 31 ± 5 | 113 ± 11 | 10 ± 2 | 0 % ± 0 | 12.1 ± 0.5 | 3.3 ± 0.2 | 0 |
| t549-pqp-t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 85 ± 8 | 227 ± 7 | 52 ± 5 | 0 % ± 0 | 17.1 ± 1.9 | 11.3 ± 1.6 | 0 |
| t549-pqp-t19-testudo-mezcla-escudo-testudocarga | 7 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 174 ± 11 | 769 ± 17 | 101 ± 8 | 0 % ± 0 | 17.2 ± 0.9 | 13.4 ± 1.0 | 3 |
| t549-pqp-t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 1 | 144 ± 0 | 8 ± 2 | 0 % ± 0 | 8.0 ± 0.1 | 5.2 ± 0.4 | 0 |
| t549-pqp-t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 33 ± 2 | 240 ± 0 | 20 ± 2 | 0 % ± 0 | 8.6 ± 0.6 | 6.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t549-pqp-t17-escolta-zombis-linea-defender semilla 76300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 63 de 63 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t549-pqp-t20-amenaza-blaze-escudo-base-r10: env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 1103, FORMATION_HOLD 915, LOW_HEALTH_RETREAT 49, MORALE_SHAKEN 164, MORALE_WAVERING 37, NONE 195, RALLIED 4, REFUSE_ATTACK 3, ROUTED_FLEE 15, SEEK_ENEMY 903, STUCK 10, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t549-pqp-t19-testudo-mezcla-escudo-testudocarga - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t549-pqp-t20-amenaza-blaze-escudo-base-r10 - 100 % de las bajas azules ({env:onFire=1.0})
