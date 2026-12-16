# Simulación Rally - lote 20261216-092130-t535-reg-olas

Preset `t535-reg-olas` · velocidad `sprint` · 41 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t535-pqh-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 1 | 2232 ± 17 | 58 ± 5 | 84 % ± 1 | 12.1 ± 0.2 | 13.4 ± 0.3 | 0 |
| t535-pqh-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 0 | 2402 ± 8 | 49 ± 3 | 82 % ± 1 | 15.3 ± 0.2 | 12.9 ± 0.6 | 0 |
| t535-pqh-t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 490 ± 17 | 1635 ± 22 | 138 ± 7 | 0 % ± 0 | 15.5 ± 1.1 | 15.2 ± 1.3 | 0 |
| t535-pqh-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 333 ± 3 | 4491 ± 48 | 150 ± 6 | 86 % ± 1 | 12.9 ± 0.3 | 13.8 ± 0.2 | 0 |
| t535-pqh-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 337 ± 4 | 4396 ± 38 | 146 ± 11 | 86 % ± 1 | 13.3 ± 0.5 | 13.0 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t535-pqh-t8-waves-mixta-linea-comida-base semilla 73700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t535-pqh-t16-moral-linea-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 3, ENGAGE 3886, LOW_HEALTH_RETREAT 31, MORALE_SHAKEN 325, MORALE_WAVERING 41, NONE 3004, OUT_OF_RANGE 56, RALLIED 8, REFUSE_ATTACK 6, ROUTED_FLEE 12, SEEK_ENEMY 888, STUCK 16, TOO_CLOSE 95

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
