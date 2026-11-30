# Simulación Rally - lote 20261130-043437-t291-salida-caido-vind

Preset `t291-salida-caido-vind` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t291-vind-utilitaria | 30 | 50 % ± 0 | 50 % ± 0 | 3.3 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 7 ± 1 | 88 ± 12 | 0 % ± 0 | 7.7 ± 0.1 | 3.0 ± 0.4 | 0 |
| t291-vind-moralista | 30 | 50 % ± 0 | 50 % ± 0 | 3.2 ± 0.1 | 7.9 ± 0.0 | 120 ± 0 | 9 ± 2 | 104 ± 14 | 0 % ± 0 | 8.0 ± 0.1 | 3.3 ± 0.6 | 0 |
| t291-vind-moralista-solo | 30 | 50 % ± 0 | 50 % ± 0 | 3.0 ± 0.2 | 7.8 ± 0.1 | 120 ± 0 | 14 ± 3 | 133 ± 21 | 13 % ± 6 | 8.7 ± 0.5 | 4.0 ± 0.7 | 0 |
| t291-vind-sin-caido | 30 | 50 % ± 0 | 50 % ± 0 | 3.3 ± 0.1 | 7.9 ± 0.0 | 120 ± 0 | 12 ± 3 | 24 ± 4 | 13 % ± 6 | 8.1 ± 0.1 | 4.2 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t291-vind-utilitaria semilla 29100: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t291-vind-utilitaria: enemy:mob=21
- t291-vind-moralista: enemy:mob=25
- t291-vind-moralista-solo: enemy:mob=31
- t291-vind-sin-caido: enemy:mob=22

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 484

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t291-vind-utilitaria: 30/30 corridas llegaron al tope de tiempo
- t291-vind-moralista: 30/30 corridas llegaron al tope de tiempo
- t291-vind-moralista-solo: 30/30 corridas llegaron al tope de tiempo
- t291-vind-sin-caido: 30/30 corridas llegaron al tope de tiempo
