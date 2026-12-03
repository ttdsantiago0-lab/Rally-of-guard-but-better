# Simulación Rally - lote 20261203-153632-t372-harb-suelo

Preset `t372-harb-suelo` · velocidad `sprint` · 67 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t372-harb-b1 | 30 | 73 % ± 8 | 27 % ± 8 | 0.7 ± 0.1 | 0.3 ± 0.1 | 109 ± 5 | 574 ± 21 | 55 ± 2 | 0 % ± 0 | 4.4 ± 0.1 | 0.0 ± 0.0 | 5 |
| t372-harb-b2 | 30 | 100 % ± 0 | 0 % ± 0 | 2.0 ± 0.0 | 0.0 ± 0.0 | 82 ± 2 | 551 ± 5 | 47 ± 2 | 0 % ± 0 | 6.0 ± 0.1 | 2.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t372-harb-b1 semilla 38100: sprint → blue (1/0 vivos), normal → draw (1/1 vivos)
- t372-harb-b1 semilla 45877: sprint → ? (0/0 vivos), normal → blue (1/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 52 de 52 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t372-harb-b1: enemy:cataclysm.deathlaser=4 enemy:indirectMagic=1 enemy:mob=2 env:inFire=1

## Motivos de decisión (cambios registrados): ENGAGE 276, LOW_HEALTH_RETREAT 207, NONE 2, SEEK_ENEMY 84, STUCK 48

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t372-harb-b1 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t372-harb-b1: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
- MUERTES QUE NO SON DEL ENEMIGO: t372-harb-b1 - 13 % de las bajas azules ({enemy:cataclysm.deathlaser=4.0, enemy:indirectMagic=1.0, enemy:mob=2.0, env:inFire=1.0})
