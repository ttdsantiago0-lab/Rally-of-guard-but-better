# Simulación Rally - lote 20261227-175359-reg-olas

Preset `reg-olas` · velocidad `sprint` · 46 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 256 ± 1 | 2121 ± 19 | 62 ± 6 | 85 % ± 1 | 12.0 ± 0.2 | 12.6 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2405 ± 11 | 45 ± 3 | 82 % ± 0 | 15.7 ± 0.3 | 14.3 ± 0.3 | 0 |
| t8-waves-mixta-escudo-comida-base | 4 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 490 ± 31 | 1620 ± 10 | 152 ± 7 | 0 % ± 0 | 15.1 ± 1.7 | 16.5 ± 1.1 | 9 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 334 ± 3 | 4434 ± 49 | 153 ± 8 | 86 % ± 1 | 13.2 ± 0.4 | 14.0 ± 0.5 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.3 | 0.0 ± 0.0 | 338 ± 3 | 4417 ± 57 | 164 ± 13 | 86 % ± 0 | 12.9 ± 0.3 | 12.8 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 97100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 36 de 36 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-linea-nueva: enemy:explosion.player=1
- t16-moral-r0-nueva: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 4353, LOW_HEALTH_RETREAT 36, MORALE_SHAKEN 558, MORALE_WAVERING 73, NONE 3214, OUT_OF_RANGE 66, RALLIED 10, REFUSE_ATTACK 14, ROUTED_FLEE 14, SEEK_ENEMY 972, STUCK 53, TOO_CLOSE 106

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 9 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
