# Simulación Rally - lote 20261130-051302-t297-arcopies-avanzar

Preset `t297-arcopies-avanzar` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t297-avanzar-b100-base | 30 | 100 % ± 0 | 0 % ± 0 | 46.4 ± 0.6 | 0.0 ± 0.0 | 54 ± 1 | 10839 ± 11 | 1491 ± 17 | 94 % ± 1 | 11.2 ± 0.8 | 10.3 ± 0.4 | 0 |
| t297-avanzar-b100-bowwalk | 30 | 100 % ± 0 | 0 % ± 0 | 44.7 ± 0.8 | 0.0 ± 0.0 | 53 ± 1 | 10831 ± 9 | 1536 ± 19 | 96 % ± 1 | 10.4 ± 0.6 | 10.2 ± 0.4 | 0 |
| t297-avanzar-b100-now-nodelay | 30 | 100 % ± 0 | 0 % ± 0 | 38.8 ± 1.3 | 0.0 ± 0.0 | 57 ± 1 | 10850 ± 6 | 1699 ± 36 | 95 % ± 1 | 12.3 ± 0.9 | 13.0 ± 0.5 | 0 |
| t297-avanzar-b100-now-nodelay-bowwalk | 30 | 100 % ± 0 | 0 % ± 0 | 37.3 ± 1.3 | 0.0 ± 0.0 | 57 ± 1 | 10845 ± 10 | 1732 ± 34 | 95 % ± 0 | 11.2 ± 0.6 | 14.0 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t297-avanzar-b100-base semilla 29700: sprint → blue (50/0 vivos), normal → blue (50/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t297-avanzar-b100-base: enemy:mob=1608
- t297-avanzar-b100-bowwalk: enemy:mob=1659
- t297-avanzar-b100-now-nodelay: enemy:mob=1837
- t297-avanzar-b100-now-nodelay-bowwalk: enemy:mob=1882

## Motivos de decisión (cambios registrados): ENGAGE 152435, FORMATION_HOLD 2115, INSTRUCTION 148854, LOW_HEALTH_RETREAT 1004, OUT_OF_RANGE 4464, SEEK_ENEMY 683, TOO_CLOSE 4280

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
