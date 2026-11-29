# Simulación Rally - lote 20261129-064241-t268-dung-grupo

Preset `t268-dung-grupo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t268-dung-ac-v8 | 30 | 98 % ± 2 | 2 % ± 2 | 7.5 ± 0.1 | 0.0 ± 0.0 | 25 ± 6 | 207 ± 2 | 31 ± 2 | 64 % ± 1 | 7.3 ± 0.1 | 5.8 ± 0.2 | 0 |
| t268-dung-ac-v8-solo | 30 | 97 % ± 2 | 3 % ± 2 | 7.3 ± 0.2 | 0.1 ± 0.0 | 31 ± 8 | 204 ± 2 | 39 ± 4 | 64 % ± 1 | 7.5 ± 0.2 | 6.6 ± 0.3 | 0 |
| t268-dung-nada-v8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.1 | 0.0 ± 0.0 | 7 ± 0 | 213 ± 1 | 48 ± 2 | 88 % ± 1 | 6.6 ± 0.2 | 7.0 ± 0.2 | 0 |
| t268-dung-nada-v8-solo | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.1 | 0.0 ± 0.0 | 7 ± 0 | 213 ± 1 | 58 ± 3 | 89 % ± 1 | 7.3 ± 0.2 | 7.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t268-dung-ac-v8 semilla 26800: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t268-dung-ac-v8: enemy:mob=14
- t268-dung-ac-v8-solo: enemy:mob=20
- t268-dung-nada-v8: enemy:mob=30
- t268-dung-nada-v8-solo: enemy:mob=45

## Motivos de decisión (cambios registrados): ENGAGE 1098, LOW_HEALTH_RETREAT 218, NONE 2, SEEK_ENEMY 98, STUCK 84, TOO_CLOSE 51

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
