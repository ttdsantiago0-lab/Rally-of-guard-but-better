# Simulación Rally - lote 20261204-125051-reg-olas

Preset `reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 265 ± 1 | 2202 ± 20 | 57 ± 3 | 86 % ± 1 | 12.8 ± 0.1 | 12.7 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 243 ± 1 | 2405 ± 9 | 55 ± 3 | 86 % ± 1 | 14.9 ± 0.4 | 12.9 ± 0.7 | 0 |
| t8-waves-mixta-escudo-comida-base | 6 | 92 % ± 8 | 8 % ± 8 | 7.5 ± 0.2 | 1.7 ± 1.7 | 525 ± 42 | 1571 ± 62 | 167 ± 18 | 0 % ± 0 | 15.7 ± 1.9 | 17.2 ± 1.3 | 4 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 342 ± 3 | 4351 ± 31 | 153 ± 7 | 86 % ± 1 | 13.1 ± 0.2 | 13.3 ± 0.5 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 348 ± 4 | 4432 ± 79 | 169 ± 14 | 86 % ± 1 | 13.3 ± 0.4 | 13.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 40000: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 38 de 38 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=3
- t16-moral-linea-nueva: enemy:explosion.player=1
- t16-moral-r0-nueva: enemy:explosion.player=1 enemy:mob=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 4, ENGAGE 4051, LOW_HEALTH_RETREAT 31, MORALE_SHAKEN 429, MORALE_WAVERING 86, NONE 2981, OUT_OF_RANGE 48, RALLIED 11, REFUSE_ATTACK 6, ROUTED_FLEE 30, SEEK_ENEMY 889, STUCK 11, TOO_CLOSE 103

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
