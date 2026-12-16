# Simulación Rally - lote 20261216-083354-reg-olas

Preset `reg-olas` · velocidad `sprint` · 41 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 2 | 2231 ± 25 | 50 ± 4 | 85 % ± 0 | 12.2 ± 0.4 | 12.8 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 0 | 2404 ± 5 | 49 ± 3 | 82 % ± 1 | 15.4 ± 0.3 | 14.0 ± 0.4 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 544 ± 21 | 1617 ± 18 | 146 ± 6 | 0 % ± 0 | 17.0 ± 1.3 | 16.5 ± 1.2 | 0 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 334 ± 3 | 4488 ± 51 | 144 ± 7 | 86 % ± 1 | 12.9 ± 0.4 | 13.4 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 341 ± 3 | 4542 ± 56 | 158 ± 9 | 87 % ± 1 | 13.0 ± 0.4 | 13.2 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 1: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 4007, LOW_HEALTH_RETREAT 27, MORALE_SHAKEN 380, MORALE_WAVERING 77, NONE 3063, OUT_OF_RANGE 49, RALLIED 11, REFUSE_ATTACK 4, ROUTED_FLEE 12, SEEK_ENEMY 909, STUCK 11, TOO_CLOSE 90

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
