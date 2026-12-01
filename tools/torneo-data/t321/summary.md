# Simulación Rally - lote 20261201-015059-t321-cab-pareja

Preset `t321-cab-pareja` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t321-r6 | 30 | 92 % ± 5 | 8 % ± 5 | 4.6 ± 0.4 | 0.2 ± 0.1 | 41 ± 7 | 140 ± 2 | 98 ± 8 | 0 % ± 0 | 11.4 ± 0.1 | 4.3 ± 0.5 | 0 |
| t321-r6-nosync | 30 | 73 % ± 7 | 27 % ± 7 | 2.6 ± 0.4 | 1.0 ± 0.3 | 63 ± 10 | 126 ± 4 | 145 ± 7 | 0 % ± 0 | 11.0 ± 0.1 | 3.2 ± 0.4 | 0 |
| t321-r8 | 30 | 63 % ± 7 | 37 % ± 7 | 2.7 ± 0.4 | 1.5 ± 0.3 | 78 ± 14 | 165 ± 5 | 142 ± 7 | 0 % ± 0 | 10.9 ± 0.2 | 4.7 ± 0.7 | 0 |
| t321-r8-nosync | 30 | 35 % ± 8 | 65 % ± 8 | 1.0 ± 0.3 | 2.9 ± 0.4 | 67 ± 12 | 141 ± 6 | 177 ± 5 | 0 % ± 0 | 10.6 ± 0.2 | 3.8 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t321-r6 semilla 32100: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t321-r6: enemy:mob=103
- t321-r6-nosync: enemy:mob=163
- t321-r8: enemy:mob=159
- t321-r8-nosync: enemy:mob=210

## Motivos de decisión (cambios registrados): ENGAGE 980, FORMATION_HOLD 297, LOW_HEALTH_RETREAT 56, SEEK_ENEMY 46

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
