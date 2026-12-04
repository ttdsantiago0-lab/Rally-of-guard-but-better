# Simulación Rally - lote 20261204-153155-reg-olas

Preset `reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 263 ± 2 | 2195 ± 30 | 62 ± 6 | 86 % ± 1 | 12.3 ± 0.1 | 13.3 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 241 ± 1 | 2389 ± 9 | 54 ± 3 | 85 % ± 1 | 15.0 ± 0.4 | 13.5 ± 0.4 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 492 ± 14 | 1668 ± 13 | 136 ± 13 | 0 % ± 0 | 14.1 ± 0.6 | 13.6 ± 0.7 | 2 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 343 ± 4 | 4422 ± 20 | 152 ± 4 | 87 % ± 1 | 13.3 ± 0.3 | 13.1 ± 0.5 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.2 | 0.0 ± 0.0 | 344 ± 5 | 4356 ± 47 | 181 ± 11 | 87 % ± 1 | 12.4 ± 0.2 | 12.9 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 40300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1
- t16-moral-linea-nueva: enemy:mob=1
- t16-moral-r0-nueva: enemy:explosion.player=4

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 4079, LOW_HEALTH_RETREAT 33, MORALE_SHAKEN 386, MORALE_WAVERING 65, NONE 3106, OUT_OF_RANGE 49, RALLIED 9, REFUSE_ATTACK 6, ROUTED_FLEE 12, SEEK_ENEMY 996, STUCK 12, TOO_CLOSE 100

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
