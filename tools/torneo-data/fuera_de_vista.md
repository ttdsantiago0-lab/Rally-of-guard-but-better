# F83 · modelo sin entidades v0 (Lanchester por emparejamiento)

Generado por `tools/fuera_de_vista.py` en 10 s. Filas leídas 23069; usadas 7219 en 101 emparejamientos.

Modelo: dA/dt = −b·R·A^(2−p), dR/dt = −a·A·R^(2−q); p, q = ley del arma del que dispara (1 lineal, 2 cuadrada), pasos de 1 s hasta un bando a 0 o `capSeconds` (empate). a, b por emparejamiento (rejilla log); clave = Rally/GV, kit azul (fracciones de `extra.kit:*`), tier, nº azul, enemigo (+arma), terreno, nº rojo.

Leyes ajustadas: `arco` = 1.25, `cuerpo` = 2.0, `mixto` = 1.25, `r:cuerpo` = 1.25, `r:pistola` = 1.25, `r:tiro` = 1.5

Excluidas (no campo abierto o jefes): espejo guardia v guardia 4143, refugio 3772, jefes 2479, unidades 799, aldea 480, instrucción 480, fuerzas 402, estructura 389, montados 382, escolta 124, oleadas 77, rejilla de escudos 60, cebo 30, marcha 28; ignoradas: control/stuck/retried 2196, bando vacío 9

## Totales

| validación | n | ganador acertado | error medio vivos azules (fracción del bando) | (de 8) | error medio segundos |
|---|---|---|---|---|---|
| dentro de muestra (semillas pares) | 3611 | 86.3 % | 0.139 | 1.11 | 15.0 |
| fuera de muestra (semillas impares) | 3601 | 85.1 % | 0.141 | 1.12 | 15.6 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1590 | 80.3 % | 0.243 | 1.95 | 21.3 |

Techo de acierto de ganador de cualquier modelo determinista por emparejamiento (clase mayoritaria, semillas pares): 86.3 %.

## Por emparejamiento (fuera de muestra)

