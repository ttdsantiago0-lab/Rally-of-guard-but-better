# Simulación Rally - lote 20261226-171505-t686-minas

Preset `t686-minas` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t686-minas-r12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.0 ± 0.3 | 10 ± 0 | 121 ± 5 | 195 ± 0 | 0 % ± 0 | 7.4 ± 0.1 | 4.2 ± 0.2 | 0 |
| t686-off-r12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.9 ± 0.3 | 11 ± 0 | 131 ± 5 | 195 ± 0 | 0 % ± 0 | 7.2 ± 0.1 | 4.5 ± 0.2 | 0 |
| t686-sin-r12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.8 ± 0.3 | 11 ± 0 | 130 ± 6 | 195 ± 0 | 0 % ± 0 | 7.0 ± 0.1 | 4.6 ± 0.3 | 0 |
| t686-minas-r20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 19.0 ± 0.2 | 9 ± 0 | 100 ± 3 | 195 ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 5.0 ± 0.3 | 0 |
| t686-off-r20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 19.5 ± 0.1 | 9 ± 0 | 97 ± 2 | 195 ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 5.2 ± 0.2 | 0 |
| t686-sin-r20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 19.3 ± 0.2 | 9 ± 0 | 99 ± 3 | 195 ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 4.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t686-minas-r12 semilla 95500: sprint → red (0/11 vivos), normal → red (0/11 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t686-minas-r12: enemy:mob=240
- t686-off-r12: enemy:mob=240
- t686-sin-r12: enemy:mob=240
- t686-minas-r20: enemy:mob=240
- t686-off-r20: enemy:mob=240
- t686-sin-r20: enemy:mob=240

## Motivos de decisión (cambios registrados): ENGAGE 2191, LOW_HEALTH_RETREAT 551, MORALE_SHAKEN 1398, SEEK_ENEMY 22

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
