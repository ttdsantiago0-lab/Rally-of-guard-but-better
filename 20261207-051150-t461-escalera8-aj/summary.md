# Simulación Rally - lote 20261207-051150-t461-escalera8-aj

Preset `t461-escalera8-aj` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t461-c8-s8 | 30 | 80 % ± 7 | 20 % ± 7 | 2.4 ± 0.3 | 0.4 ± 0.2 | 12 ± 0 | 182 ± 2 | 148 ± 5 | 87 % ± 1 | 14.5 ± 0.3 | 5.6 ± 0.2 | 0 |
| t461-s8-c8 | 30 | 17 % ± 7 | 83 % ± 7 | 0.3 ± 0.1 | 2.4 ± 0.2 | 12 ± 0 | 152 ± 4 | 185 ± 2 | 83 % ± 2 | 14.2 ± 0.4 | 5.6 ± 0.1 | 0 |
| t461-c8-s10 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.0 ± 0.1 | 13 ± 0 | 165 ± 3 | 186 ± 1 | 84 % ± 1 | 11.0 ± 0.3 | 4.7 ± 0.1 | 0 |
| t461-s10-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 188 ± 1 | 168 ± 5 | 75 % ± 1 | 15.0 ± 0.2 | 7.8 ± 0.1 | 0 |
| t461-c8-s12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.3 ± 0.2 | 12 ± 0 | 156 ± 4 | 184 ± 1 | 87 % ± 1 | 8.7 ± 0.3 | 4.3 ± 0.1 | 0 |
| t461-s12-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.2 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 185 ± 1 | 158 ± 4 | 70 % ± 1 | 14.5 ± 0.2 | 9.7 ± 0.1 | 0 |
| t461-c8-s14 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.9 ± 0.2 | 12 ± 0 | 149 ± 4 | 184 ± 1 | 87 % ± 1 | 7.8 ± 0.2 | 4.4 ± 0.1 | 0 |
| t461-s14-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 8.7 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 185 ± 1 | 150 ± 4 | 67 % ± 1 | 14.0 ± 0.2 | 10.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t461-c8-s8 semilla 53500: sprint → blue (3/0 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t461-c8-s8: enemy:arrow=167 enemy:mob=1
- t461-s8-c8: enemy:arrow=230
- t461-c8-s10: enemy:arrow=225 enemy:mob=15
- t461-s10-c8: enemy:arrow=184
- t461-c8-s12: enemy:arrow=211 enemy:mob=29
- t461-s12-c8: enemy:arrow=174
- t461-c8-s14: enemy:arrow=207 enemy:mob=33
- t461-s14-c8: enemy:arrow=159

## Motivos de decisión (cambios registrados): ENGAGE 5208, NONE 2, SEEK_ENEMY 10, TOO_CLOSE 696

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t461-c8-s8: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