| emparejamiento | n | ganador acertado | error vivos (fracción) | sesgo vivos | error s | sesgo s | a | b |
|---|---|---|---|---|---|---|---|---|
| gv 12 [bow=0.3,ironLegs=0.7,iron_sword=0.7,shield=0.7] v 32 pillager[scguns:pax] · forest | 15 | 67 % | 0.08 | -0.08 | 6 | -6 | 0.11 | 0.038 |
| gv 12 [bow=1.0] v 48 pillager[scguns:pax] · flat | 15 | 100 % | 0.00 | +0.00 | 2 | -2 | 0.029 | 0.022 |
| gv 16 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · forest | 45 | 67 % | 0.10 | -0.10 | 4 | +1 | 0.077 | 0.036 |
| gv 16 [bow=1.0] v 48 pillager[scguns:pax] · flat | 29 | 100 % | 0.00 | +0.00 | 0 | -0 | 0.022 | 0.019 |
| gv 24 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · forest | 15 | 100 % | 0.13 | -0.10 | 5 | +3 | 0.034 | 0.02 |
| gv 24 [bow=1.0] v 48 pillager[scguns:pax] · flat | 15 | 100 % | 0.00 | +0.00 | 2 | -2 | 0.036 | 0.028 |
| gv 32 [bow=1.0] v 48 pillager[scguns:pax] · flat | 15 | 100 % | 0.00 | +0.00 | 2 | +0 | 0.022 | 0.021 |
| gv 48 [bow=1.0] v 48 pillager[scguns:pax] · flat | 15 | 100 % | 0.00 | +0.00 | 6 | -5 | 0.036 | 0.041 |
| gv 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · forest | 45 | 96 % | 0.02 | -0.02 | 3 | +2 | 0.11 | 0.023 |
| gv 8 [bow=1.0] v 48 pillager[scguns:pax] · flat | 30 | 100 % | 0.00 | +0.00 | 0 | +0 | 0.021 | 0.015 |
| rally 4 [bow=1.0] v 8 blaze · flat | 15 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.13 | 1.9e-06 |
| rally 4 [iron_sword=1.0] v 8 creeper · flat | 15 | 100 % | 0.05 | -0.05 | 5 | -1 | 0.12 | 0.001 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · forest | 15 | 100 % | 0.13 | -0.01 | 4 | +2 | 0.15 | 0.00084 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · village | 15 | 53 % | 0.19 | +0.07 | 45 | -8 | 0.048 | 0.00055 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 48 pillager[scguns:pax] · forest | 15 | 93 % | 0.25 | +0.06 | 6 | -1 | 0.23 | 0.0011 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village | 60 | 53 % | 0.15 | -0.03 | 45 | +1 | 0.012 | 0.00096 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 12 minecraft:wither_skeleton · flat | 8 | 100 % | 0.00 | -0.00 | 1 | -1 | 0.055 | 1.3e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager · flat | 15 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.046 | 1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager · hill | 15 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.044 | 4.1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager[scguns:pax] · forest | 15 | 100 % | 0.16 | +0.05 | 5 | -0 | 0.033 | 0.0017 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager[scguns:pax] · village | 327 | 82 % | 0.16 | +0.01 | 38 | -2 | 0.014 | 0.0015 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · corridors | 15 | 80 % | 0.28 | -0.02 | 53 | +40 | 0.021 | 0.0053 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · flat | 345 | 100 % | 0.15 | +0.01 | 7 | +0 | 0.048 | 0.0074 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · forest | 30 | 100 % | 0.02 | +0.00 | 5 | +1 | 0.053 | 0.012 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · hill | 15 | 100 % | 0.13 | +0.07 | 2 | -1 | 0.068 | 0.012 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 21 zombie · flat | 8 | 100 % | 0.00 | -0.00 | 0 | +0 | 0.053 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 creeper · flat | 8 | 100 % | 0.00 | -0.00 | 2 | -0 | 0.044 | 4.1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 minecraft:drowned · flat | 8 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.046 | 5.1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 minecraft:spider · flat | 7 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.057 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 vindicator · flat | 15 | 100 % | 0.01 | -0.01 | 2 | +0 | 0.063 | 0.0092 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 25 minecraft:spider · flat | 1 | 100 % | 0.00 | -0.00 | 1 | +1 | 0.051 | 6e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 minecraft:stray · flat | 8 | 100 % | 0.00 | -0.00 | 1 | +1 | 0.038 | 2.4e-07 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager · flat | 60 | 100 % | 0.00 | -0.00 | 8 | -1 | 0.029 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · flat | 30 | 97 % | 0.21 | +0.05 | 4 | -1 | 0.048 | 0.0022 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · forest | 180 | 100 % | 0.17 | +0.02 | 5 | -0 | 0.041 | 0.0016 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · village | 200 | 48 % | 0.23 | +0.04 | 46 | +0 | 0.018 | 0.002 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · corridors | 15 | 60 % | 0.07 | -0.07 | 60 | +15 | 0.019 | 0.0046 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · flat | 60 | 100 % | 0.02 | -0.02 | 2 | +1 | 0.053 | 0.0055 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · forest | 134 | 89 % | 0.12 | -0.01 | 25 | -6 | 0.041 | 0.0048 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 34 skeleton · flat | 8 | 100 % | 0.00 | -0.00 | 2 | +1 | 0.036 | 1.9e-07 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 40 minecraft:husk · flat | 8 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.039 | 1.9e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 pillager · flat | 45 | 100 % | 0.00 | -0.00 | 3 | +1 | 0.03 | 1.5e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 pillager[scguns:pax] · forest | 45 | 98 % | 0.18 | +0.02 | 6 | +1 | 0.044 | 0.0015 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 vindicator · forest | 30 | 33 % | 0.23 | -0.23 | 37 | +2 | 0.017 | 0.0028 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 6 minecraft:vindicator · flat | 8 | 100 % | 0.00 | -0.00 | 1 | +1 | 0.065 | 6e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 pillager · flat | 45 | 100 % | 0.00 | -0.00 | 4 | -1 | 0.03 | 1.8e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 pillager[scguns:pax] · forest | 15 | 100 % | 0.20 | -0.18 | 6 | +4 | 0.06 | 0.0028 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 vindicator · forest | 30 | 50 % | 0.13 | -0.13 | 33 | -3 | 0.015 | 0.0018 |
| rally 8 [bow=0.5,iron_sword=0.5] v 12 zombie · flat | 8 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.06 | 0.00019 |
| rally 8 [bow=0.5,iron_sword=0.5] v 24 creeper · flat | 16 | 100 % | 0.10 | -0.04 | 1 | +0 | 0.055 | 0.0034 |
| rally 8 [bow=0.5,iron_sword=0.5] v 40 skeleton · flat | 16 | 100 % | 0.06 | -0.00 | 2 | -1 | 0.044 | 0.00048 |
| rally 8 [bow=0.8,ironLegs=0.2,iron_sword=0.2,shield=0.2] v 32 pillager[scguns:pax] · forest | 15 | 100 % | 0.13 | -0.02 | 5 | -0 | 0.043 | 0.0024 |
| rally 8 [bow=0.8,ironLegs=0.2,iron_sword=0.2,shield=0.2] v 32 pillager[scguns:pax] · village | 30 | 80 % | 0.18 | +0.02 | 17 | +17 | 0.0027 | 0.00026 |
| rally 8 [bow=1.0] v 13 zombie · flat | 8 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.077 | 6e-06 |
| rally 8 [bow=1.0] v 16 pillager[scguns:pax] · forest | 15 | 100 % | 0.10 | -0.02 | 2 | -0 | 0.039 | 0.0039 |
| rally 8 [bow=1.0] v 24 creeper · flat | 8 | 100 % | 0.00 | -0.00 | 1 | -1 | 0.055 | 1.9e-05 |
| rally 8 [bow=1.0] v 32 pillager[scguns:pax] · flat | 105 | 86 % | 0.29 | +0.02 | 5 | +0 | 0.041 | 0.0032 |
| rally 8 [bow=1.0] v 32 pillager[scguns:pax] · forest | 45 | 73 % | 0.11 | -0.11 | 6 | -1 | 0.068 | 0.015 |
| rally 8 [bow=1.0] v 46 skeleton · flat | 8 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.051 | 1.9e-05 |
| rally 8 [bow=1.0] v 48 pillager[scguns:pax] · flat | 570 | 76 % | 0.27 | +0.02 | 9 | +3 | 0.043 | 0.0028 |
| rally 8 [dragonsteel_fire_sword=1.0] v 16 zombie · flat | 4 | 100 % | 0.00 | -0.00 | 0 | +0 | 0.3 | 4.1e-07 |
| rally 8 [dragonsteel_fire_sword=1.0] v 4 ravager · flat | 4 | 100 % | 0.06 | -0.00 | 2 | -2 | 0.13 | 0.033 |
| rally 8 [dragonsteel_ice_sword=1.0] v 16 zombie · flat | 4 | 100 % | 0.00 | -0.00 | 0 | +0 | 0.29 | 8.8e-07 |
| rally 8 [dragonsteel_ice_sword=1.0] v 4 ravager · flat | 4 | 100 % | 0.11 | +0.03 | 4 | -4 | 0.28 | 0.048 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 10 blaze · flat | 8 | 100 % | 0.02 | -0.02 | 7 | +3 | 0.036 | 0.00024 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 16 pillager[scguns:pax] · forest | 15 | 93 % | 0.22 | +0.02 | 3 | -1 | 0.084 | 0.0016 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 16 pillager[scguns:pax] · village | 75 | 76 % | 0.10 | +0.01 | 44 | +2 | 0.021 | 0.00028 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 24 creeper · flat | 8 | 100 % | 0.00 | -0.00 | 10 | -4 | 0.11 | 5.3e-07 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 28 skeleton · flat | 8 | 25 % | 0.09 | -0.04 | 28 | +28 | 0.029 | 0.00015 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 pillager[scguns:pax] · forest | 15 | 87 % | 0.28 | -0.05 | 4 | +0 | 0.17 | 0.0015 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 pillager[scguns:pax] · village | 75 | 63 % | 0.18 | +0.01 | 36 | -3 | 0.046 | 0.00053 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 34 zombie · flat | 1 | 100 % | 0.01 | +0.01 | 5 | -5 | 0.16 | 0.0017 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 37 zombie · flat | 3 | 100 % | 0.00 | +0.00 | 26 | -26 | 2 | 0.028 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 6 blaze · flat | 8 | 100 % | 0.00 | -0.00 | 3 | -1 | 0.03 | 1.5e-05 |
| rally 8 [iron_sword=1.0] v 12 guard · flat | 40 | 95 % | 0.01 | -0.01 | 9 | -1 | 0.036 | 0.027 |
| rally 8 [iron_sword=1.0] v 12 vindicator · corridors | 105 | 83 % | 0.06 | -0.06 | 23 | -9 | 0.12 | 0.026 |
| rally 8 [iron_sword=1.0] v 12 vindicator · flat | 105 | 100 % | 0.00 | +0.00 | 1 | -0 | 0.071 | 0.041 |
| rally 8 [iron_sword=1.0] v 12 vindicator · village | 30 | 70 % | 0.14 | -0.14 | 60 | +16 | 0.077 | 0.014 |
| rally 8 [iron_sword=1.0] v 16 pillager[scguns:pax] · village | 15 | 100 % | 0.00 | +0.00 | 2 | +1 | 0.081 | 0.028 |
| rally 8 [iron_sword=1.0] v 20 zombie · flat | 1 | 100 % | 0.01 | -0.01 | 2 | -2 | 0.17 | 0.0053 |
| rally 8 [iron_sword=1.0] v 23 zombie · flat | 2 | 100 % | 0.00 | +0.00 | 8 | -8 | 0.6 | 0.029 |
| rally 8 [iron_sword=1.0] v 24 creeper · flat | 6 | 67 % | 0.08 | -0.01 | 8 | +8 | 0.03 | 0.00057 |
| rally 8 [iron_sword=1.0] v 26 zombie · flat | 1 | 100 % | 0.00 | +0.00 | 2 | -2 | 0.15 | 0.0013 |
| rally 8 [iron_sword=1.0] v 28 skeleton · flat | 8 | 100 % | 0.12 | -0.08 | 4 | +3 | 0.12 | 0.0011 |
| rally 8 [iron_sword=1.0] v 29 zombie · flat | 1 | 100 % | 0.01 | +0.01 | 1 | -1 | 0.16 | 0.0028 |
| rally 8 [iron_sword=1.0] v 31 zombie · flat | 5 | 100 % | 0.00 | +0.00 | 3 | +1 | 0.63 | 0.015 |
| rally 8 [iron_sword=1.0] v 32 pillager[scguns:pax] · village | 15 | 100 % | 0.00 | +0.00 | 1 | -0 | 0.12 | 0.016 |
| rally 8 [iron_sword=1.0] v 4 ravager · flat | 4 | 100 % | 0.00 | +0.00 | 1 | -1 | 8.8e-06 | 0.1 |
| rally 8 [iron_sword=1.0] v 6 guard · flat | 60 | 100 % | 0.05 | -0.00 | 5 | -0 | 0.044 | 0.0011 |

