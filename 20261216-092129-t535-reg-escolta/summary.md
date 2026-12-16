# Simulación Rally - lote 20261216-092129-t535-reg-escolta

Preset `t535-reg-escolta` · velocidad `sprint` · 67 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t535-pqh-t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1169 ± 5 | 0 ± 0 | 92 % ± 1 | 21.1 ± 0.2 | 5.8 ± 0.2 | 0 |
| t535-pqh-t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 693 ± 5 | 10 ± 1 | 85 % ± 2 | 24.0 ± 0.3 | 4.1 ± 0.2 | 0 |
| t535-pqh-t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 845 ± 10 | 3 ± 1 | 86 % ± 1 | 19.7 ± 0.2 | 4.7 ± 0.1 | 0 |
| t535-pqh-t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 6.3 ± 1.0 | 34 ± 7 | 119 ± 21 | 15 ± 4 | 0 % ± 0 | 12.2 ± 0.4 | 3.3 ± 0.2 | 0 |
| t535-pqh-t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 95 ± 7 | 232 ± 12 | 64 ± 6 | 0 % ± 0 | 15.4 ± 1.5 | 11.7 ± 1.3 | 0 |
| t535-pqh-t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 178 ± 15 | 772 ± 10 | 99 ± 12 | 0 % ± 0 | 14.9 ± 1.7 | 14.7 ± 1.6 | 2 |
| t535-pqh-t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 2 | 144 ± 0 | 10 ± 2 | 0 % ± 0 | 8.0 ± 0.2 | 5.0 ± 0.2 | 0 |
| t535-pqh-t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 34 ± 2 | 240 ± 0 | 20 ± 3 | 0 % ± 0 | 8.7 ± 0.6 | 6.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t535-pqh-t17-escolta-zombis-linea-defender semilla 73700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t535-pqh-t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1
- t535-pqh-t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=1
- t535-pqh-t20-amenaza-blaze-escudo-base-r10: env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 1212, FORMATION_HOLD 905, LOW_HEALTH_RETREAT 40, MORALE_SHAKEN 229, MORALE_WAVERING 32, NONE 230, OUT_OF_RANGE 6, RALLIED 2, REFUSE_ATTACK 5, ROUTED_FLEE 7, SEEK_ENEMY 876, STUCK 13

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t535-pqh-t19-testudo-mezcla-escudo-testudocarga - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t535-pqh-t20-amenaza-blaze-escudo-base-r10 - 100 % de las bajas azules ({env:onFire=1.0})
