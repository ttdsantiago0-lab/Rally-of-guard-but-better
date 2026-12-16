# Simulación Rally - lote 20261216-051536-reg-olas

Preset `reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 259 ± 2 | 2196 ± 40 | 65 ± 5 | 84 % ± 1 | 12.2 ± 0.2 | 12.9 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2394 ± 6 | 47 ± 3 | 82 % ± 1 | 15.1 ± 0.3 | 13.7 ± 0.3 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 557 ± 29 | 1670 ± 21 | 162 ± 14 | 0 % ± 0 | 17.0 ± 1.6 | 17.3 ± 1.6 | 3 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 334 ± 4 | 4430 ± 69 | 152 ± 9 | 87 % ± 1 | 13.5 ± 0.3 | 13.5 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 335 ± 4 | 4384 ± 34 | 159 ± 10 | 88 % ± 1 | 12.5 ± 0.4 | 12.8 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 67500: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1
- t16-moral-r0-nueva: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): ENGAGE 4120, LOW_HEALTH_RETREAT 21, MORALE_SHAKEN 449, MORALE_WAVERING 73, NONE 3095, OUT_OF_RANGE 66, RALLIED 6, REFUSE_ATTACK 8, ROUTED_FLEE 8, SEEK_ENEMY 920, STUCK 8, TOO_CLOSE 124

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
