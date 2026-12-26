# Simulación Rally - lote 20261226-184554-reg-olas

Preset `reg-olas` · velocidad `sprint` · 44 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 258 ± 1 | 2205 ± 11 | 50 ± 3 | 85 % ± 0 | 12.3 ± 0.3 | 13.1 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 238 ± 1 | 2405 ± 9 | 44 ± 2 | 82 % ± 1 | 15.6 ± 0.3 | 13.4 ± 0.4 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 537 ± 27 | 1611 ± 24 | 149 ± 8 | 0 % ± 0 | 18.0 ± 1.4 | 17.4 ± 1.1 | 4 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 332 ± 3 | 4431 ± 71 | 147 ± 12 | 87 % ± 1 | 13.1 ± 0.4 | 13.5 ± 0.2 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 331 ± 3 | 4390 ± 40 | 154 ± 8 | 87 % ± 1 | 12.4 ± 0.4 | 12.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 93100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 4257, LOW_HEALTH_RETREAT 48, MORALE_SHAKEN 493, MORALE_WAVERING 60, NONE 3209, OUT_OF_RANGE 53, RALLIED 7, REFUSE_ATTACK 6, ROUTED_FLEE 11, SEEK_ENEMY 967, STUCK 18, TOO_CLOSE 122

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
