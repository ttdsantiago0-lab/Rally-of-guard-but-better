# Simulación Rally - lote 20261216-060125-reg-olas

Preset `reg-olas` · velocidad `sprint` · 44 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 1 | 2198 ± 23 | 51 ± 2 | 84 % ± 1 | 12.4 ± 0.4 | 13.2 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2403 ± 6 | 43 ± 2 | 82 % ± 1 | 15.5 ± 0.3 | 13.5 ± 0.7 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 579 ± 27 | 1646 ± 18 | 184 ± 15 | 0 % ± 0 | 16.0 ± 1.4 | 16.3 ± 1.4 | 4 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 330 ± 2 | 4442 ± 26 | 157 ± 10 | 87 % ± 1 | 13.1 ± 0.3 | 13.8 ± 0.4 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.3 | 0.0 ± 0.0 | 343 ± 4 | 4543 ± 53 | 171 ± 7 | 87 % ± 1 | 13.6 ± 0.5 | 13.2 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 69100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=3
- t16-moral-r0-nueva: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 4251, LOW_HEALTH_RETREAT 14, MORALE_SHAKEN 525, MORALE_WAVERING 69, NONE 3121, OUT_OF_RANGE 63, RALLIED 6, REFUSE_ATTACK 4, ROUTED_FLEE 33, SEEK_ENEMY 969, STUCK 21, TOO_CLOSE 105

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
