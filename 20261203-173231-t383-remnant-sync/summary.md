# Simulación Rally - lote 20261203-173231-t383-remnant-sync

Preset `t383-remnant-sync` · velocidad `sprint` · 163 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t383-rem-b4-sync | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 65 ± 1 | 482 ± 1 | 139 ± 4 | 0 % ± 0 | 6.5 ± 0.2 | 3.1 ± 0.2 | 1 |
| t383-rem-b4-off | 30 | 100 % ± 0 | 0 % ± 0 | 3.6 ± 0.1 | 0.0 ± 0.0 | 77 ± 2 | 490 ± 1 | 197 ± 4 | 0 % ± 0 | 7.4 ± 0.4 | 3.7 ± 0.2 | 1 |
| t383-rem-b8-sync | 22 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 64 ± 0 | 482 ± 1 | 229 ± 8 | 0 % ± 0 | 6.5 ± 0.3 | 3.1 ± 0.2 | 26 |
| t383-rem-b8-off | 15 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.3 | 0.0 ± 0.0 | 66 ± 1 | 481 ± 1 | 342 ± 8 | 0 % ± 0 | 7.5 ± 0.2 | 3.8 ± 0.2 | 37 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t383-rem-b4-sync semilla 39300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 97 de 97 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t383-rem-b4-sync: enemy:mob=5
- t383-rem-b4-off: enemy:indirectMagic=3 enemy:mob=9
- t383-rem-b8-sync: enemy:indirectMagic=3 enemy:mob=3
- t383-rem-b8-off: enemy:indirectMagic=2 enemy:mob=7

## Motivos de decisión (cambios registrados): ENGAGE 2951, LOW_HEALTH_RETREAT 1421, NONE 6, SEEK_ENEMY 930, STUCK 1315

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t383-rem-b8-sync - 26 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t383-rem-b8-off - 37 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t383-rem-b4-off - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t383-rem-b4-sync - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