## Los 10 peor predichos (fuera de muestra: (1 − acierto) + error de vivos)

- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 vindicator · forest — acierto 33 %, error 0.23: resultado partido (blue 31/60, red 25/60); kite 24/corrida; stand-off 17/corrida; terreno forest
- rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 28 skeleton · flat — acierto 25 %, error 0.09: límite de tiempo 56 %; resultado partido (draw 9/16, blue 7/16)
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · village — acierto 48 %, error 0.23: límite de tiempo 32 %; resultado partido (blue 202/401, draw 129/401); stand-off 62/corrida; etiquetas standoff:losRelease; terreno village
- rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · village — acierto 53 %, error 0.19: límite de tiempo 40 %; resultado partido (blue 18/30, draw 12/30); stand-off 46/corrida; etiquetas off:cover; terreno village
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 vindicator · forest — acierto 50 %, error 0.13: resultado partido (red 32/60, blue 25/60); kite 22/corrida; stand-off 17/corrida; terreno forest
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village — acierto 53 %, error 0.15: límite de tiempo 45 %; resultado partido (blue 66/120, draw 54/120); stand-off 100/corrida; etiquetas off:cover; terreno village
- rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 pillager[scguns:pax] · village — acierto 63 %, error 0.18: límite de tiempo 35 %; resultado partido (blue 93/150, draw 52/150); etiquetas standoff:losRelease; terreno village
- rally 8 [bow=1.0] v 48 pillager[scguns:pax] · flat — acierto 76 %, error 0.27: stand-off 155/corrida
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · corridors — acierto 80 %, error 0.28: terreno corridors
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · corridors — acierto 60 %, error 0.07: límite de tiempo 27 %; resultado partido (red 16/30, draw 8/30); terreno corridors

