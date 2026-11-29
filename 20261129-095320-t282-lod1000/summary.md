# Simulación Rally - lote 20261129-095320-t282-lod1000

Preset `t282-lod1000` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t282-1000-ctl | 30 | 50 % ± 0 | 50 % ± 0 | 81.9 ± 9.8 | 113.2 ± 9.0 | 180 ± 0 | 10232 ± 180 | 10851 ± 202 | 63 % ± 0 | 38.4 ± 0.5 | 26.3 ± 0.3 | 0 |
| t282-1000-lod2 | 29 | 50 % ± 0 | 50 % ± 0 | 189.1 ± 3.7 | 205.8 ± 3.5 | 180 ± 0 | 7785 ± 105 | 8194 ± 100 | 74 % ± 0 | 30.4 ± 0.6 | 26.7 ± 0.2 | 3 |
| t282-1200-lod2 | 29 | 50 % ± 0 | 50 % ± 0 | 206.2 ± 6.1 | 249.4 ± 4.7 | 180 ± 0 | 9234 ± 131 | 10335 ± 155 | 74 % ± 0 | 30.3 ± 0.5 | 29.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t282-1000-ctl: enemy:arrow=11782 enemy:mob=761
- t282-1000-lod2: enemy:arrow=7156 enemy:mob=1861
- t282-1200-lod2: enemy:arrow=9238 enemy:mob=2181

## Motivos de decisión (cambios registrados): COUNTERATTACK 317, ENGAGE 180746, LOW_HEALTH_RETREAT 51203, MORALE_SHAKEN 72593, MORALE_WAVERING 40400, NONE 28096, ORDER_OVERRIDE 6651, OUT_OF_RANGE 69089, RALLIED 68, REFUSE_ATTACK 20455, ROUTED_FLEE 49048, SEEK_ENEMY 12877, STUCK 111, TOO_CLOSE 252, UNIT_BROKEN 14053

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t282-1000-lod2 - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t282-1000-ctl: 30/30 corridas llegaron al tope de tiempo
- t282-1000-lod2: 29/29 corridas llegaron al tope de tiempo
- t282-1200-lod2: 29/29 corridas llegaron al tope de tiempo
