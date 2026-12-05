# Simulación Rally - lote 20261205-075515-t413-qr-arcos32

Preset `t413-qr-arcos32` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t413-a32-c32-s44 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.1 | 8.3 ± 0.7 | 17 ± 0 | 914 ± 11 | 736 ± 2 | 95 % ± 0 | 27.4 ± 0.1 | 8.0 ± 0.2 | 0 |
| t413-a32-s44-c32 | 30 | 93 % ± 5 | 7 % ± 5 | 8.5 ± 0.9 | 0.3 ± 0.2 | 17 ± 1 | 734 ± 3 | 913 ± 13 | 81 % ± 1 | 28.7 ± 0.1 | 7.5 ± 0.2 | 0 |
| t413-a32-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 18.6 ± 0.6 | 14 ± 0 | 835 ± 12 | 734 ± 2 | 96 % ± 0 | 26.6 ± 0.1 | 8.3 ± 0.2 | 0 |
| t413-a32-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 15.3 ± 0.7 | 0.0 ± 0.0 | 15 ± 0 | 736 ± 2 | 887 ± 11 | 76 % ± 0 | 28.7 ± 0.1 | 9.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t413-a32-c32-s44 semilla 42900: sprint → blue (2/0 vivos), normal → red (0/13 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t413-a32-c32-s44: enemy:arrow=955
- t413-a32-s44-c32: enemy:arrow=1066
- t413-a32-c32-s48: enemy:arrow=960
- t413-a32-s48-c32: enemy:arrow=980

## Motivos de decisión (cambios registrados): ENGAGE 9485, NONE 44, OUT_OF_RANGE 129

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t413-a32-c32-s44: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