## Deja fuera un tamaño, por clave

| clave (sin nº rojo) | rojos predichos | n | ganador acertado | error vivos (fracción) |
|---|---|---|---|---|
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v pillager[scguns:pax] · forest | 48 | 30 | 93 % | 0.23 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v pillager · flat | 48 | 90 | 100 % | 0.00 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v pillager[scguns:pax] · forest | 48 | 90 | 96 % | 0.22 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v vindicator · forest | 48 | 60 | 42 % | 0.20 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v pillager · flat | 64 | 90 | 100 % | 0.01 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v pillager[scguns:pax] · forest | 64 | 30 | 93 % | 0.18 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v vindicator · forest | 64 | 60 | 53 % | 0.12 |
| rally 8 [bow=1.0] v pillager[scguns:pax] · flat | 48 | 1140 | 79 % | 0.29 |

# F111 · modelo sin entidades v1 (P(azul gana) = logística del margen final de la v0)

Mismas filas, claves, exclusiones, leyes y a, b que la v0 de arriba. Margen m = vivos azules/azules iniciales − vivos rojos/rojos iniciales al final de la simulación v0 (bando a 0 o `capSeconds`). P = 1/(1+e^(−k·m)), una sola pendiente k global (sin término independiente) que minimiza el Brier en las semillas pares. Empate (tope de tiempo) = "no gana".

