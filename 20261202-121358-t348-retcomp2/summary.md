# Simulación Rally - lote 20261202-121358-t348-retcomp2

Preset `t348-retcomp2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t348-b8-hoy | 30 | 12 % ± 4 | 88 % ± 4 | 0.4 ± 0.2 | 5.7 ± 0.4 | 88 ± 6 | 101 ± 9 | 252 ± 7 | 77 % ± 7 | 21.0 ± 0.7 | 8.5 ± 0.8 | 0 |
| t348-b8-compacta | 30 | 3 % ± 2 | 97 % ± 2 | 0.1 ± 0.0 | 5.9 ± 0.3 | 81 ± 4 | 104 ± 7 | 265 ± 5 | 79 % ± 7 | 20.1 ± 0.5 | 8.4 ± 1.2 | 0 |
| t348-b100-hoy | 30 | 42 % ± 3 | 58 % ± 3 | 1.5 ± 0.2 | 85.1 ± 0.9 | 118 ± 1 | 914 ± 22 | 2882 ± 16 | 97 % ± 0 | 18.1 ± 0.2 | 28.4 ± 0.8 | 0 |
| t348-b100-compacta | 30 | 47 % ± 2 | 53 % ± 2 | 3.2 ± 0.3 | 83.6 ± 0.8 | 118 ± 1 | 990 ± 25 | 2901 ± 16 | 96 % ± 1 | 16.0 ± 0.2 | 29.4 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t348-b8-hoy semilla 35300: sprint → draw (2/3 vivos), normal → red (0/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 62 de 62 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t348-b8-hoy: enemy:mob=227
- t348-b8-compacta: enemy:mob=238
- t348-b100-hoy: enemy:mob=2955
- t348-b100-compacta: enemy:mob=2904

## Motivos de decisión (cambios registrados): INSTRUCTION 6488, ORDER_OVERRIDE 6488, UNIT_BROKEN 40

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t348-b100-hoy: 25/30 corridas llegaron al tope de tiempo
- t348-b100-compacta: 28/30 corridas llegaron al tope de tiempo
- t348-b8-hoy: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
