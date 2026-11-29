# Simulación Rally - lote 20261129-114614-t284-lodlejos

Preset `t284-lodlejos` · velocidad `sprint` · 81 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t284-1000-ctl | 20 | 50 % ± 0 | 50 % ± 0 | 95.6 ± 11.2 | 104.9 ± 11.1 | 180 ± 0 | 10446 ± 219 | 10628 ± 244 | 64 % ± 1 | 39.1 ± 0.6 | 26.2 ± 0.4 | 0 |
| t284-1000-lod2d0 | 20 | 50 % ± 0 | 50 % ± 0 | 188.1 ± 5.1 | 215.3 ± 4.1 | 180 ± 0 | 7519 ± 123 | 8158 ± 132 | 74 % ± 1 | 30.1 ± 0.6 | 26.7 ± 0.2 | 1 |
| t284-1000-lod2d48 | 20 | 80 % ± 6 | 20 % ± 6 | 276.6 ± 2.7 | 1.5 ± 0.5 | 143 ± 10 | 11827 ± 22 | 6179 ± 50 | 59 % ± 1 | 47.8 ± 1.1 | 29.5 ± 0.3 | 0 |
| t284-1000-lod2d96 | 20 | 50 % ± 4 | 50 % ± 4 | 103.6 ± 12.3 | 90.3 ± 10.7 | 177 ± 3 | 10756 ± 203 | 10385 ± 266 | 63 % ± 0 | 39.4 ± 0.6 | 26.4 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 79 de 79 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t284-1000-ctl: enemy:arrow=7619 enemy:mob=470
- t284-1000-lod2d0: enemy:arrow=4932 enemy:mob=1307
- t284-1000-lod2d48: enemy:arrow=3768 enemy:mob=700
- t284-1000-lod2d96: enemy:arrow=7407 enemy:mob=521

## Motivos de decisión (cambios registrados): COUNTERATTACK 579, ENGAGE 158042, LOW_HEALTH_RETREAT 42573, MORALE_SHAKEN 58530, MORALE_WAVERING 32638, NONE 34220, ORDER_OVERRIDE 5440, OUT_OF_RANGE 68728, RALLIED 112, REFUSE_ATTACK 15582, ROUTED_FLEE 41501, SEEK_ENEMY 10877, STUCK 90, TOO_CLOSE 186, UNIT_BROKEN 13342

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t284-1000-lod2d0 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t284-1000-ctl: 20/20 corridas llegaron al tope de tiempo
- t284-1000-lod2d0: 20/20 corridas llegaron al tope de tiempo
- t284-1000-lod2d96: 18/20 corridas llegaron al tope de tiempo
