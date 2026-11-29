# Simulación Rally - lote 20261129-044626-t259-tremor-curva

Preset `t259-tremor-curva` · velocidad `sprint` · 94 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t259-escudos8 | 30 | 70 % ± 9 | 30 % ± 9 | 4.5 ± 0.6 | 0.3 ± 0.1 | 69 ± 5 | 683 ± 24 | 124 ± 7 | 0 % ± 0 | 14.3 ± 0.6 | 8.9 ± 0.5 | 1 |
| t259-escudos12 | 30 | 100 % ± 0 | 0 % ± 0 | 10.1 ± 0.3 | 0.0 ± 0.0 | 56 ± 1 | 694 ± 6 | 113 ± 7 | 0 % ± 0 | 23.5 ± 0.6 | 18.8 ± 0.7 | 2 |
| t259-escudos16 | 30 | 98 % ± 2 | 2 % ± 2 | 12.5 ± 0.5 | 0.0 ± 0.0 | 71 ± 9 | 717 ± 15 | 147 ± 10 | 0 % ± 0 | 30.5 ± 1.1 | 23.7 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t259-escudos8 semilla 25900: sprint → blue (7/0 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 81 de 81 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t259-escudos8: enemy:mob=25 enemy:tremorzilla_beam=76 env:radiation=3
- t259-escudos12: enemy:mob=13 enemy:tremorzilla_beam=42 env:radiation=2
- t259-escudos16: enemy:mob=27 enemy:tremorzilla_beam=76 env:radiation=2

## Motivos de decisión (cambios registrados): ENGAGE 2158, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 1103, NONE 1691, SEEK_ENEMY 1669, STUCK 120

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t259-escudos12 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t259-escudos8 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t259-escudos8: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
