# Simulación Rally - lote 20261205-051757-reg-olas

Preset `reg-olas` · velocidad `sprint` · 45 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 266 ± 1 | 2198 ± 27 | 48 ± 4 | 84 % ± 1 | 12.5 ± 0.3 | 12.9 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 244 ± 1 | 2396 ± 9 | 52 ± 3 | 83 % ± 0 | 15.2 ± 0.3 | 13.0 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 94 % ± 6 | 6 % ± 6 | 7.9 ± 0.1 | 0.1 ± 0.1 | 548 ± 32 | 1573 ± 51 | 177 ± 18 | 0 % ± 0 | 19.0 ± 1.7 | 17.9 ± 1.0 | 4 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 343 ± 4 | 4495 ± 56 | 159 ± 13 | 88 % ± 1 | 13.3 ± 0.2 | 13.4 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 340 ± 6 | 4329 ± 72 | 156 ± 5 | 87 % ± 0 | 13.0 ± 0.5 | 13.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 41200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:arrow=1

## Motivos de decisión (cambios registrados): ENGAGE 4323, LOW_HEALTH_RETREAT 36, MORALE_SHAKEN 437, MORALE_WAVERING 80, NONE 3268, OUT_OF_RANGE 63, RALLIED 5, REFUSE_ATTACK 3, ROUTED_FLEE 24, SEEK_ENEMY 982, STUCK 20, TOO_CLOSE 98

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
