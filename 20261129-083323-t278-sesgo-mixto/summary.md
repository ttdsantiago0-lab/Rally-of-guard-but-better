# Simulación Rally - lote 20261129-083323-t278-sesgo-mixto

Preset `t278-sesgo-mixto` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t278-8-gv-gv | 30 | 43 % ± 9 | 57 % ± 9 | 1.7 ± 0.4 | 2.1 ± 0.4 | 35 ± 3 | 154 ± 6 | 159 ± 6 | 0 % ± 0 | 6.3 ± 0.3 | 7.8 ± 0.5 | 0 |
| t278-8-sync-gv | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 184 ± 1 | 39 ± 3 | 67 % ± 2 | 11.4 ± 0.6 | 9.8 ± 0.3 | 0 |
| t278-8-gv-sync | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.8 ± 0.1 | 13 ± 0 | 38 ± 3 | 184 ± 1 | 0 % ± 0 | 6.5 ± 0.1 | 6.0 ± 0.2 | 0 |
| t278-32-gv-gv | 30 | 60 % ± 9 | 40 % ± 9 | 5.2 ± 1.1 | 4.4 ± 1.1 | 42 ± 2 | 675 ± 19 | 667 ± 17 | 0 % ± 0 | 6.2 ± 0.3 | 11.9 ± 0.5 | 0 |
| t278-32-sync-gv | 30 | 100 % ± 0 | 0 % ± 0 | 30.8 ± 0.2 | 0.0 ± 0.0 | 15 ± 0 | 735 ± 2 | 140 ± 5 | 68 % ± 2 | 11.3 ± 0.4 | 13.6 ± 0.2 | 0 |
| t278-32-gv-sync | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 31.3 ± 0.2 | 15 ± 0 | 136 ± 5 | 732 ± 2 | 0 % ± 0 | 5.7 ± 0.1 | 11.2 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t278-8-gv-gv semilla 28000: sprint → red (0/1 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t278-8-gv-gv: enemy:arrow=35 enemy:mob=151 friend:arrow=3
- t278-8-sync-gv: enemy:arrow=2 enemy:mob=4
- t278-8-gv-sync: enemy:arrow=144 enemy:mob=95 friend:arrow=1
- t278-32-gv-gv: enemy:arrow=69 enemy:mob=719 friend:arrow=17
- t278-32-sync-gv: enemy:arrow=4 enemy:mob=33
- t278-32-gv-sync: enemy:arrow=454 enemy:mob=506

## Motivos de decisión (cambios registrados): ENGAGE 3047, NONE 591, OUT_OF_RANGE 97, TOO_CLOSE 319

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t278-8-gv-gv: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
