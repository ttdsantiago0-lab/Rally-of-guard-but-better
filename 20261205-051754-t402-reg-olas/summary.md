# Simulación Rally - lote 20261205-051754-t402-reg-olas

Preset `t402-reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t402-q-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 1 | 2249 ± 22 | 50 ± 4 | 85 % ± 1 | 12.5 ± 0.2 | 12.7 ± 0.4 | 0 |
| t402-q-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2389 ± 9 | 50 ± 2 | 83 % ± 1 | 15.1 ± 0.3 | 13.8 ± 0.4 | 0 |
| t402-q-t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 524 ± 20 | 1642 ± 15 | 147 ± 15 | 0 % ± 0 | 16.4 ± 0.9 | 17.7 ± 0.9 | 3 |
| t402-q-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 329 ± 4 | 4408 ± 38 | 152 ± 5 | 87 % ± 1 | 12.8 ± 0.3 | 13.7 ± 0.3 | 0 |
| t402-q-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.3 | 0.0 ± 0.0 | 341 ± 7 | 4442 ± 72 | 167 ± 13 | 87 % ± 0 | 13.4 ± 0.6 | 13.8 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t402-q-t8-waves-mixta-linea-comida-base semilla 41200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t402-q-t16-moral-r0-nueva: enemy:explosion.player=1 enemy:mob=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 6, ENGAGE 4065, LOW_HEALTH_RETREAT 34, MORALE_SHAKEN 429, MORALE_WAVERING 69, NONE 3069, OUT_OF_RANGE 54, RALLIED 9, REFUSE_ATTACK 16, ROUTED_FLEE 30, SEEK_ENEMY 946, STUCK 14, TOO_CLOSE 105

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t402-q-t8-waves-mixta-escudo-comida-base - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
