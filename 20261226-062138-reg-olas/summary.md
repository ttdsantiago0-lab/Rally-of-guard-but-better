# Simulación Rally - lote 20261226-062138-reg-olas

Preset `reg-olas` · velocidad `sprint` · 41 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 2 | 2256 ± 19 | 53 ± 4 | 86 % ± 1 | 12.0 ± 0.3 | 12.4 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2411 ± 9 | 52 ± 3 | 84 % ± 1 | 15.1 ± 0.2 | 13.4 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 525 ± 28 | 1665 ± 17 | 151 ± 11 | 0 % ± 0 | 15.1 ± 1.0 | 16.3 ± 1.2 | 0 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 335 ± 4 | 4376 ± 71 | 160 ± 7 | 86 % ± 1 | 13.5 ± 0.5 | 13.4 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 337 ± 3 | 4446 ± 67 | 166 ± 11 | 87 % ± 1 | 12.7 ± 0.3 | 12.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 93100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-linea-nueva: enemy:explosion.player=2
- t16-moral-r0-nueva: enemy:explosion.player=2 enemy:mob=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 4028, LOW_HEALTH_RETREAT 29, MORALE_SHAKEN 358, MORALE_WAVERING 63, NONE 3032, OUT_OF_RANGE 59, RALLIED 5, REFUSE_ATTACK 5, ROUTED_FLEE 11, SEEK_ENEMY 924, STUCK 41, TOO_CLOSE 115

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
