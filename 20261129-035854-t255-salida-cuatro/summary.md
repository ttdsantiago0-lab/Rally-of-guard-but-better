# Simulación Rally - lote 20261129-035854-t255-salida-cuatro

Preset `t255-salida-cuatro` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t255-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 14 ± 0 | 216 ± 2 | 7 ± 1 | 95 % ± 1 | 8.2 ± 0.1 | 4.8 ± 0.1 | 0 |
| t255-retirar | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 2.7 ± 0.2 | 120 ± 0 | 40 ± 7 | 14 ± 2 | 52 % ± 9 | 13.6 ± 0.9 | 16.1 ± 0.7 | 0 |
| t255-retirar-solo | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 2.3 ± 0.2 | 120 ± 0 | 39 ± 5 | 15 ± 3 | 58 % ± 9 | 13.5 ± 0.7 | 14.1 ± 0.6 | 0 |
| t255-retirar-tarde | 30 | 58 % ± 3 | 42 % ± 3 | 4.0 ± 0.0 | 1.5 ± 0.2 | 110 ± 5 | 171 ± 4 | 17 ± 2 | 95 % ± 1 | 16.6 ± 0.8 | 16.0 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t255-pelear semilla 25500: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 245, INSTRUCTION 360, ORDER_OVERRIDE 528, SEEK_ENEMY 1, STUCK 171, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t255-retirar: 30/30 corridas llegaron al tope de tiempo
- t255-retirar-solo: 30/30 corridas llegaron al tope de tiempo
- t255-retirar-tarde: 25/30 corridas llegaron al tope de tiempo
