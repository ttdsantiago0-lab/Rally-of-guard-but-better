# Simulación Rally - lote 20261201-030128-t327-equivale

Preset `t327-equivale` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t327-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 23.7 ± 0.5 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 503 ± 6 | 0 % ± 0 | 4.8 ± 0.1 | 10.4 ± 0.1 | 0 |
| t327-c32-s40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 19.5 ± 0.8 | 16 ± 0 | 714 ± 9 | 768 ± 0 | 0 % ± 0 | 3.5 ± 0.0 | 10.8 ± 0.3 | 0 |
| t327-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 42.2 ± 0.4 | 12 ± 0 | 564 ± 5 | 768 ± 0 | 0 % ± 0 | 3.4 ± 0.0 | 9.9 ± 0.2 | 0 |
| t327-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.9 ± 1.0 | 14 ± 0 | 604 ± 9 | 768 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 8.5 ± 0.2 | 0 |
| t327-s40-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 19.8 ± 0.7 | 0.0 ± 0.0 | 16 ± 0 | 768 ± 0 | 713 ± 8 | 0 % ± 0 | 5.3 ± 0.1 | 9.4 ± 0.1 | 0 |
| t327-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 41.0 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 768 ± 0 | 567 ± 5 | 0 % ± 0 | 5.3 ± 0.2 | 10.4 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t327-c32-s32 semilla 32700: sprint → blue (26/0 vivos), normal → blue (21/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t327-c32-s32: enemy:mob=248
- t327-c32-s40: enemy:mob=960
- t327-c32-s48: enemy:mob=960
- t327-s32-c32: enemy:mob=960
- t327-s40-c32: enemy:mob=607
- t327-s48-c32: enemy:mob=209

## Motivos de decisión (cambios registrados): ENGAGE 13074, NONE 155, SEEK_ENEMY 756

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
