# Simulación Rally - lote 20261205-062500-t405-tope-qr

Preset `t405-tope-qr` · velocidad `sprint` · 82 corridas · 0 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t405-400-def semilla 42600: sprint → draw (72/30 vivos), normal → draw (109/116 vivos)
- t405-400-def semilla 50377: sprint → draw (129/96 vivos), normal → draw (100/132 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 116490, LOW_HEALTH_RETREAT 35095, MORALE_SHAKEN 43337, MORALE_WAVERING 21815, NONE 26011, ORDER_OVERRIDE 18929, OUT_OF_RANGE 55363, RALLIED 79, REFUSE_ATTACK 11139, ROUTED_FLEE 30874, SEEK_ENEMY 6891, STUCK 27, TOO_CLOSE 10, UNIT_BROKEN 11640

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t405-400-def - 40 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t405-400-off - 40 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
