# Simulación Rally - lote 20261215-113753-t261-tremor-fina

Preset `t261-tremor-fina` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t261-escudos10 | 30 | 87 % ± 6 | 13 % ± 6 | 6.4 ± 0.5 | 0.1 ± 0.1 | 70 ± 5 | 771 ± 26 | 143 ± 7 | 0 % ± 0 | 18.4 ± 0.6 | 13.5 ± 0.5 | 1 |
| t261-escudos12 | 30 | 100 % ± 0 | 0 % ± 0 | 9.4 ± 0.3 | 0.0 ± 0.0 | 60 ± 2 | 712 ± 7 | 132 ± 7 | 0 % ± 0 | 22.7 ± 0.5 | 17.8 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t261-escudos10 semilla 64300: sprint → blue (7/0 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 56 de 56 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t261-escudos10: enemy:mob=37 enemy:tremorzilla_beam=69 env:radiation=3
- t261-escudos12: enemy:mob=14 enemy:tremorzilla_beam=61 env:radiation=4

## Motivos de decisión (cambios registrados): ENGAGE 1317, FORMATION_HOLD 2, LOW_HEALTH_RETREAT 833, NONE 816, SEEK_ENEMY 1021, STUCK 24

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t261-escudos10 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t261-escudos10: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
