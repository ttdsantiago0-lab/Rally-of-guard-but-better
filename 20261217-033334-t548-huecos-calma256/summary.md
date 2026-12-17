# Simulación Rally - lote 20261217-033334-t548-huecos-calma256

Preset `t548-huecos-calma256` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t548-calma-256-base | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.6 ± 0.0 | 0 |
| t548-calma-256-centro | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.3 ± 0.0 | 0 |
| t548-calma-256-centro-plan | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.3 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t548-calma-256-base semilla 76100: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Motivos de decisión (cambios registrados): FORMATION_HOLD 310186, INSTRUCTION 310248, STUCK 134

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t548-calma-256-base: 30/30 corridas llegaron al tope de tiempo
- t548-calma-256-centro: 30/30 corridas llegaron al tope de tiempo
- t548-calma-256-centro-plan: 30/30 corridas llegaron al tope de tiempo
