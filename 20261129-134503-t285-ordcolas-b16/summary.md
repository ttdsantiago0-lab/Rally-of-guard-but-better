# Simulación Rally - lote 20261129-134503-t285-ordcolas-b16

Preset `t285-ordcolas-b16` · velocidad `sprint` · 161 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t285-avanzar-b16-base | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 39 ± 1 | 1748 ± 6 | 223 ± 2 | 86 % ± 2 | 14.5 ± 1.6 | 13.4 ± 0.7 | 0 |
| t285-avanzar-b16-now | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 38 ± 1 | 1746 ± 4 | 225 ± 3 | 88 % ± 2 | 13.5 ± 1.1 | 12.6 ± 0.6 | 0 |
| t285-avanzar-b16-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 1 | 1747 ± 4 | 227 ± 3 | 94 % ± 1 | 10.3 ± 0.3 | 8.9 ± 0.3 | 0 |
| t285-avanzar-b16-now-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 36 ± 1 | 1749 ± 4 | 226 ± 2 | 94 % ± 1 | 10.2 ± 0.6 | 9.1 ± 0.6 | 0 |
| t285-retirarse-b16-base | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 43 ± 3 | 1753 ± 3 | 224 ± 3 | 89 % ± 1 | 16.0 ± 1.9 | 13.4 ± 0.6 | 0 |
| t285-retirarse-b16-now | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 37 ± 1 | 1742 ± 5 | 225 ± 2 | 92 % ± 1 | 12.4 ± 1.0 | 11.9 ± 0.4 | 0 |
| t285-retirarse-b16-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 36 ± 1 | 1749 ± 6 | 223 ± 2 | 93 % ± 1 | 10.8 ± 0.8 | 10.8 ± 0.4 | 0 |
| t285-retirarse-b16-now-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.1 | 0.0 ± 0.0 | 36 ± 1 | 1748 ± 4 | 225 ± 3 | 93 % ± 1 | 10.4 ± 0.6 | 10.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t285-avanzar-b16-base semilla 28500: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 160 de 160 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t285-avanzar-b16-base: enemy:mob=160
- t285-avanzar-b16-now: enemy:mob=160
- t285-avanzar-b16-nodelay: enemy:mob=160
- t285-avanzar-b16-now-nodelay: enemy:mob=160
- t285-retirarse-b16-base: enemy:mob=160
- t285-retirarse-b16-now: enemy:mob=160
- t285-retirarse-b16-nodelay: enemy:mob=160
- t285-retirarse-b16-now-nodelay: enemy:mob=161

## Motivos de decisión (cambios registrados): ENGAGE 18831, FORMATION_HOLD 527, INSTRUCTION 17584, LOW_HEALTH_RETREAT 234, OUT_OF_RANGE 537, SEEK_ENEMY 295, TOO_CLOSE 311

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
