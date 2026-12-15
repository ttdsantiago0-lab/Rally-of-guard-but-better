# Simulación Rally - lote 20261215-114940-t97-refugio-conf

Preset `t97-refugio-conf` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t97-pelear | 30 | 30 % ± 6 | 70 % ± 6 | 0.8 ± 0.2 | 27.9 ± 3.4 | 95 ± 5 | 1516 ± 63 | 193 ± 4 | 91 % ± 1 | 13.1 ± 1.3 | 21.1 ± 2.3 | 0 |
| t97-casa | 30 | 50 % ± 0 | 50 % ± 0 | 5.6 ± 0.2 | 79.7 ± 0.1 | 120 ± 0 | 31 ± 4 | 71 ± 7 | 46 % ± 9 | 5.9 ± 0.2 | 6.9 ± 0.5 | 0 |
| t97-casa-tarde | 30 | 25 % ± 5 | 75 % ± 5 | 0.5 ± 0.1 | 67.8 ± 0.7 | 89 ± 7 | 563 ± 10 | 226 ± 5 | 88 % ± 2 | 7.7 ± 0.3 | 9.8 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t97-pelear semilla 64500: sprint → red (0/44 vivos), normal → red (0/62 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t97-pelear: enemy:mob=209 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t97-casa: enemy:mob=62 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t97-casa-tarde: enemy:mob=187 enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=10 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=6

## Motivos de decisión (cambios registrados): ENGAGE 683, INSTRUCTION 358, LOW_HEALTH_RETREAT 38, NONE 13, ORDER_OVERRIDE 358, OUT_OF_RANGE 120, SEEK_ENEMY 10, TOO_CLOSE 157

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t97-casa: 30/30 corridas llegaron al tope de tiempo
