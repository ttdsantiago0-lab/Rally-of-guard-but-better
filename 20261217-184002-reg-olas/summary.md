# Simulación Rally - lote 20261217-184002-reg-olas

Preset `reg-olas` · velocidad `sprint` · 43 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 257 ± 1 | 2170 ± 34 | 44 ± 4 | 85 % ± 1 | 12.4 ± 0.3 | 12.9 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2401 ± 10 | 46 ± 3 | 82 % ± 1 | 15.2 ± 0.2 | 13.8 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 537 ± 26 | 1652 ± 18 | 168 ± 9 | 0 % ± 0 | 15.5 ± 1.0 | 16.8 ± 1.0 | 2 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.2 | 0.0 ± 0.0 | 332 ± 2 | 4396 ± 49 | 148 ± 8 | 86 % ± 0 | 13.2 ± 0.2 | 13.3 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 334 ± 3 | 4342 ± 31 | 166 ± 10 | 86 % ± 1 | 12.9 ± 0.3 | 12.8 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 79000: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1
- t16-moral-linea-nueva: enemy:explosion.player=3
- t16-moral-r0-nueva: enemy:explosion.player=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 3, ENGAGE 4147, LOW_HEALTH_RETREAT 32, MORALE_SHAKEN 424, MORALE_WAVERING 65, NONE 3144, OUT_OF_RANGE 53, RALLIED 9, REFUSE_ATTACK 10, ROUTED_FLEE 21, SEEK_ENEMY 984, STUCK 20, TOO_CLOSE 101

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
