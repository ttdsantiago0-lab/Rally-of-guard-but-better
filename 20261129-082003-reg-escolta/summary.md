# Simulación Rally - lote 20261129-082003-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 68 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1164 ± 7 | 0 ± 0 | 95 % ± 0 | 18.2 ± 0.1 | 7.5 ± 0.2 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 665 ± 9 | 10 ± 2 | 84 % ± 1 | 22.7 ± 0.4 | 3.7 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 63 ± 2 | 837 ± 12 | 5 ± 1 | 89 % ± 1 | 17.4 ± 0.2 | 5.4 ± 0.1 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 6.0 ± 1.1 | 34 ± 6 | 128 ± 32 | 15 ± 6 | 0 % ± 0 | 12.4 ± 0.7 | 3.6 ± 0.3 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 88 ± 4 | 270 ± 14 | 53 ± 4 | 0 % ± 0 | 14.1 ± 1.0 | 11.8 ± 1.3 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 158 ± 10 | 766 ± 14 | 99 ± 10 | 0 % ± 0 | 14.7 ± 1.3 | 12.1 ± 2.0 | 3 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 1 | 144 ± 0 | 9 ± 1 | 0 % ± 0 | 8.1 ± 0.3 | 4.5 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 33 ± 1 | 240 ± 0 | 26 ± 4 | 0 % ± 0 | 8.5 ± 0.6 | 6.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 27700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=1
- t20-amenaza-blaze-escudo-base-r10: enemy:fireball=1 env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 1200, FORMATION_HOLD 887, LOW_HEALTH_RETREAT 43, MORALE_SHAKEN 149, MORALE_WAVERING 25, NONE 227, RALLIED 2, ROUTED_FLEE 4, SEEK_ENEMY 983, STUCK 25

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t19-testudo-mezcla-escudo-testudocarga - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t20-amenaza-blaze-escudo-base-r10 - 50 % de las bajas azules ({enemy:fireball=1.0, env:onFire=1.0})
