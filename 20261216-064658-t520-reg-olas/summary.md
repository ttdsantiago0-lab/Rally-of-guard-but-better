# Simulación Rally - lote 20261216-064658-t520-reg-olas

Preset `t520-reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t520-frp-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 260 ± 2 | 2253 ± 28 | 48 ± 7 | 85 % ± 1 | 12.6 ± 0.2 | 12.9 ± 0.2 | 0 |
| t520-frp-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 0 | 2411 ± 8 | 49 ± 2 | 82 % ± 1 | 15.1 ± 0.2 | 13.7 ± 0.4 | 0 |
| t520-frp-t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 500 ± 20 | 1635 ± 19 | 138 ± 9 | 0 % ± 0 | 14.8 ± 0.7 | 15.4 ± 0.8 | 2 |
| t520-frp-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 337 ± 5 | 4438 ± 32 | 156 ± 9 | 87 % ± 1 | 13.5 ± 0.5 | 13.6 ± 0.4 | 0 |
| t520-frp-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.3 | 0.0 ± 0.0 | 337 ± 8 | 4402 ± 43 | 168 ± 15 | 88 % ± 1 | 12.4 ± 0.4 | 12.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t520-frp-t8-waves-mixta-linea-comida-base semilla 69700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t520-frp-t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t520-frp-t16-moral-linea-nueva: enemy:explosion.player=1
- t520-frp-t16-moral-r0-nueva: enemy:explosion.player=1 enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 4149, LOW_HEALTH_RETREAT 29, MORALE_SHAKEN 408, MORALE_WAVERING 47, NONE 3126, OUT_OF_RANGE 64, RALLIED 9, REFUSE_ATTACK 3, ROUTED_FLEE 18, SEEK_ENEMY 931, STUCK 12, TOO_CLOSE 108

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t520-frp-t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
