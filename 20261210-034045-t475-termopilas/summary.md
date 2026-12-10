# Simulación Rally - lote 20261210-034045-t475-termopilas

Preset `t475-termopilas` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t475-puente-mantiene | 30 | 97 % ± 3 | 3 % ± 3 | 3.5 ± 0.1 | 0.3 ± 0.3 | 48 ± 3 | 756 ± 12 | 110 ± 3 | 89 % ± 1 | 17.5 ± 1.5 | 16.1 ± 1.3 | 0 |
| t475-llano-mantiene | 30 | 95 % ± 4 | 5 % ± 4 | 2.7 ± 0.2 | 0.3 ± 0.3 | 104 ± 8 | 873 ± 4 | 144 ± 5 | 92 % ± 1 | 14.5 ± 1.4 | 24.3 ± 1.6 | 0 |
| t475-puente-avanza | 30 | 100 % ± 0 | 0 % ± 0 | 3.1 ± 0.2 | 0.0 ± 0.0 | 66 ± 7 | 777 ± 12 | 123 ± 4 | 90 % ± 1 | 19.3 ± 1.9 | 17.4 ± 1.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t475-puente-mantiene semilla 57200: sprint → blue (3/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t475-puente-mantiene: enemy:mob=120 env:lava=15
- t475-llano-mantiene: enemy:mob=159
- t475-puente-avanza: enemy:mob=134 env:lava=13

## Motivos de decisión (cambios registrados): ENGAGE 1620, FORMATION_HOLD 500, INSTRUCTION 1679, LOW_HEALTH_RETREAT 22, OUT_OF_RANGE 252, SEEK_ENEMY 832, TOO_CLOSE 47

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t475-puente-mantiene - 11 % de las bajas azules ({enemy:mob=120.0, env:lava=15.0})
