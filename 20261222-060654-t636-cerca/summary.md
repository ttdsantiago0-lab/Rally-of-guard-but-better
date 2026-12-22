# Simulación Rally - lote 20261222-060654-t636-cerca

Preset `t636-cerca` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t636-avz-sc | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.6 ± 0.6 | 118 ± 0 | 256 ± 10 | 341 ± 1 | 92 % ± 1 | 40.4 ± 0.1 | 5.8 ± 0.0 | 0 |
| t636-avz-sc-enf | 30 | 17 % ± 6 | 83 % ± 6 | 1.5 ± 0.5 | 5.1 ± 0.5 | 127 ± 5 | 409 ± 7 | 322 ± 10 | 84 % ± 1 | 44.4 ± 0.6 | 4.8 ± 0.1 | 0 |
| t636-avz-sc-enf16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.9 ± 0.4 | 102 ± 1 | 237 ± 7 | 339 ± 1 | 94 % ± 1 | 45.2 ± 0.1 | 5.7 ± 0.0 | 0 |
| t636-avz-sc-enf24 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.6 ± 0.5 | 101 ± 1 | 261 ± 7 | 345 ± 1 | 93 % ± 1 | 46.5 ± 0.2 | 5.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t636-avz-sc semilla 87300: sprint → red (0/7 vivos), normal → red (0/11 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 8 de 8 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t636-avz-sc: enemy:arrow=272 enemy:mob=178
- t636-avz-sc-enf: enemy:arrow=357 enemy:mob=48
- t636-avz-sc-enf16: enemy:arrow=309 enemy:mob=141
- t636-avz-sc-enf24: enemy:arrow=340 enemy:mob=110

## Motivos de decisión (cambios registrados): COUNTERATTACK 26, ENGAGE 9154, FOCUS_FIRE 67, FORMATION_HOLD 15917, INSTRUCTION 25466, MORALE_SHAKEN 455, MORALE_WAVERING 35, OUT_OF_RANGE 305, PAIR_BOUND 325, REFUSE_ATTACK 54, ROUTED_FLEE 7, SEEK_ENEMY 3193, SHOOT_AND_MOVE 206, TARGET_PRIORITY 2242, THREAT_MEMORY 82, TOO_CLOSE 264, UNIT_BROKEN 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
