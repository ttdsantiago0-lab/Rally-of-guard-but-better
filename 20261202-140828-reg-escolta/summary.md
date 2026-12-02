# Simulación Rally - lote 20261202-140828-reg-escolta

Preset `reg-escolta` · velocidad `sprint` · 68 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1163 ± 6 | 0 ± 0 | 91 % ± 1 | 20.0 ± 0.3 | 7.4 ± 0.3 | 0 |
| t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 680 ± 5 | 10 ± 2 | 85 % ± 2 | 22.2 ± 0.2 | 4.1 ± 0.2 | 0 |
| t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 64 ± 1 | 839 ± 6 | 7 ± 1 | 87 % ± 2 | 19.6 ± 0.4 | 5.0 ± 0.2 | 0 |
| t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 4.9 ± 1.1 | 45 ± 7 | 137 ± 11 | 19 ± 4 | 0 % ± 0 | 11.3 ± 0.5 | 4.0 ± 0.4 | 0 |
| t19-testudo-esqueletos-escudo-testudocarga | 8 | 94 % ± 6 | 6 % ± 6 | 7.4 ± 0.5 | 0.8 ± 0.8 | 109 ± 12 | 239 ± 13 | 62 ± 16 | 0 % ± 0 | 15.3 ± 1.5 | 12.4 ± 2.1 | 0 |
| t19-testudo-mezcla-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 173 ± 14 | 751 ± 13 | 101 ± 10 | 0 % ± 0 | 14.3 ± 1.2 | 10.6 ± 1.2 | 3 |
| t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 1 | 144 ± 0 | 11 ± 2 | 0 % ± 0 | 8.4 ± 0.3 | 5.1 ± 0.3 | 0 |
| t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 2 | 240 ± 0 | 18 ± 2 | 0 % ± 0 | 7.7 ± 0.1 | 6.0 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t17-escolta-zombis-linea-defender semilla 36300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 64 de 64 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=5

## Motivos de decisión (cambios registrados): ENGAGE 1247, FORMATION_HOLD 876, LOW_HEALTH_RETREAT 61, MORALE_SHAKEN 191, MORALE_WAVERING 72, NONE 243, OUT_OF_RANGE 3, RALLIED 2, REFUSE_ATTACK 12, ROUTED_FLEE 18, SEEK_ENEMY 977, STUCK 28, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t19-testudo-mezcla-escudo-testudocarga - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
