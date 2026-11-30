# Simulación Rally - lote 20261130-064627-t300-bowwalk-escala

Preset `t300-bowwalk-escala` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t300-avanzar-b16-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.0 | 0.0 ± 0.0 | 37 ± 1 | 1748 ± 3 | 226 ± 2 | 91 % ± 1 | 11.6 ± 0.4 | 11.1 ± 0.5 | 0 |
| t300-avanzar-b16-juego | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 36 ± 0 | 1746 ± 4 | 223 ± 2 | 92 % ± 1 | 10.8 ± 0.3 | 10.0 ± 0.4 | 0 |
| t300-avanzar-b64-base | 30 | 100 % ± 0 | 0 % ± 0 | 31.3 ± 0.3 | 0.0 ± 0.0 | 44 ± 1 | 6949 ± 8 | 927 ± 8 | 95 % ± 1 | 9.9 ± 0.7 | 10.4 ± 0.4 | 0 |
| t300-avanzar-b64-juego | 30 | 100 % ± 0 | 0 % ± 0 | 31.5 ± 0.2 | 0.0 ± 0.0 | 43 ± 1 | 6966 ± 8 | 920 ± 7 | 95 % ± 1 | 10.3 ± 0.6 | 10.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t300-avanzar-b16-base semilla 30300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t300-avanzar-b16-base: enemy:mob=242
- t300-avanzar-b16-juego: enemy:mob=240
- t300-avanzar-b64-base: enemy:mob=981
- t300-avanzar-b64-juego: enemy:mob=974

## Motivos de decisión (cambios registrados): ENGAGE 45933, FORMATION_HOLD 386, INSTRUCTION 42618, LOW_HEALTH_RETREAT 443, OUT_OF_RANGE 724, SEEK_ENEMY 119, TOO_CLOSE 727

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
