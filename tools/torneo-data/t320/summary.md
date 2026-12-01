# Simulación Rally - lote 20261201-012739-t320-retira-ya

Preset `t320-retira-ya` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t320-retirarse-b64-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 31.4 ± 0.2 | 0.0 ± 0.0 | 44 ± 1 | 6971 ± 6 | 929 ± 6 | 95 % ± 0 | 11.2 ± 0.8 | 11.7 ± 0.2 | 0 |
| t320-retirarse-b64-nodelay | 30 | 100 % ± 0 | 0 % ± 0 | 31.5 ± 0.2 | 0.0 ± 0.0 | 43 ± 1 | 6957 ± 7 | 936 ± 8 | 96 % ± 0 | 10.5 ± 0.7 | 12.0 ± 0.2 | 0 |
| t320-retirarse-b64-ya | 30 | 100 % ± 0 | 0 % ± 0 | 30.8 ± 0.3 | 0.0 ± 0.0 | 47 ± 1 | 6964 ± 6 | 950 ± 11 | 95 % ± 0 | 12.1 ± 0.9 | 11.6 ± 0.2 | 0 |
| t320-retirarse-b100-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 45.7 ± 0.6 | 0.0 ± 0.0 | 60 ± 2 | 10862 ± 8 | 1520 ± 17 | 95 % ± 1 | 16.0 ± 1.2 | 12.5 ± 0.4 | 0 |
| t320-retirarse-b100-nodelay | 30 | 100 % ± 0 | 0 % ± 0 | 39.8 ± 1.3 | 0.0 ± 0.0 | 58 ± 1 | 10873 ± 11 | 1682 ± 40 | 95 % ± 0 | 12.4 ± 0.6 | 12.6 ± 0.3 | 0 |
| t320-retirarse-b100-ya | 30 | 100 % ± 0 | 0 % ± 0 | 38.5 ± 1.3 | 0.0 ± 0.0 | 60 ± 2 | 10875 ± 11 | 1708 ± 34 | 96 % ± 0 | 12.9 ± 0.6 | 12.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t320-retirarse-b64-hoy semilla 32000: sprint → blue (32/0 vivos), normal → blue (31/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t320-retirarse-b64-hoy: enemy:mob=977
- t320-retirarse-b64-nodelay: enemy:mob=976
- t320-retirarse-b64-ya: enemy:mob=997
- t320-retirarse-b100-hoy: enemy:mob=1628
- t320-retirarse-b100-nodelay: enemy:mob=1805
- t320-retirarse-b100-ya: enemy:mob=1846

## Motivos de decisión (cambios registrados): ENGAGE 189314, FORMATION_HOLD 14800, INSTRUCTION 198405, LOW_HEALTH_RETREAT 1413, OUT_OF_RANGE 1957, SEEK_ENEMY 3527, TOO_CLOSE 4819

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t320-retirarse-b100-nodelay: pico de Rally 22 ms en un tick (media de picos)
- t320-retirarse-b100-ya: pico de Rally 22 ms en un tick (media de picos)
