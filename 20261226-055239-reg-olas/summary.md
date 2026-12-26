# Simulación Rally - lote 20261226-055239-reg-olas

Preset `reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 2 | 2254 ± 21 | 53 ± 4 | 85 % ± 1 | 12.1 ± 0.3 | 12.8 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 1 | 2406 ± 8 | 46 ± 3 | 83 % ± 1 | 14.8 ± 0.2 | 13.7 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 93 % ± 7 | 7 % ± 7 | 7.9 ± 0.1 | 1.1 ± 1.1 | 549 ± 39 | 1650 ± 24 | 153 ± 13 | 0 % ± 0 | 15.5 ± 0.9 | 14.8 ± 0.6 | 3 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 338 ± 4 | 4472 ± 31 | 152 ± 12 | 85 % ± 1 | 13.4 ± 0.4 | 13.6 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 330 ± 3 | 4406 ± 36 | 151 ± 7 | 87 % ± 1 | 12.5 ± 0.2 | 12.8 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 92700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1
- t16-moral-linea-nueva: enemy:explosion.player=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 3, ENGAGE 4100, LOW_HEALTH_RETREAT 23, MORALE_SHAKEN 352, MORALE_WAVERING 40, NONE 3116, OUT_OF_RANGE 81, RALLIED 7, REFUSE_ATTACK 7, ROUTED_FLEE 19, SEEK_ENEMY 969, STUCK 23, TOO_CLOSE 114

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
