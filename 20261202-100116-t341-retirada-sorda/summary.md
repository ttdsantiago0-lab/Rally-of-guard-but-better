# Simulación Rally - lote 20261202-100116-t341-retirada-sorda

Preset `t341-retirada-sorda` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t341-b8-compacta | 30 | 15 % ± 4 | 85 % ± 4 | 0.5 ± 0.2 | 6.1 ± 0.3 | 88 ± 5 | 89 ± 7 | 254 ± 4 | 75 % ± 8 | 19.9 ± 0.6 | 8.9 ± 1.0 | 0 |
| t341-b8-compacta-sorda | 30 | 10 % ± 4 | 90 % ± 4 | 0.3 ± 0.1 | 7.0 ± 0.2 | 79 ± 6 | 76 ± 4 | 254 ± 6 | 83 % ± 6 | 20.3 ± 0.5 | 9.1 ± 1.2 | 0 |
| t341-b100-compacta | 30 | 38 % ± 4 | 62 % ± 4 | 2.3 ± 0.4 | 83.1 ± 1.0 | 118 ± 1 | 1026 ± 23 | 2962 ± 17 | 96 % ± 1 | 16.1 ± 0.2 | 29.1 ± 0.8 | 0 |
| t341-b100-compacta-sorda | 30 | 45 % ± 3 | 55 % ± 3 | 2.5 ± 0.4 | 90.4 ± 0.5 | 118 ± 1 | 788 ± 14 | 2920 ± 20 | 96 % ± 1 | 16.1 ± 0.2 | 29.1 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t341-b8-compacta semilla 34400: sprint → red (0/7 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 65 de 65 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t341-b8-compacta: enemy:mob=225
- t341-b8-compacta-sorda: enemy:mob=232
- t341-b100-compacta: enemy:mob=2932
- t341-b100-compacta-sorda: enemy:mob=2926

## Motivos de decisión (cambios registrados): INSTRUCTION 6488, ORDER_OVERRIDE 6488, UNIT_BROKEN 79

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t341-b100-compacta: 23/30 corridas llegaron al tope de tiempo
- t341-b100-compacta-sorda: 27/30 corridas llegaron al tope de tiempo
