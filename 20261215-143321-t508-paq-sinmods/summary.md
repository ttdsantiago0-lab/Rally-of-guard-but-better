# Simulación Rally - lote 20261215-143321-t508-paq-sinmods

Preset `t508-paq-sinmods` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t508-paq-hold-b16-r4-def | 30 | 93 % ± 3 | 7 % ± 3 | 7.9 ± 0.1 | 0.2 ± 0.1 | 79 ± 5 | 1743 ± 3 | 231 ± 4 | 87 % ± 1 | 29.0 ± 2.0 | 20.2 ± 0.8 | 0 |
| t508-paq-hold-b16-r4-paq | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 46 ± 2 | 1747 ± 3 | 235 ± 4 | 89 % ± 1 | 18.6 ± 1.1 | 15.6 ± 0.6 | 0 |
| t508-paq-hold-b100-r4-def | 30 | 83 % ± 4 | 17 % ± 4 | 46.8 ± 0.5 | 0.8 ± 0.3 | 99 ± 5 | 10815 ± 10 | 1490 ± 17 | 90 % ± 1 | 31.1 ± 2.0 | 15.6 ± 0.8 | 0 |
| t508-paq-hold-b100-r4-paq | 30 | 100 % ± 0 | 0 % ± 0 | 49.1 ± 0.2 | 0.0 ± 0.0 | 57 ± 1 | 10824 ± 8 | 1417 ± 10 | 93 % ± 1 | 18.3 ± 0.7 | 12.9 ± 0.3 | 0 |
| t508-paq-ret-pill-def | 30 | 58 % ± 3 | 42 % ± 3 | 4.0 ± 0.0 | 2.6 ± 0.4 | 117 ± 1 | 38 ± 4 | 12 ± 2 | 7 % ± 5 | 10.0 ± 0.6 | 7.3 ± 0.2 | 0 |
| t508-paq-ret-pill-paq | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 4.2 ± 0.3 | 119 ± 1 | 17 ± 5 | 9 ± 2 | 16 % ± 7 | 8.4 ± 0.3 | 6.0 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t508-paq-hold-b16-r4-def semilla 66500: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t508-paq-hold-b16-r4-def: enemy:mob=243
- t508-paq-hold-b16-r4-paq: enemy:mob=248
- t508-paq-hold-b100-r4-def: enemy:mob=1597
- t508-paq-hold-b100-r4-paq: enemy:mob=1528

## Motivos de decisión (cambios registrados): ENGAGE 13419, FORMATION_HOLD 3625, INSTRUCTION 5168, LOW_HEALTH_RETREAT 485, ORDER_OVERRIDE 301, OUT_OF_RANGE 1500, SEEK_ENEMY 3756, STUCK 61, TOO_CLOSE 129

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t508-paq-ret-pill-def: 25/30 corridas llegaron al tope de tiempo
- t508-paq-ret-pill-paq: 28/30 corridas llegaron al tope de tiempo
