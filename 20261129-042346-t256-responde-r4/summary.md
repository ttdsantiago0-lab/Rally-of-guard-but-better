# Simulación Rally - lote 20261129-042346-t256-responde-r4

Preset `t256-responde-r4` · velocidad `sprint` · 241 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t256-avanzar-b16-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 37 ± 1 | 1740 ± 3 | 224 ± 3 | 91 % ± 1 | 11.8 ± 0.6 | 11.8 ± 0.6 | 0 |
| t256-avanzar-b64-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 31.3 ± 0.2 | 0.0 ± 0.0 | 45 ± 1 | 6952 ± 7 | 934 ± 7 | 94 % ± 1 | 11.6 ± 0.9 | 10.6 ± 0.3 | 0 |
| t256-avanzar-b100-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 46.6 ± 0.8 | 0.0 ± 0.0 | 53 ± 1 | 10847 ± 10 | 1470 ± 22 | 95 % ± 1 | 11.1 ± 1.1 | 10.1 ± 0.5 | 0 |
| t256-mantener_linea-b16-r4 | 20 | 90 % ± 5 | 10 % ± 5 | 7.2 ± 0.2 | 1.5 ± 0.7 | 94 ± 5 | 1725 ± 12 | 251 ± 7 | 85 % ± 1 | 29.7 ± 2.3 | 23.4 ± 1.2 | 0 |
| t256-mantener_linea-b64-r4 | 20 | 70 % ± 6 | 30 % ± 6 | 24.5 ± 1.3 | 2.1 ± 0.6 | 110 ± 4 | 6944 ± 13 | 1155 ± 40 | 88 % ± 1 | 24.2 ± 2.2 | 19.8 ± 1.1 | 0 |
| t256-mantener_linea-b100-r4 | 20 | 78 % ± 6 | 23 % ± 6 | 36.7 ± 2.2 | 2.9 ± 1.2 | 99 ± 6 | 10788 ± 26 | 1807 ± 71 | 88 % ± 1 | 17.9 ± 1.6 | 17.4 ± 1.5 | 0 |
| t256-retirarse-b16-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.1 | 0.0 ± 0.0 | 39 ± 1 | 1745 ± 4 | 225 ± 2 | 89 % ± 1 | 12.3 ± 0.8 | 12.8 ± 0.5 | 0 |
| t256-retirarse-b64-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 31.4 ± 0.3 | 0.0 ± 0.0 | 45 ± 2 | 6961 ± 10 | 940 ± 9 | 95 % ± 1 | 11.0 ± 1.1 | 10.6 ± 0.4 | 0 |
| t256-retirarse-b100-r4 | 20 | 100 % ± 0 | 0 % ± 0 | 44.8 ± 1.0 | 0.0 ± 0.0 | 58 ± 2 | 10851 ± 11 | 1536 ± 27 | 95 % ± 1 | 13.6 ± 1.3 | 10.6 ± 0.5 | 0 |
| t256-flanquear-b16-r4 | 20 | 98 % ± 3 | 3 % ± 3 | 7.7 ± 0.1 | 0.1 ± 0.0 | 60 ± 4 | 1740 ± 5 | 238 ± 6 | 83 % ± 1 | 18.8 ± 2.0 | 19.3 ± 1.4 | 0 |
| t256-flanquear-b64-r4 | 20 | 93 % ± 4 | 8 % ± 4 | 19.9 ± 1.7 | 4.2 ± 3.7 | 85 ± 5 | 6897 ± 56 | 1293 ± 47 | 87 % ± 1 | 14.8 ± 1.2 | 20.4 ± 1.3 | 0 |
| t256-flanquear-b100-r4 | 20 | 68 % ± 5 | 33 % ± 5 | 18.8 ± 2.9 | 28.1 ± 11.2 | 108 ± 4 | 10408 ± 197 | 2311 ± 76 | 91 % ± 1 | 13.0 ± 1.6 | 22.8 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t256-avanzar-b16-r4 semilla 25600: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 240 de 240 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t256-avanzar-b16-r4: enemy:mob=160
- t256-avanzar-b64-r4: enemy:mob=654
- t256-avanzar-b100-r4: enemy:mob=1068
- t256-mantener_linea-b16-r4: enemy:mob=177
- t256-mantener_linea-b64-r4: enemy:mob=790
- t256-mantener_linea-b100-r4: enemy:mob=1266
- t256-retirarse-b16-r4: enemy:mob=161
- t256-retirarse-b64-r4: enemy:mob=652
- t256-retirarse-b100-r4: enemy:mob=1104
- t256-flanquear-b16-r4: enemy:mob=166
- t256-flanquear-b64-r4: enemy:mob=882
- t256-flanquear-b100-r4: enemy:mob=1624

## Motivos de decisión (cambios registrados): ENGAGE 139202, FORMATION_HOLD 8972, INSTRUCTION 147995, LOW_HEALTH_RETREAT 1337, OUT_OF_RANGE 13737, SEEK_ENEMY 14168, TOO_CLOSE 2124

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t256-mantener_linea-b64-r4: 12/20 corridas llegaron al tope de tiempo
- t256-flanquear-b100-r4: 13/20 corridas llegaron al tope de tiempo
