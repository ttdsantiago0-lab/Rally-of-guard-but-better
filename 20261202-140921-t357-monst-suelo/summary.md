# Simulación Rally - lote 20261202-140921-t357-monst-suelo

Preset `t357-monst-suelo` · velocidad `sprint` · 100 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t357-monst-b1 | 29 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 1.0 ± 0.0 | 155 ± 3 | 415 ± 14 | 89 ± 1 | 0 % ± 0 | 9.8 ± 0.3 | 0.0 ± 0.0 | 10 |
| t357-monst-b2 | 30 | 90 % ± 6 | 10 % ± 6 | 1.8 ± 0.1 | 0.1 ± 0.1 | 123 ± 4 | 609 ± 4 | 136 ± 4 | 0 % ± 0 | 9.4 ± 0.2 | 6.0 ± 0.2 | 0 |
| t357-monst-b3 | 30 | 100 % ± 0 | 0 % ± 0 | 2.9 ± 0.0 | 0.0 ± 0.0 | 87 ± 2 | 607 ± 2 | 137 ± 4 | 0 % ± 0 | 9.2 ± 0.2 | 5.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t357-monst-b1 semilla 36200: sprint → draw (1/1 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t357-monst-b1: enemy:mob=22 env:lava=1 env:onFire=6
- t357-monst-b2: enemy:mob=7
- t357-monst-b3: enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 528, LOW_HEALTH_RETREAT 570, NONE 15, SEEK_ENEMY 279, STUCK 49

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t357-monst-b1 - 10 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t357-monst-b1 - 24 % de las bajas azules ({enemy:mob=22.0, env:lava=1.0, env:onFire=6.0})
