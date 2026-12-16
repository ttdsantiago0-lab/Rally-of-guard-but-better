# Simulación Rally - lote 20261216-091055-t533-paq-gvg

Preset `t533-paq-gvg` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t533-paq-gv8-def | 30 | 23 % ± 8 | 77 % ± 8 | 1.0 ± 0.4 | 3.3 ± 0.4 | 16 ± 0 | 147 ± 6 | 180 ± 4 | 0 % ± 0 | 3.6 ± 0.1 | 4.5 ± 0.2 | 0 |
| t533-paq-gv8-paq | 30 | 17 % ± 7 | 83 % ± 7 | 0.5 ± 0.3 | 3.8 ± 0.4 | 16 ± 0 | 146 ± 6 | 186 ± 3 | 0 % ± 0 | 3.6 ± 0.1 | 4.4 ± 0.2 | 0 |
| t533-paq-gv12-def | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.0 ± 0.2 | 13 ± 0 | 112 ± 3 | 192 ± 0 | 0 % ± 0 | 3.1 ± 0.1 | 4.6 ± 0.2 | 0 |
| t533-paq-gv12-paq | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.2 | 12 ± 0 | 112 ± 4 | 192 ± 0 | 0 % ± 0 | 3.0 ± 0.1 | 4.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t533-paq-gv8-def semilla 73100: sprint → blue (3/0 vivos), normal → red (0/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 12 de 12 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t533-paq-gv8-def: enemy:mob=210
- t533-paq-gv8-paq: enemy:mob=224
- t533-paq-gv12-def: enemy:mob=240
- t533-paq-gv12-paq: enemy:mob=240

## Motivos de decisión (cambios registrados): ENGAGE 998, LOW_HEALTH_RETREAT 938, NONE 216

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t533-paq-gv8-def: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
