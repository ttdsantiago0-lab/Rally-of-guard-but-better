# Simulación Rally - lote 20261201-021529-t322-vigente-mantener

Preset `t322-vigente-mantener` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t322-mantener_linea-b16-hoy | 30 | 95 % ± 3 | 5 % ± 3 | 7.3 ± 0.2 | 0.5 ± 0.3 | 80 ± 5 | 1737 ± 6 | 247 ± 5 | 85 % ± 1 | 27.0 ± 1.8 | 21.4 ± 1.0 | 0 |
| t322-mantener_linea-b16-ayer | 30 | 88 % ± 4 | 12 % ± 4 | 6.8 ± 0.2 | 0.5 ± 0.2 | 91 ± 4 | 1743 ± 4 | 264 ± 6 | 84 % ± 1 | 25.5 ± 1.4 | 23.1 ± 1.1 | 0 |
| t322-mantener_linea-b64-hoy | 30 | 92 % ± 3 | 8 % ± 3 | 24.9 ± 1.2 | 0.3 ± 0.1 | 96 ± 4 | 6939 ± 9 | 1145 ± 36 | 87 % ± 1 | 20.7 ± 1.6 | 19.1 ± 1.1 | 0 |
| t322-mantener_linea-b64-ayer | 30 | 87 % ± 4 | 13 % ± 4 | 25.3 ± 1.0 | 0.7 ± 0.3 | 106 ± 3 | 6950 ± 9 | 1129 ± 31 | 87 % ± 1 | 24.9 ± 1.5 | 19.3 ± 0.9 | 0 |
| t322-mantener_linea-b100-hoy | 30 | 78 % ± 5 | 22 % ± 5 | 35.3 ± 1.9 | 3.2 ± 1.1 | 109 ± 3 | 10806 ± 21 | 1833 ± 57 | 88 % ± 1 | 20.4 ± 1.4 | 17.8 ± 1.1 | 0 |
| t322-mantener_linea-b100-ayer | 30 | 80 % ± 5 | 20 % ± 5 | 37.6 ± 1.5 | 3.2 ± 1.9 | 106 ± 3 | 10805 ± 36 | 1762 ± 45 | 88 % ± 1 | 21.6 ± 1.4 | 15.9 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t322-mantener_linea-b16-hoy semilla 32200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t322-mantener_linea-b16-hoy: enemy:mob=262
- t322-mantener_linea-b16-ayer: enemy:mob=276
- t322-mantener_linea-b64-hoy: enemy:mob=1172
- t322-mantener_linea-b64-ayer: enemy:mob=1162
- t322-mantener_linea-b100-hoy: enemy:mob=1942
- t322-mantener_linea-b100-ayer: enemy:mob=1873

## Motivos de decisión (cambios registrados): ENGAGE 29368, FORMATION_HOLD 8472, INSTRUCTION 7216, LOW_HEALTH_RETREAT 970, OUT_OF_RANGE 8386, SEEK_ENEMY 11729, TOO_CLOSE 483

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
