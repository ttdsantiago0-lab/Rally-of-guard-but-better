# Simulación Rally - lote 20261129-134509-t286-refugio-vuelve

Preset `t286-refugio-vuelve` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t286-pill-base | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 2.7 ± 0.2 | 120 ± 0 | 32 ± 6 | 12 ± 2 | 40 % ± 9 | 12.9 ± 0.8 | 15.3 ± 0.7 | 0 |
| t286-pill-repath | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 3.3 ± 0.3 | 120 ± 0 | 34 ± 4 | 10 ± 1 | 17 % ± 7 | 9.2 ± 0.4 | 6.6 ± 0.2 | 0 |
| t286-pill-repath-deaf | 30 | 52 % ± 2 | 48 % ± 2 | 4.0 ± 0.0 | 4.7 ± 0.4 | 120 ± 0 | 16 ± 4 | 10 ± 3 | 22 % ± 7 | 7.6 ± 0.3 | 5.7 ± 0.1 | 0 |
| t286-vind-base | 30 | 47 % ± 2 | 53 % ± 2 | 2.0 ± 0.2 | 7.8 ± 0.1 | 118 ± 2 | 16 ± 3 | 57 ± 6 | 10 % ± 6 | 9.2 ± 0.6 | 14.1 ± 2.2 | 0 |
| t286-vind-repath | 30 | 50 % ± 0 | 50 % ± 0 | 3.1 ± 0.1 | 7.9 ± 0.1 | 120 ± 0 | 13 ± 3 | 26 ± 4 | 10 % ± 6 | 8.3 ± 0.2 | 4.5 ± 0.8 | 0 |
| t286-vind-repath-deaf | 30 | 50 % ± 0 | 50 % ± 0 | 3.2 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 9 ± 1 | 23 ± 4 | 3 % ± 3 | 8.1 ± 0.2 | 3.4 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t286-pill-base semilla 25500: sprint → draw (4/4 vivos), normal → draw (4/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 178 de 178 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t286-vind-base: enemy:mob=60
- t286-vind-repath: enemy:mob=27
- t286-vind-repath-deaf: enemy:mob=25

## Motivos de decisión (cambios registrados): INSTRUCTION 724, ORDER_OVERRIDE 807, STUCK 84

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t286-pill-base: 30/30 corridas llegaron al tope de tiempo
- t286-pill-repath: 28/30 corridas llegaron al tope de tiempo
- t286-pill-repath-deaf: 29/30 corridas llegaron al tope de tiempo
- t286-vind-base: 28/30 corridas llegaron al tope de tiempo
- t286-vind-repath: 30/30 corridas llegaron al tope de tiempo
- t286-vind-repath-deaf: 30/30 corridas llegaron al tope de tiempo
