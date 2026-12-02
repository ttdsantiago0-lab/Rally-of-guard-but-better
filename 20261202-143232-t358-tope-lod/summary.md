# Simulación Rally - lote 20261202-143232-t358-tope-lod

Preset `t358-tope-lod` · velocidad `sprint` · 62 corridas · 0 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t358-450-ctl semilla 36400: sprint → draw (42/103 vivos), normal → draw (151/146 vivos)
- t358-450-ctl semilla 44177: sprint → draw (164/144 vivos), normal → draw (99/183 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Motivos de decisión (cambios registrados): COUNTERATTACK 11, ENGAGE 108208, LOW_HEALTH_RETREAT 30275, MORALE_SHAKEN 43441, MORALE_WAVERING 23743, NONE 15485, ORDER_OVERRIDE 22049, OUT_OF_RANGE 42433, RALLIED 24, REFUSE_ATTACK 10972, ROUTED_FLEE 29599, SEEK_ENEMY 6813, STUCK 34, TOO_CLOSE 92, UNIT_BROKEN 8934

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t358-450-ctl - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t358-450-lod2 - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t358-500-lod2 - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
