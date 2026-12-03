# Simulación Rally - lote 20261203-134616-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 67 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1174 ± 5 | 1 ± 1 | 92 % ± 1 | 20.5 ± 0.2 | 7.5 ± 0.3 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 673 ± 5 | 9 ± 2 | 84 % ± 1 | 22.7 ± 0.2 | 4.1 ± 0.1 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 856 ± 6 | 5 ± 1 | 86 % ± 1 | 19.0 ± 0.2 | 5.3 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 56 % ± 6 | 44 % ± 6 | 8.0 ± 0.0 | 5.3 ± 1.0 | 34 ± 7 | 141 ± 33 | 13 ± 3 | 0 % ± 0 | 12.4 ± 0.6 | 3.2 ± 0.2 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 102 ± 5 | 259 ± 15 | 59 ± 3 | 0 % ± 0 | 15.9 ± 1.2 | 11.8 ± 1.2 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 7 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 175 ± 8 | 820 ± 16 | 105 ± 10 | 0 % ± 0 | 15.2 ± 1.5 | 14.7 ± 1.7 | 3 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 1 | 144 ± 0 | 9 ± 2 | 0 % ± 0 | 8.1 ± 0.1 | 4.7 ± 0.2 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 2 | 240 ± 0 | 23 ± 2 | 0 % ± 0 | 8.2 ± 0.4 | 6.0 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 36900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 63 de 63 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1
- t19-testudo-mezcla-escudo-testudocarga: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): ENGAGE 1223, FORMATION_HOLD 897, LOW_HEALTH_RETREAT 50, MORALE_SHAKEN 160, MORALE_WAVERING 34, NONE 223, OUT_OF_RANGE 10, RALLIED 2, REFUSE_ATTACK 2, ROUTED_FLEE 5, SEEK_ENEMY 958, STUCK 9

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t19-testudo-mezcla-escudo-testudocarga - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
