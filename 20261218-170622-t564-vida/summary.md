# Simulación Rally - lote 20261218-170622-t564-vida

Preset `t564-vida` · velocidad `sprint` · 24 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t564-cadena-256 | 8 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t564-b100 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 40.0 ± 0.0 | 41 ± 0 | 1746 ± 0 | 2340 ± 0 | 72 % ± 0 | 31.7 ± 0.0 | 11.8 ± 0.0 | 14 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t564-cadena-256 semilla 80150: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 8 de 8 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t564-b100: enemy:arrow=96 enemy:mob=4

## Motivos de decisión (cambios registrados): ENGAGE 5570, FORMATION_HOLD 26447, INSTRUCTION 26728, LOW_HEALTH_RETREAT 1732, MORALE_SHAKEN 2513, MORALE_WAVERING 893, NONE 783, ORDER_OVERRIDE 573, OUT_OF_RANGE 2261, RALLIED 2, REFUSE_ATTACK 318, ROUTED_FLEE 1182, SEEK_ENEMY 159, UNIT_BROKEN 466

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t564-b100 - 14 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t564-cadena-256: 8/8 corridas llegaron al tope de tiempo
- t564-b100: pico de Rally 22 ms en un tick (media de picos)
