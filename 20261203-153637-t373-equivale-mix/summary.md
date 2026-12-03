# Simulación Rally - lote 20261203-153637-t373-equivale-mix

Preset `t373-equivale-mix` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t373-c32-s34 | 30 | 67 % ± 9 | 33 % ± 9 | 3.4 ± 0.6 | 1.3 ± 0.4 | 20 ± 1 | 774 ± 6 | 691 ± 9 | 88 % ± 1 | 16.1 ± 0.3 | 9.9 ± 0.3 | 0 |
| t373-c32-s36 | 30 | 60 % ± 9 | 40 % ± 9 | 2.8 ± 0.5 | 1.7 ± 0.5 | 22 ± 1 | 819 ± 7 | 710 ± 6 | 88 % ± 1 | 16.4 ± 0.4 | 9.6 ± 0.2 | 0 |
| t373-c32-s38 | 30 | 7 % ± 5 | 93 % ± 5 | 0.1 ± 0.1 | 9.1 ± 0.9 | 20 ± 1 | 735 ± 15 | 739 ± 2 | 92 % ± 1 | 13.6 ± 0.4 | 10.2 ± 0.3 | 0 |
| t373-s34-c32 | 30 | 50 % ± 9 | 50 % ± 9 | 2.4 ± 0.6 | 2.2 ± 0.5 | 22 ± 1 | 711 ± 7 | 756 ± 10 | 82 % ± 1 | 17.7 ± 0.3 | 8.3 ± 0.2 | 0 |
| t373-s36-c32 | 30 | 53 % ± 9 | 47 % ± 9 | 3.5 ± 0.8 | 1.9 ± 0.5 | 21 ± 1 | 720 ± 7 | 791 ± 12 | 81 % ± 1 | 17.5 ± 0.2 | 8.9 ± 0.3 | 0 |
| t373-s38-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 10.9 ± 0.6 | 0.0 ± 0.0 | 18 ± 0 | 744 ± 2 | 688 ± 12 | 77 % ± 1 | 18.5 ± 0.2 | 9.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t373-c32-s34 semilla 38200: sprint → blue (3/0 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 101 de 101 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t373-c32-s34: enemy:arrow=832 enemy:mob=26
- t373-c32-s36: enemy:arrow=875 enemy:mob=2
- t373-c32-s38: enemy:arrow=899 enemy:mob=58
- t373-s34-c32: enemy:arrow=941 enemy:mob=6
- t373-s36-c32: enemy:arrow=963 enemy:mob=11
- t373-s38-c32: enemy:arrow=801 enemy:mob=12

## Motivos de decisión (cambios registrados): ENGAGE 15027, NONE 53, OUT_OF_RANGE 271, SEEK_ENEMY 3, TOO_CLOSE 2616

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t373-c32-s34: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
