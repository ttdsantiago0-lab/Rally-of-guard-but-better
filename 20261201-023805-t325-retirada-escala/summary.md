# Simulación Rally - lote 20261201-023805-t325-retirada-escala

Preset `t325-retirada-escala` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t325-b8-hoy | 30 | 17 % ± 4 | 83 % ± 4 | 0.7 ± 0.2 | 6.1 ± 0.4 | 87 ± 7 | 93 ± 9 | 255 ± 8 | 81 % ± 7 | 21.9 ± 0.6 | 9.5 ± 1.3 | 0 |
| t325-b8-deaf | 30 | 8 % ± 3 | 92 % ± 3 | 0.3 ± 0.2 | 7.0 ± 0.2 | 79 ± 5 | 71 ± 6 | 240 ± 6 | 76 % ± 7 | 20.8 ± 0.5 | 7.2 ± 0.9 | 0 |
| t325-b100-hoy | 30 | 37 % ± 4 | 63 % ± 4 | 1.5 ± 0.2 | 83.9 ± 0.9 | 118 ± 1 | 921 ± 22 | 2874 ± 15 | 97 % ± 1 | 18.0 ± 0.1 | 27.1 ± 0.8 | 0 |
| t325-b100-deaf | 30 | 37 % ± 4 | 63 % ± 4 | 1.5 ± 0.2 | 90.2 ± 0.6 | 115 ± 2 | 748 ± 13 | 2864 ± 18 | 97 % ± 1 | 18.3 ± 0.2 | 27.9 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t325-b8-hoy semilla 32500: sprint → red (0/7 vivos), normal → draw (1/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t325-b8-hoy: enemy:mob=218
- t325-b8-deaf: enemy:mob=231
- t325-b100-hoy: enemy:mob=2955
- t325-b100-deaf: enemy:mob=2956

## Motivos de decisión (cambios registrados): INSTRUCTION 6488, ORDER_OVERRIDE 6488, UNIT_BROKEN 12

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t325-b100-hoy: 22/30 corridas llegaron al tope de tiempo
- t325-b100-deaf: 22/30 corridas llegaron al tope de tiempo
- t325-b8-hoy: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
