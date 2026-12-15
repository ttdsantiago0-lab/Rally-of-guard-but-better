# Simulación Rally - lote 20261215-111421-t509-aldea-tabla

Preset `t509-aldea-tabla` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-melee-pax8 | 30 | 28 % ± 8 | 72 % ± 8 | 1.0 ± 0.3 | 3.9 ± 0.5 | 38 ± 9 | 103 ± 9 | 217 ± 5 | 0 % ± 0 | 8.6 ± 0.3 | 5.0 ± 0.3 | 0 |
| t509-melee-pax10 | 30 | 10 % ± 6 | 90 % ± 6 | 0.5 ± 0.3 | 6.3 ± 0.6 | 22 ± 1 | 101 ± 10 | 230 ± 5 | 0 % ± 0 | 9.0 ± 0.2 | 5.1 ± 0.3 | 0 |
| t509-melee-pax20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.0 ± 0.4 | 11 ± 0 | 47 ± 2 | 200 ± 2 | 0 % ± 0 | 10.5 ± 0.1 | 5.0 ± 0.3 | 0 |
| t509-melee-pax28 | 30 | 2 % ± 2 | 98 % ± 2 | 0.0 ± 0.0 | 25.5 ± 0.3 | 15 ± 6 | 42 ± 3 | 196 ± 1 | 0 % ± 0 | 11.0 ± 0.3 | 5.3 ± 0.3 | 0 |
| t509-shield-pax8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 30 ± 1 | 133 ± 3 | 44 ± 3 | 0 % ± 0 | 9.0 ± 0.2 | 3.4 ± 0.2 | 0 |
| t509-shield-pax10 | 30 | 97 % ± 2 | 3 % ± 2 | 7.8 ± 0.1 | 0.1 ± 0.1 | 56 ± 7 | 186 ± 4 | 58 ± 3 | 0 % ± 0 | 8.8 ± 0.3 | 5.9 ± 0.4 | 0 |
| t509-shield-pax20 | 30 | 100 % ± 0 | 0 % ± 0 | 6.1 ± 0.2 | 0.0 ± 0.0 | 68 ± 6 | 332 ± 4 | 149 ± 6 | 0 % ± 0 | 7.7 ± 0.2 | 5.7 ± 0.2 | 0 |
| t509-shield-pax28 | 30 | 88 % ± 6 | 12 % ± 6 | 3.9 ± 0.4 | 0.4 ± 0.3 | 77 ± 5 | 406 ± 6 | 207 ± 8 | 0 % ± 0 | 7.6 ± 0.2 | 5.1 ± 0.3 | 0 |
| t509-mix-pax8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.1 | 0.0 ± 0.0 | 27 ± 0 | 197 ± 2 | 64 ± 4 | 54 % ± 1 | 20.7 ± 0.5 | 14.1 ± 0.4 | 0 |
| t509-mix-pax10 | 30 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.1 | 0.0 ± 0.0 | 34 ± 1 | 245 ± 3 | 69 ± 4 | 57 % ± 1 | 17.6 ± 0.4 | 13.0 ± 0.3 | 0 |
| t509-mix-pax20 | 30 | 90 % ± 6 | 10 % ± 6 | 4.6 ± 0.4 | 0.4 ± 0.2 | 63 ± 4 | 402 ± 7 | 168 ± 11 | 57 % ± 1 | 16.3 ± 0.4 | 12.2 ± 0.5 | 0 |
| t509-mix-pax28 | 30 | 83 % ± 7 | 17 % ± 7 | 3.8 ± 0.4 | 1.5 ± 0.6 | 70 ± 3 | 478 ± 11 | 218 ± 10 | 59 % ± 1 | 16.6 ± 0.6 | 12.8 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-melee-pax8 semilla 63900: sprint → red (0/5 vivos), normal → red (0/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 243 de 243 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-melee-pax8: enemy:scguns.bullet.annihilated=35 enemy:scguns.bullet.decimated=44 enemy:scguns.bullet.eliminated=36 enemy:scguns.bullet.executed=47 enemy:scguns.bullet.killed=47
- t509-melee-pax10: enemy:scguns.bullet.annihilated=37 enemy:scguns.bullet.decimated=39 enemy:scguns.bullet.eliminated=53 enemy:scguns.bullet.executed=54 enemy:scguns.bullet.killed=42
- t509-melee-pax20: enemy:scguns.bullet.annihilated=50 enemy:scguns.bullet.decimated=45 enemy:scguns.bullet.eliminated=37 enemy:scguns.bullet.executed=47 enemy:scguns.bullet.killed=61
- t509-melee-pax28: enemy:scguns.bullet.annihilated=52 enemy:scguns.bullet.decimated=43 enemy:scguns.bullet.eliminated=42 enemy:scguns.bullet.executed=56 enemy:scguns.bullet.killed=46
- t509-shield-pax8: enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=1
- t509-shield-pax10: enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t509-shield-pax20: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=9
- t509-shield-pax28: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=33 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=30
- t509-mix-pax8: enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=4
- t509-mix-pax10: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2
- t509-mix-pax20: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=23
- t509-mix-pax28: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=31 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=27

## Motivos de decisión (cambios registrados): ENGAGE 5181, LOW_HEALTH_RETREAT 1198, NONE 36, OUT_OF_RANGE 877, SEEK_ENEMY 968, STUCK 537, TOO_CLOSE 639

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
