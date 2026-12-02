# Simulación Rally - lote 20261202-092229-t336-retirada-compacta

Preset `t336-retirada-compacta` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t336-b8-hoy | 30 | 8 % ± 3 | 92 % ± 3 | 0.2 ± 0.1 | 6.3 ± 0.3 | 82 ± 6 | 92 ± 7 | 252 ± 7 | 78 % ± 7 | 21.0 ± 0.6 | 9.3 ± 1.1 | 0 |
| t336-b8-compacta | 30 | 18 % ± 4 | 82 % ± 4 | 0.6 ± 0.2 | 4.9 ± 0.4 | 95 ± 5 | 124 ± 9 | 270 ± 6 | 87 % ± 5 | 19.8 ± 0.6 | 10.4 ± 1.0 | 0 |
| t336-b100-hoy | 30 | 38 % ± 4 | 62 % ± 4 | 1.7 ± 0.3 | 84.2 ± 0.8 | 117 ± 1 | 950 ± 21 | 2918 ± 17 | 97 % ± 0 | 17.8 ± 0.2 | 29.8 ± 0.7 | 0 |
| t336-b100-compacta | 30 | 48 % ± 2 | 52 % ± 2 | 3.7 ± 0.4 | 82.2 ± 0.9 | 120 ± 0 | 1007 ± 22 | 2928 ± 20 | 96 % ± 1 | 15.9 ± 0.1 | 31.4 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t336-b8-hoy semilla 33800: sprint → red (0/8 vivos), normal → red (0/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 68 de 68 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t336-b8-hoy: enemy:mob=233
- t336-b8-compacta: enemy:mob=222
- t336-b100-hoy: enemy:mob=2950
- t336-b100-compacta: enemy:mob=2888

## Motivos de decisión (cambios registrados): INSTRUCTION 6488, ORDER_OVERRIDE 6490, STUCK 2, UNIT_BROKEN 37

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t336-b100-hoy: 23/30 corridas llegaron al tope de tiempo
- t336-b100-compacta: 29/30 corridas llegaron al tope de tiempo
