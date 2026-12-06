# Simulación Rally - lote 20261206-062435-t438-equivale-gv-cac

Preset `t438-equivale-gv-cac` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t438-r32-gv32 | 30 | 100 % ± 0 | 0 % ± 0 | 16.9 ± 0.7 | 0.0 ± 0.0 | 16 ± 0 | 768 ± 0 | 556 ± 9 | 0 % ± 0 | 4.8 ± 0.2 | 10.1 ± 0.2 | 0 |
| t438-gv32-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.5 ± 0.6 | 17 ± 0 | 563 ± 9 | 768 ± 0 | 0 % ± 0 | 3.3 ± 0.0 | 8.5 ± 0.2 | 0 |
| t438-r32-gv36 | 30 | 70 % ± 9 | 30 % ± 9 | 5.6 ± 0.9 | 2.1 ± 0.7 | 20 ± 0 | 839 ± 8 | 710 ± 10 | 0 % ± 0 | 3.6 ± 0.1 | 8.6 ± 0.2 | 0 |
| t438-gv36-r32 | 30 | 30 % ± 9 | 70 % ± 9 | 2.6 ± 0.8 | 5.8 ± 0.8 | 20 ± 0 | 705 ± 9 | 837 ± 8 | 0 % ± 0 | 3.6 ± 0.1 | 7.5 ± 0.3 | 0 |
| t438-r32-gv40 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 15.7 ± 1.1 | 19 ± 0 | 758 ± 14 | 766 ± 2 | 0 % ± 0 | 3.2 ± 0.0 | 9.4 ± 0.3 | 0 |
| t438-gv40-r32 | 30 | 97 % ± 3 | 3 % ± 3 | 15.7 ± 1.1 | 0.2 ± 0.2 | 19 ± 1 | 767 ± 1 | 755 ± 14 | 0 % ± 0 | 4.3 ± 0.1 | 8.3 ± 0.3 | 0 |
| t438-r32-gv44 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 28.0 ± 0.7 | 15 ± 0 | 666 ± 9 | 768 ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 9.6 ± 0.3 | 0 |
| t438-gv44-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 26.0 ± 0.8 | 0.0 ± 0.0 | 16 ± 0 | 768 ± 0 | 689 ± 11 | 0 % ± 0 | 4.9 ± 0.1 | 9.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t438-r32-gv32 semilla 49300: sprint → blue (18/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 52 de 52 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t438-r32-gv32: enemy:mob=453
- t438-gv32-r32: enemy:mob=960
- t438-r32-gv36: enemy:mob=793
- t438-gv36-r32: enemy:mob=1001
- t438-r32-gv40: enemy:mob=951
- t438-gv40-r32: enemy:mob=728
- t438-r32-gv44: enemy:mob=960
- t438-gv44-r32: enemy:mob=541

## Motivos de decisión (cambios registrados): ENGAGE 8280, NONE 1029

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
