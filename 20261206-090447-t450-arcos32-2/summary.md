# Simulación Rally - lote 20261206-090447-t450-arcos32-2

Preset `t450-arcos32-2` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t450-a32-c32-s36 | 30 | 97 % ± 3 | 3 % ± 3 | 7.8 ± 0.5 | 0.1 ± 0.1 | 14 ± 0 | 836 ± 3 | 633 ± 7 | 89 % ± 1 | 28.2 ± 0.1 | 9.5 ± 0.2 | 0 |
| t450-a32-s36-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.3 ± 0.6 | 14 ± 0 | 633 ± 8 | 841 ± 2 | 89 % ± 0 | 26.7 ± 0.1 | 7.3 ± 0.1 | 0 |
| t450-a32-c32-s40 | 30 | 37 % ± 9 | 63 % ± 9 | 2.0 ± 0.5 | 3.1 ± 0.6 | 18 ± 1 | 900 ± 7 | 710 ± 7 | 92 % ± 0 | 28.2 ± 0.1 | 7.9 ± 0.3 | 0 |
| t450-a32-s40-c32 | 30 | 37 % ± 9 | 63 % ± 9 | 2.0 ± 0.6 | 3.6 ± 0.7 | 18 ± 1 | 689 ± 9 | 909 ± 7 | 83 % ± 1 | 28.1 ± 0.2 | 6.3 ± 0.2 | 0 |
| t450-a32-c32-s44 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 9.0 ± 0.7 | 17 ± 0 | 902 ± 11 | 737 ± 2 | 95 % ± 0 | 27.4 ± 0.1 | 8.0 ± 0.2 | 0 |
| t450-a32-s44-c32 | 30 | 83 % ± 7 | 17 % ± 7 | 8.2 ± 0.9 | 0.7 ± 0.3 | 18 ± 1 | 731 ± 4 | 916 ± 13 | 79 % ± 1 | 29.0 ± 0.2 | 7.5 ± 0.2 | 0 |
| t450-a32-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 18.4 ± 0.7 | 14 ± 0 | 833 ± 11 | 732 ± 3 | 96 % ± 0 | 26.5 ± 0.1 | 8.4 ± 0.1 | 0 |
| t450-a32-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 16.2 ± 0.8 | 0.0 ± 0.0 | 15 ± 0 | 735 ± 3 | 866 ± 12 | 77 % ± 0 | 28.8 ± 0.1 | 9.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t450-a32-c32-s36 semilla 51900: sprint → blue (10/0 vivos), normal → red (0/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 107 de 107 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t450-a32-c32-s36: enemy:arrow=726
- t450-a32-s36-c32: enemy:arrow=1080
- t450-a32-c32-s40: enemy:arrow=900
- t450-a32-s40-c32: enemy:arrow=1141
- t450-a32-c32-s44: enemy:arrow=956
- t450-a32-s44-c32: enemy:arrow=1073
- t450-a32-c32-s48: enemy:arrow=960
- t450-a32-s48-c32: enemy:arrow=955

## Motivos de decisión (cambios registrados): ENGAGE 17931, NONE 69, OUT_OF_RANGE 262

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t450-a32-c32-s36: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
