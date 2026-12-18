# Simulación Rally - lote 20261218-184101-t571-espera

Preset `t571-espera` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t571-avanzar-delay | 30 | 52 % ± 9 | 48 % ± 9 | 17.3 ± 3.5 | 10.7 ± 2.3 | 88 ± 7 | 2261 ± 36 | 2183 ± 51 | 71 % ± 1 | 39.6 ± 0.8 | 9.9 ± 0.1 | 0 |
| t571-avanzar-none | 30 | 72 % ± 8 | 28 % ± 8 | 29.6 ± 3.8 | 5.1 ± 2.0 | 96 ± 10 | 2322 ± 31 | 1975 ± 63 | 68 % ± 1 | 40.2 ± 0.9 | 9.5 ± 0.2 | 0 |
| t571-avanzar-stagger | 30 | 70 % ± 9 | 30 % ± 9 | 29.5 ± 4.2 | 5.9 ± 1.8 | 74 ± 4 | 2320 ± 21 | 1997 ± 65 | 69 % ± 1 | 41.1 ± 0.8 | 9.6 ± 0.2 | 0 |
| t571-flanquear-delay | 30 | 42 % ± 9 | 58 % ± 9 | 6.1 ± 1.6 | 10.4 ± 2.0 | 89 ± 10 | 2245 ± 32 | 2347 ± 17 | 77 % ± 1 | 36.7 ± 1.0 | 11.8 ± 0.3 | 0 |
| t571-flanquear-none | 30 | 47 % ± 9 | 53 % ± 9 | 8.8 ± 2.1 | 8.7 ± 1.7 | 64 ± 6 | 2246 ± 25 | 2283 ± 25 | 77 % ± 1 | 32.6 ± 0.6 | 11.3 ± 0.4 | 0 |
| t571-flanquear-stagger | 30 | 40 % ± 9 | 60 % ± 9 | 7.7 ± 2.1 | 8.1 ± 1.5 | 80 ± 9 | 2270 ± 24 | 2310 ± 23 | 78 % ± 1 | 34.3 ± 1.3 | 11.3 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t571-avanzar-delay semilla 81000: sprint → red (0/20 vivos), normal → blue (27/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 99 de 99 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t571-avanzar-delay: enemy:arrow=2480
- t571-avanzar-none: enemy:arrow=2112
- t571-avanzar-stagger: enemy:arrow=2116
- t571-flanquear-delay: enemy:arrow=2817
- t571-flanquear-none: enemy:arrow=2735
- t571-flanquear-stagger: enemy:arrow=2770

## Motivos de decisión (cambios registrados): ENGAGE 83587, FORMATION_HOLD 68478, INSTRUCTION 123422, LOW_HEALTH_RETREAT 34227, NONE 9108, OUT_OF_RANGE 40690, SEEK_ENEMY 17856, STUCK 5, TOO_CLOSE 12, UNIT_BROKEN 10

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t571-avanzar-delay: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
