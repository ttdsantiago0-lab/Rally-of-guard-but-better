# Simulación Rally - lote 20261129-052420-t261-tremor-fina

Preset `t261-tremor-fina` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t261-escudos10 | 30 | 93 % ± 5 | 7 % ± 5 | 6.9 ± 0.5 | 0.1 ± 0.0 | 65 ± 5 | 768 ± 24 | 134 ± 8 | 0 % ± 0 | 19.2 ± 0.6 | 14.5 ± 0.5 | 1 |
| t261-escudos12 | 30 | 100 % ± 0 | 0 % ± 0 | 8.9 ± 0.4 | 0.0 ± 0.0 | 58 ± 2 | 717 ± 11 | 134 ± 7 | 0 % ± 0 | 22.2 ± 0.5 | 17.3 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t261-escudos10 semilla 25900: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t261-escudos10: enemy:mob=28 enemy:tremorzilla_beam=65 env:radiation=1
- t261-escudos12: enemy:mob=16 enemy:tremorzilla_beam=73 env:radiation=3

## Motivos de decisión (cambios registrados): ENGAGE 1401, FORMATION_HOLD 2, LOW_HEALTH_RETREAT 665, NONE 867, SEEK_ENEMY 873, STUCK 63

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t261-escudos10 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
