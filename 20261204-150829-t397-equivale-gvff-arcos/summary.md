# Simulación Rally - lote 20261204-150829-t397-equivale-gvff-arcos

Preset `t397-equivale-gvff-arcos` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t397-a-r32-gv56 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.5 | 0.0 ± 0.0 | 32 ± 0 | 854 ± 5 | 506 ± 5 | 77 % ± 1 | 9.3 ± 0.2 | 9.8 ± 0.1 | 0 |
| t397-a-gv56-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 22.9 ± 0.5 | 34 ± 0 | 513 ± 7 | 849 ± 6 | 0 % ± 0 | 10.6 ± 0.1 | 10.2 ± 0.2 | 0 |
| t397-a-r32-gv64 | 30 | 100 % ± 0 | 0 % ± 0 | 21.0 ± 0.5 | 0.0 ± 0.0 | 33 ± 0 | 914 ± 5 | 549 ± 6 | 78 % ± 0 | 8.7 ± 0.1 | 9.6 ± 0.1 | 0 |
| t397-a-gv64-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 20.8 ± 0.5 | 35 ± 1 | 548 ± 5 | 926 ± 5 | 0 % ± 0 | 10.7 ± 0.1 | 10.4 ± 0.1 | 0 |
| t397-a-r32-gv72 | 30 | 100 % ± 0 | 0 % ± 0 | 16.6 ± 0.6 | 0.0 ± 0.0 | 36 ± 0 | 976 ± 5 | 597 ± 6 | 80 % ± 1 | 8.6 ± 0.1 | 9.6 ± 0.1 | 0 |
| t397-a-gv72-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 18.8 ± 0.7 | 37 ± 1 | 577 ± 6 | 978 ± 6 | 0 % ± 0 | 10.9 ± 0.1 | 10.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t397-a-r32-gv56 semilla 40200: sprint → blue (21/0 vivos), normal → blue (28/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t397-a-r32-gv56: enemy:arrow=239
- t397-a-gv56-r32: enemy:arrow=1457 friend:arrow=223
- t397-a-r32-gv64: enemy:arrow=331
- t397-a-gv64-r32: enemy:arrow=1610 friend:arrow=310
- t397-a-r32-gv72: enemy:arrow=462
- t397-a-gv72-r32: enemy:arrow=1795 friend:arrow=365

## Motivos de decisión (cambios registrados): ENGAGE 11262, NONE 995, OUT_OF_RANGE 36, TOO_CLOSE 4791

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t397-a-gv56-r32 - 13 % de las bajas azules ({enemy:arrow=1457.0, friend:arrow=223.0})
- MUERTES QUE NO SON DEL ENEMIGO: t397-a-gv64-r32 - 16 % de las bajas azules ({enemy:arrow=1610.0, friend:arrow=310.0})
- MUERTES QUE NO SON DEL ENEMIGO: t397-a-gv72-r32 - 17 % de las bajas azules ({enemy:arrow=1795.0, friend:arrow=365.0})