Pendiente ajustada k = 2.970 (deja fuera un tamaño: k = 4.425, ajustada en rojos ≤ 32).

## Brier

| validación | n | Brier v1 | referencia: clase mayoritaria del emparejamiento (0/1) | frecuencia del emparejamiento (informativo) | moneda |
|---|---|---|---|---|---|
| dentro de muestra (pares) | 3611 | 0.1139 | — | — | 0.25 |
| fuera de muestra (pares → impares) | 3601 | 0.1186 | 0.1422 | 0.0987 | 0.25 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1590 | 0.1484 | 0.1981 | 0.1615 | 0.25 |

## Calibración fuera de muestra (5 tramos de P)

| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |
|---|---|---|---|---|
| 0.0–0.2 | 403 | 0.113 | 0.060 | +0.053 |
| 0.2–0.4 | 262 | 0.307 | 0.214 | +0.094 |
| 0.4–0.6 | 3 | 0.430 | 0.000 | +0.430 |
| 0.6–0.8 | 971 | 0.791 | 0.708 | +0.083 |
| 0.8–1.0 | 1962 | 0.901 | 0.915 | -0.014 |

Error de vivos azules (sin cambio, es el de la v0): fuera de muestra 0.141 (n 3601); deja fuera un tamaño 0.243 (n 1590).

Máxima diferencia de calibración en tramos con n ≥ 50: 0.094.

Veredicto (regla de F111): **APRUEBA** — Brier v1 0.1186 ≤ referencia 0.1422; tramos n ≥ 50 todos a ≤ 0,10.


# F113 · modelo sin entidades v2 (término independiente + factor de daño azul; vivos con escala)

Mismas filas, claves, particiones y a, b que la v0/v1. P = 1/(1+e^(−(k·m + b))), m = margen final de la v0 con el ritmo de bajas del azul multiplicado por d (un solo d global, nada por emparejamiento). d por rejilla log 1/4..4 + sección áurea; k, b por descenso por coordenadas, minimizando el Brier en pares. Vivos v2 = min(1, s · vivos v0), una escala global s ajustada en pares (error medio absoluto).

Filas: ajuste (pares) 3611, prueba (impares) 3601; deja fuera un tamaño: ajuste 1109, prueba 1590.

Prueba de vida (b = 0, d = 1, k reajustado = 2.971): Brier fuera 0.1186 frente a v1 0.1186 → **VÁLIDA** (±0,001).

Parámetros v2: d = 0.742, k = 3.337, b = +0.318 (deja fuera un tamaño: d = 0.308, k = 1.959, b = +3.035). Escala de vivos s = 1.073 (deja fuera un tamaño: 1.096).

## Brier

| validación | n | v1 | v2 | frecuencia del emparejamiento (informativo) |
|---|---|---|---|---|
| dentro de muestra (pares) | 3611 | — | 0.1122 | — |
| fuera de muestra (pares → impares) | 3601 | 0.1186 | 0.1166 | 0.0987 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1590 | 0.1484 | 0.1560 | 0.1615 |

## Calibración v2 fuera de muestra (5 tramos de P)

| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |
|---|---|---|---|---|
| 0.0–0.2 | 500 | 0.104 | 0.092 | +0.012 |
| 0.2–0.4 | 168 | 0.247 | 0.202 | +0.045 |
| 0.4–0.6 | 15 | 0.454 | 1.000 | -0.546 |
| 0.6–0.8 | 1138 | 0.747 | 0.717 | +0.030 |
| 0.8–1.0 | 1780 | 0.930 | 0.928 | +0.002 |

Signo de la diferencia por tramo (con n > 0): ++−++. Máxima diferencia con n ≥ 50: 0.045.

## Vivos azules (error medio absoluto, fracción del bando)

| validación | n | v0/v1 | v2 (escala s) |
|---|---|---|---|
| fuera de muestra (pares → impares) | 3601 | 0.141 | 0.138 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1590 | 0.243 | 0.235 |

Veredicto (regla de F113): **NO** — Brier fuera 0.1166 (≤ 0,11 aprueba, ≥ 0,115 NO), dejando fuera un tamaño 0.1560 (≤ 0,176), peor tramo n ≥ 50 0.045 (≤ 0,08). **VIVOS NO APRUEBA** — error de vivos v2 fuera 0.138 (≤ 0,12).

