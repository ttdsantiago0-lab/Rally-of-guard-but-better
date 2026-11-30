# Simulación Rally - lote 20261130-043454-t289-repath-defecto

Preset `t289-repath-defecto` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t289-pill-defecto | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 2.8 ± 0.3 | 119 ± 1 | 44 ± 6 | 13 ± 2 | 17 % ± 7 | 9.1 ± 0.6 | 7.1 ± 0.2 | 0 |
| t289-pill-etiqueta | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 3.0 ± 0.3 | 119 ± 1 | 36 ± 5 | 10 ± 2 | 3 % ± 3 | 10.0 ± 0.4 | 7.1 ± 0.3 | 0 |
| t289-pill-apagado | 30 | 52 % ± 2 | 48 % ± 2 | 4.0 ± 0.0 | 2.7 ± 0.2 | 118 ± 2 | 32 ± 6 | 11 ± 1 | 46 % ± 9 | 11.7 ± 0.9 | 13.8 ± 0.6 | 0 |
| t289-vind-defecto | 30 | 50 % ± 0 | 50 % ± 0 | 3.3 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 6 ± 1 | 19 ± 3 | 7 % ± 5 | 7.9 ± 0.1 | 3.0 ± 0.2 | 0 |
| t289-vind-etiqueta | 30 | 50 % ± 0 | 50 % ± 0 | 2.9 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 10 ± 2 | 28 ± 3 | 10 % ± 6 | 8.2 ± 0.2 | 3.2 ± 0.4 | 0 |
| t289-vind-apagado | 30 | 45 % ± 3 | 55 % ± 3 | 1.9 ± 0.2 | 7.7 ± 0.1 | 115 ± 3 | 22 ± 2 | 60 ± 5 | 3 % ± 3 | 11.3 ± 1.2 | 13.4 ± 2.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t289-pill-defecto semilla 28900: sprint → draw (4/1 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 177 de 177 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t289-vind-defecto: enemy:mob=22
- t289-vind-etiqueta: enemy:mob=32
- t289-vind-apagado: enemy:mob=62

## Motivos de decisión (cambios registrados): INSTRUCTION 724, ORDER_OVERRIDE 795, STUCK 72

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t289-pill-defecto: 28/30 corridas llegaron al tope de tiempo
- t289-pill-etiqueta: 28/30 corridas llegaron al tope de tiempo
- t289-pill-apagado: 29/30 corridas llegaron al tope de tiempo
- t289-vind-defecto: 30/30 corridas llegaron al tope de tiempo
- t289-vind-etiqueta: 30/30 corridas llegaron al tope de tiempo
- t289-vind-apagado: 27/30 corridas llegaron al tope de tiempo
- t289-pill-defecto: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
