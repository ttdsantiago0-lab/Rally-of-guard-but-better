# Simulación Rally - lote 20261218-182849-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 2 | 2253 ± 26 | 52 ± 3 | 86 % ± 1 | 12.4 ± 0.3 | 12.8 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 1 | 2395 ± 7 | 47 ± 2 | 83 % ± 1 | 15.2 ± 0.2 | 12.3 ± 0.4 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 94 % ± 6 | 6 % ± 6 | 7.8 ± 0.3 | 0.6 ± 0.6 | 546 ± 29 | 1610 ± 22 | 181 ± 17 | 0 % ± 0 | 18.6 ± 1.1 | 17.9 ± 1.0 | 1 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 331 ± 3 | 4327 ± 49 | 129 ± 9 | 86 % ± 0 | 13.5 ± 0.2 | 13.3 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 334 ± 3 | 4392 ± 52 | 160 ± 9 | 86 % ± 1 | 13.1 ± 0.3 | 12.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 80850: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 4, ENGAGE 4018, LOW_HEALTH_RETREAT 15, MORALE_SHAKEN 407, MORALE_WAVERING 47, NONE 3040, OUT_OF_RANGE 52, RALLIED 5, REFUSE_ATTACK 4, ROUTED_FLEE 15, SEEK_ENEMY 875, STUCK 16, TOO_CLOSE 71

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
