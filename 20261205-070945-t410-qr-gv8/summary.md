# Simulación Rally - lote 20261205-070945-t410-qr-gv8

Preset `t410-qr-gv8` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t410-r8-gv12 | 30 | 50 % ± 9 | 50 % ± 9 | 2.0 ± 0.4 | 2.3 ± 0.5 | 28 ± 1 | 234 ± 8 | 162 ± 5 | 74 % ± 2 | 7.0 ± 0.4 | 8.7 ± 0.5 | 0 |
| t410-gv12-r8 | 30 | 27 % ± 8 | 73 % ± 8 | 1.5 ± 0.5 | 3.2 ± 0.4 | 28 ± 1 | 146 ± 7 | 248 ± 7 | 0 % ± 0 | 7.8 ± 0.3 | 9.4 ± 0.5 | 0 |
| t410-r8-gv12-off | 30 | 37 % ± 9 | 63 % ± 9 | 1.4 ± 0.4 | 3.2 ± 0.6 | 29 ± 1 | 221 ± 10 | 168 ± 6 | 70 % ± 2 | 7.2 ± 0.4 | 8.1 ± 0.5 | 0 |
| t410-gv12-r8-off | 30 | 50 % ± 9 | 50 % ± 9 | 2.4 ± 0.5 | 2.0 ± 0.5 | 28 ± 1 | 159 ± 6 | 233 ± 8 | 0 % ± 0 | 7.8 ± 0.2 | 9.0 ± 0.4 | 0 |
| t410-r8-gv14 | 30 | 17 % ± 7 | 83 % ± 7 | 0.4 ± 0.2 | 7.8 ± 0.8 | 22 ± 1 | 192 ± 12 | 180 ± 3 | 79 % ± 2 | 6.1 ± 0.2 | 6.6 ± 0.2 | 0 |
| t410-gv14-r8 | 30 | 97 % ± 3 | 3 % ± 3 | 7.7 ± 0.6 | 0.1 ± 0.1 | 22 ± 1 | 185 ± 2 | 196 ± 10 | 0 % ± 0 | 8.0 ± 0.2 | 9.5 ± 0.3 | 0 |
| t410-r8-gv16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.5 | 21 ± 1 | 187 ± 10 | 186 ± 0 | 80 % ± 2 | 4.9 ± 0.1 | 7.0 ± 0.4 | 0 |
| t410-gv16-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 9.7 ± 0.5 | 0.0 ± 0.0 | 21 ± 1 | 186 ± 1 | 202 ± 9 | 0 % ± 0 | 8.1 ± 0.2 | 10.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t410-r8-gv12 semilla 40200: sprint → blue (1/0 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 31 de 31 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t410-r8-gv12: enemy:arrow=64 enemy:mob=116
- t410-gv12-r8: enemy:arrow=113 enemy:mob=197 friend:arrow=5
- t410-r8-gv12-off: enemy:arrow=71 enemy:mob=127
- t410-gv12-r8-off: enemy:arrow=105 enemy:mob=175 friend:arrow=7
- t410-r8-gv14: enemy:arrow=56 enemy:mob=172
- t410-gv14-r8: enemy:arrow=69 enemy:mob=111 friend:arrow=9
- t410-r8-gv16: enemy:arrow=43 enemy:mob=197
- t410-gv16-r8: enemy:arrow=62 enemy:mob=121 friend:arrow=5

## Motivos de decisión (cambios registrados): ENGAGE 2716, NONE 144, OUT_OF_RANGE 12, TOO_CLOSE 858

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t410-r8-gv12: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
