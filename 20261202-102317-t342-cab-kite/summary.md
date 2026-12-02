# Simulación Rally - lote 20261202-102317-t342-cab-kite

Preset `t342-cab-kite` · velocidad `sprint` · 243 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t342-v32-cab | 30 | 97 % ± 3 | 3 % ± 3 | 3.6 ± 0.2 | 0.3 ± 0.3 | 39 ± 1 | 826 ± 6 | 128 ± 5 | 83 % ± 1 | 19.3 ± 0.7 | 15.9 ± 0.9 | 0 |
| t342-v32-nokite | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 28.3 ± 1.1 | 15 ± 3 | 240 ± 22 | 206 ± 1 | 97 % ± 1 | 6.9 ± 0.3 | 3.6 ± 0.2 | 0 |
| t342-v32-escpie | 30 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.1 | 0.0 ± 0.0 | 39 ± 1 | 843 ± 7 | 132 ± 4 | 85 % ± 1 | 18.3 ± 0.6 | 13.6 ± 1.0 | 0 |
| t342-v32-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 0.0 ± 0.0 | 35 ± 1 | 829 ± 8 | 109 ± 2 | 83 % ± 1 | 16.2 ± 0.8 | 15.7 ± 0.7 | 0 |
| t342-v48-cab | 30 | 80 % ± 7 | 20 % ± 7 | 2.0 ± 0.3 | 4.2 ± 1.6 | 65 ± 4 | 1154 ± 29 | 175 ± 8 | 90 % ± 1 | 18.0 ± 0.8 | 13.3 ± 1.9 | 0 |
| t342-v48-nokite | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 45.2 ± 0.3 | 10 ± 0 | 189 ± 4 | 204 ± 1 | 98 % ± 1 | 6.7 ± 0.1 | 4.1 ± 0.1 | 0 |
| t342-v48-escpie | 30 | 73 % ± 8 | 27 % ± 8 | 1.6 ± 0.2 | 3.4 ± 1.3 | 70 ± 4 | 1174 ± 22 | 187 ± 7 | 89 % ± 1 | 20.5 ± 1.6 | 18.8 ± 2.3 | 2 |
| t342-v48-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.0 ± 0.2 | 0.0 ± 0.0 | 58 ± 2 | 1222 ± 11 | 142 ± 5 | 84 % ± 1 | 20.1 ± 1.2 | 22.5 ± 1.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t342-v32-cab semilla 34500: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 166 de 166 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t342-v32-cab: enemy:mob=131
- t342-v32-nokite: enemy:mob=238 enemy:scguns.bullet.executed=1
- t342-v32-escpie: enemy:mob=136
- t342-v32-pie: enemy:mob=119 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t342-v48-cab: enemy:mob=178 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2
- t342-v48-nokite: enemy:mob=240
- t342-v48-escpie: enemy:mob=185 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t342-v48-pie: enemy:mob=141 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=2

## Motivos de decisión (cambios registrados): ENGAGE 2547, FORMATION_HOLD 126, LOW_HEALTH_RETREAT 153, NONE 55, OUT_OF_RANGE 702, SEEK_ENEMY 61, TOO_CLOSE 402

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t342-v48-escpie - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
