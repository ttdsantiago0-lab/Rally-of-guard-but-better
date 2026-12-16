# Simulación Rally - lote 20261216-104552-t543-equivale-gv-sinsesgo

Preset `t543-equivale-gv-sinsesgo` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t543-x-r8-gv12 | 30 | 43 % ± 9 | 57 % ± 9 | 1.9 ± 0.4 | 2.9 ± 0.6 | 29 ± 1 | 227 ± 9 | 163 ± 6 | 69 % ± 2 | 8.1 ± 0.7 | 9.1 ± 0.5 | 0 |
| t543-x-gv12-r8 | 30 | 43 % ± 9 | 57 % ± 9 | 2.1 ± 0.5 | 2.1 ± 0.4 | 27 ± 1 | 160 ± 5 | 237 ± 9 | 0 % ± 0 | 7.8 ± 0.2 | 9.3 ± 0.3 | 0 |
| t543-x-r8-gv14 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 8.1 ± 0.5 | 20 ± 1 | 188 ± 8 | 185 ± 1 | 79 % ± 2 | 5.5 ± 0.1 | 6.7 ± 0.3 | 0 |
| t543-x-gv14-r8 | 30 | 93 % ± 5 | 7 % ± 5 | 9.1 ± 0.6 | 0.2 ± 0.1 | 20 ± 1 | 183 ± 1 | 176 ± 9 | 0 % ± 0 | 7.6 ± 0.1 | 9.2 ± 0.2 | 0 |
| t543-x-r8-gv16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.2 ± 0.5 | 20 ± 1 | 181 ± 9 | 185 ± 1 | 81 % ± 2 | 5.2 ± 0.1 | 7.7 ± 0.4 | 0 |
| t543-x-gv16-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 10.3 ± 0.4 | 0.0 ± 0.0 | 21 ± 1 | 186 ± 1 | 187 ± 6 | 0 % ± 0 | 8.7 ± 0.3 | 10.7 ± 0.3 | 0 |
| t543-a-r8-gv12 | 30 | 70 % ± 9 | 30 % ± 9 | 2.7 ± 0.4 | 1.0 ± 0.3 | 28 ± 1 | 256 ± 3 | 160 ± 4 | 75 % ± 1 | 10.6 ± 0.2 | 5.0 ± 0.1 | 0 |
| t543-a-gv12-r8 | 30 | 7 % ± 5 | 93 % ± 5 | 0.4 ± 0.3 | 3.9 ± 0.3 | 28 ± 1 | 153 ± 4 | 260 ± 3 | 0 % ± 0 | 12.5 ± 0.2 | 8.3 ± 0.2 | 0 |
| t543-a-r8-gv14 | 30 | 43 % ± 9 | 57 % ± 9 | 1.5 ± 0.4 | 2.5 ± 0.5 | 30 ± 1 | 285 ± 5 | 171 ± 3 | 79 % ± 1 | 9.9 ± 0.2 | 4.4 ± 0.1 | 0 |
| t543-a-gv14-r8 | 30 | 50 % ± 9 | 50 % ± 9 | 2.2 ± 0.5 | 1.8 ± 0.4 | 31 ± 1 | 165 ± 4 | 284 ± 6 | 0 % ± 0 | 11.6 ± 0.2 | 8.5 ± 0.3 | 0 |
| t543-a-r8-gv16 | 30 | 20 % ± 7 | 80 % ± 7 | 0.4 ± 0.2 | 4.8 ± 0.6 | 31 ± 1 | 297 ± 8 | 179 ± 2 | 82 % ± 1 | 9.1 ± 0.1 | 4.8 ± 0.2 | 0 |
| t543-a-gv16-r8 | 30 | 63 % ± 9 | 37 % ± 9 | 3.6 ± 0.7 | 0.9 ± 0.3 | 32 ± 1 | 179 ± 2 | 314 ± 8 | 0 % ± 0 | 11.1 ± 0.1 | 9.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t543-x-r8-gv12 semilla 75100: sprint → red (0/5 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 54 de 54 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t543-x-r8-gv12: enemy:arrow=62 enemy:mob=122
- t543-x-gv12-r8: enemy:arrow=128 enemy:mob=163 friend:arrow=7
- t543-x-r8-gv14: enemy:arrow=43 enemy:mob=193
- t543-x-gv14-r8: enemy:arrow=46 enemy:mob=97 friend:arrow=4
- t543-x-r8-gv16: enemy:arrow=48 enemy:mob=192
- t543-x-gv16-r8: enemy:arrow=65 enemy:mob=100 friend:arrow=5
- t543-a-r8-gv12: enemy:arrow=160
- t543-a-gv12-r8: enemy:arrow=344 friend:arrow=4
- t543-a-r8-gv14: enemy:arrow=195
- t543-a-gv14-r8: enemy:arrow=352 friend:arrow=3
- t543-a-r8-gv16: enemy:arrow=228
- t543-a-gv16-r8: enemy:arrow=361 friend:arrow=12

## Motivos de decisión (cambios registrados): ENGAGE 4077, NONE 198, OUT_OF_RANGE 9, TOO_CLOSE 1216

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t543-x-r8-gv12: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
