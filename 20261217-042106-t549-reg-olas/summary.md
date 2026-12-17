# Simulación Rally - lote 20261217-042106-t549-reg-olas

Preset `t549-reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t549-pqp-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 258 ± 1 | 2222 ± 36 | 51 ± 3 | 85 % ± 1 | 12.2 ± 0.3 | 13.4 ± 0.2 | 0 |
| t549-pqp-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2387 ± 11 | 45 ± 2 | 83 % ± 1 | 14.6 ± 0.1 | 13.8 ± 0.4 | 0 |
| t549-pqp-t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 564 ± 23 | 1655 ± 19 | 150 ± 9 | 0 % ± 0 | 17.3 ± 0.9 | 17.0 ± 1.3 | 1 |
| t549-pqp-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 329 ± 4 | 4536 ± 79 | 168 ± 6 | 88 % ± 1 | 12.2 ± 0.4 | 13.0 ± 0.4 | 0 |
| t549-pqp-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 337 ± 4 | 4485 ± 74 | 158 ± 6 | 86 % ± 1 | 12.9 ± 0.4 | 12.7 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t549-pqp-t8-waves-mixta-linea-comida-base semilla 76300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t549-pqp-t16-moral-r0-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 4046, LOW_HEALTH_RETREAT 26, MORALE_SHAKEN 320, MORALE_WAVERING 47, NONE 3113, OUT_OF_RANGE 51, RALLIED 7, REFUSE_ATTACK 3, ROUTED_FLEE 15, SEEK_ENEMY 934, STUCK 7, TOO_CLOSE 107

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t549-pqp-t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
