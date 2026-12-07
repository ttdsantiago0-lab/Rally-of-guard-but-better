# F83 · modelo sin entidades v0 (Lanchester por emparejamiento)

Generado por `tools/fuera_de_vista.py` en 15 s. Filas leídas 51702; usadas 10926 en 120 emparejamientos.

Modelo: dA/dt = −b·R·A^(2−p), dR/dt = −a·A·R^(2−q); p, q = ley del arma del que dispara (1 lineal, 2 cuadrada), pasos de 1 s hasta un bando a 0 o `capSeconds` (empate). a, b por emparejamiento (rejilla log); clave = Rally/GV, kit azul (fracciones de `extra.kit:*`), tier, nº azul, enemigo (+arma), terreno, nº rojo.

Leyes ajustadas: `arco` = 1.25, `cuerpo` = 1.5, `mixto` = 1.25, `r:cuerpo` = 1.25, `r:pistola` = 1.25, `r:tiro` = 1.5

Excluidas (no campo abierto o jefes): espejo guardia v guardia 20992, refugio 6022, jefes 3481, montados 2028, estructura 1889, unidades 799, aldea 600, instrucción 510, fuerzas 402, escolta 156, oleadas 115, rejilla de escudos 60, marcha 44, cebo 30; ignoradas: control/stuck/retried 3639, bando vacío 9

## Totales

| validación | n | ganador acertado | error medio vivos azules (fracción del bando) | (de 8) | error medio segundos |
|---|---|---|---|---|---|
| dentro de muestra (semillas pares) | 5466 | 82.4 % | 0.148 | 1.18 | 16.3 |
| fuera de muestra (semillas impares) | 5457 | 81.7 % | 0.151 | 1.20 | 16.6 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1770 | 78.6 % | 0.252 | 2.02 | 22.4 |

Techo de acierto de ganador de cualquier modelo determinista por emparejamiento (clase mayoritaria, semillas pares): 82.4 %.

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
| rally 10 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village | 15 | 87 % | 0.13 | -0.02 | 28 | +0 | 0.011 | 0.00088 |
| rally 12 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village | 30 | 87 % | 0.12 | -0.01 | 31 | +5 | 0.0096 | 0.00074 |
| rally 4 [bow=1.0] v 8 blaze · flat | 15 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.13 | 1.9e-06 |
| rally 4 [iron_sword=1.0] v 8 creeper · flat | 15 | 100 % | 0.05 | -0.05 | 5 | -0 | 0.074 | 0.0013 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · forest | 15 | 100 % | 0.13 | -0.00 | 4 | +2 | 0.051 | 0.0012 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · village | 15 | 53 % | 0.19 | +0.07 | 45 | -11 | 0.018 | 0.00088 |
| rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 48 pillager[scguns:pax] · forest | 15 | 93 % | 0.25 | +0.07 | 6 | -1 | 0.065 | 0.0015 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village | 345 | 52 % | 0.16 | -0.01 | 44 | +1 | 0.013 | 0.0011 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 12 minecraft:wither_skeleton · flat | 12 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.055 | 1.3e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager · flat | 15 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.046 | 1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager · hill | 15 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.044 | 4.1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager[scguns:pax] · forest | 15 | 100 % | 0.16 | +0.05 | 5 | -0 | 0.033 | 0.0017 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 pillager[scguns:pax] · village | 477 | 86 % | 0.17 | +0.02 | 31 | -2 | 0.015 | 0.0016 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · corridors | 15 | 80 % | 0.28 | -0.02 | 53 | +40 | 0.021 | 0.0053 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · flat | 345 | 100 % | 0.15 | +0.01 | 7 | +0 | 0.048 | 0.0074 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · forest | 30 | 100 % | 0.02 | +0.00 | 5 | +1 | 0.053 | 0.012 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · hill | 15 | 100 % | 0.13 | +0.07 | 2 | -1 | 0.068 | 0.012 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 21 zombie · flat | 12 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.053 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 creeper · flat | 27 | 100 % | 0.00 | -0.00 | 2 | -0 | 0.044 | 4.1e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 minecraft:drowned · flat | 12 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.046 | 3e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 minecraft:spider · flat | 9 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.057 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 24 vindicator · flat | 15 | 100 % | 0.01 | -0.01 | 2 | +0 | 0.063 | 0.0092 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 25 minecraft:spider · flat | 3 | 100 % | 0.00 | -0.00 | 1 | +1 | 0.051 | 6e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 minecraft:stray · flat | 12 | 100 % | 0.00 | -0.00 | 2 | +1 | 0.036 | 1.9e-07 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager · flat | 60 | 100 % | 0.00 | -0.00 | 8 | -1 | 0.029 | 1.9e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · flat | 30 | 97 % | 0.21 | +0.05 | 4 | -1 | 0.048 | 0.0022 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · forest | 180 | 100 % | 0.17 | +0.02 | 5 | -0 | 0.041 | 0.0016 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · village | 440 | 50 % | 0.19 | -0.00 | 46 | +1 | 0.015 | 0.0015 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · corridors | 15 | 60 % | 0.07 | -0.07 | 60 | +15 | 0.019 | 0.0046 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · flat | 60 | 100 % | 0.02 | -0.02 | 2 | +1 | 0.053 | 0.0055 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · forest | 134 | 89 % | 0.12 | -0.01 | 25 | -6 | 0.041 | 0.0048 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 34 skeleton · flat | 12 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.038 | 2.4e-07 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 40 minecraft:husk · flat | 12 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.039 | 2.8e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 pillager · flat | 45 | 100 % | 0.00 | -0.00 | 3 | +1 | 0.03 | 1.5e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 pillager[scguns:pax] · forest | 45 | 98 % | 0.18 | +0.02 | 6 | +1 | 0.044 | 0.0015 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 vindicator · forest | 30 | 33 % | 0.23 | -0.23 | 37 | +2 | 0.017 | 0.0028 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 6 minecraft:vindicator · flat | 12 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.065 | 6e-06 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 pillager · flat | 45 | 100 % | 0.00 | -0.00 | 4 | -1 | 0.03 | 1.8e-05 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 pillager[scguns:pax] · forest | 15 | 100 % | 0.20 | -0.18 | 6 | +4 | 0.06 | 0.0028 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 vindicator · forest | 30 | 50 % | 0.13 | -0.13 | 33 | -3 | 0.015 | 0.0018 |
| rally 8 [bow=0.5,iron_sword=0.5] v 12 zombie · flat | 12 | 100 % | 0.00 | -0.00 | 1 | -0 | 0.06 | 0.00019 |
| rally 8 [bow=0.5,iron_sword=0.5] v 24 creeper · flat | 24 | 100 % | 0.09 | -0.04 | 1 | +0 | 0.055 | 0.0034 |
| rally 8 [bow=0.5,iron_sword=0.5] v 40 skeleton · flat | 24 | 100 % | 0.06 | -0.01 | 1 | -0 | 0.044 | 0.00051 |
| rally 8 [bow=0.8,ironLegs=0.2,iron_sword=0.2,shield=0.2] v 32 pillager[scguns:pax] · forest | 15 | 100 % | 0.13 | -0.02 | 5 | -0 | 0.043 | 0.0024 |
| rally 8 [bow=0.8,ironLegs=0.2,iron_sword=0.2,shield=0.2] v 32 pillager[scguns:pax] · village | 30 | 80 % | 0.18 | +0.02 | 17 | +17 | 0.0027 | 0.00026 |
| rally 8 [bow=1.0] v 13 zombie · flat | 12 | 100 % | 0.00 | -0.00 | 0 | +0 | 0.077 | 6e-06 |
| rally 8 [bow=1.0] v 16 pillager[scguns:pax] · forest | 15 | 100 % | 0.10 | -0.02 | 2 | -0 | 0.039 | 0.0039 |
| rally 8 [bow=1.0] v 24 creeper · flat | 12 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.053 | 1.9e-05 |
| rally 8 [bow=1.0] v 32 pillager[scguns:pax] · flat | 105 | 86 % | 0.29 | +0.02 | 5 | +0 | 0.041 | 0.0032 |
| rally 8 [bow=1.0] v 32 pillager[scguns:pax] · forest | 45 | 73 % | 0.11 | -0.11 | 6 | -1 | 0.068 | 0.015 |
| rally 8 [bow=1.0] v 46 skeleton · flat | 12 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.051 | 1.9e-05 |
| rally 8 [bow=1.0] v 48 pillager[scguns:pax] · flat | 660 | 75 % | 0.28 | -0.00 | 9 | +2 | 0.046 | 0.0032 |
| rally 8 [callwell=0.9] v 16 pillager[scguns:pax] · flat | 1 | 100 % | 0.00 | +0.00 | 0 | -0 | 2.4e-06 | 0.044 |
| rally 8 [callwell=1.0] v 11 pillager[scguns:pax] · flat | 30 | 80 % | 0.06 | -0.06 | 2 | +1 | 0.19 | 0.1 |
| rally 8 [callwell=1.0] v 13 pillager[scguns:pax] · flat | 30 | 100 % | 0.00 | +0.00 | 2 | -2 | 0.13 | 0.088 |
| rally 8 [callwell=1.0] v 16 pillager[scguns:pax] · flat | 74 | 100 % | 0.00 | +0.00 | 2 | -2 | 0.13 | 0.068 |
| rally 8 [callwell=1.0] v 16 vindicator · flat | 199 | 70 % | 0.29 | +0.05 | 6 | -6 | 0.19 | 0.028 |
| rally 8 [callwell=1.0] v 24 vindicator · flat | 30 | 100 % | 0.00 | +0.00 | 1 | +0 | 0.13 | 0.029 |
| rally 8 [callwell=1.0] v 8 pillager[scguns:pax] · flat | 60 | 97 % | 0.16 | -0.03 | 2 | +0 | 0.092 | 0.01 |
| rally 8 [desolate_dagger=1.0] v 4 ravager · flat | 30 | 100 % | 0.00 | +0.00 | 2 | +1 | 0.00055 | 0.092 |
| rally 8 [dragonsteel_fire_sword=1.0] v 16 zombie · flat | 4 | 100 % | 0.00 | -0.00 | 0 | -0 | 0.12 | 1.9e-06 |
| rally 8 [dragonsteel_fire_sword=1.0] v 4 ravager · flat | 42 | 100 % | 0.09 | -0.02 | 0 | -0 | 0.077 | 0.028 |
| rally 8 [dragonsteel_ice_sword=1.0] v 16 zombie · flat | 4 | 100 % | 0.00 | -0.00 | 0 | +0 | 0.12 | 1.9e-06 |
| rally 8 [dragonsteel_ice_sword=1.0] v 4 ravager · flat | 42 | 100 % | 0.10 | +0.00 | 0 | -0 | 0.074 | 0.017 |
| rally 8 [dragonsteel_lightning_sword=1.0] v 4 ravager · flat | 30 | 100 % | 0.07 | -0.02 | 3 | -3 | 0.13 | 0.068 |
| rally 8 [infernal_forge=1.0] v 3 ravager · flat | 60 | 100 % | 0.14 | +0.01 | 5 | -5 | 0.088 | 0.1 |
| rally 8 [infernal_forge=1.0] v 4 ravager · flat | 90 | 72 % | 0.22 | -0.01 | 2 | +0 | 0.077 | 0.11 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 10 blaze · flat | 12 | 100 % | 0.01 | -0.01 | 6 | +3 | 0.022 | 0.00024 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 16 pillager[scguns:pax] · forest | 15 | 93 % | 0.22 | +0.02 | 3 | -1 | 0.039 | 0.0022 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 16 pillager[scguns:pax] · village | 75 | 76 % | 0.09 | +0.02 | 44 | +3 | 0.01 | 0.00038 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 24 creeper · flat | 12 | 100 % | 0.00 | -0.00 | 9 | -1 | 0.036 | 1.9e-07 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 28 skeleton · flat | 12 | 33 % | 0.10 | -0.08 | 23 | +23 | 0.0088 | 0.00023 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 31 zombie · flat | 5 | 100 % | 0.00 | -0.00 | 3 | -2 | 0.046 | 0.00065 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 pillager[scguns:pax] · forest | 15 | 87 % | 0.28 | -0.04 | 4 | +0 | 0.057 | 0.0022 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 pillager[scguns:pax] · village | 75 | 63 % | 0.20 | +0.12 | 37 | +4 | 0.014 | 0.00053 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 32 zombie · flat | 1 | 100 % | 0.00 | -0.00 | 1 | +1 | 0.048 | 0.0013 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 33 zombie · flat | 1 | 100 % | 0.00 | -0.00 | 5 | +5 | 0.048 | 0.0018 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 34 zombie · flat | 1 | 100 % | 0.00 | +0.00 | 5 | -5 | 0.055 | 0.0026 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 37 zombie · flat | 3 | 100 % | 0.00 | +0.00 | 17 | -10 | 0.11 | 0.0096 |
| rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 6 blaze · flat | 12 | 100 % | 0.00 | -0.00 | 3 | -2 | 0.023 | 2.4e-05 |
| rally 8 [iron_sword=1.0] v 12 guard · flat | 40 | 95 % | 0.01 | -0.01 | 9 | -1 | 0.011 | 0.027 |
| rally 8 [iron_sword=1.0] v 12 vindicator · corridors | 105 | 83 % | 0.06 | -0.06 | 23 | -10 | 0.043 | 0.027 |
| rally 8 [iron_sword=1.0] v 12 vindicator · flat | 105 | 100 % | 0.00 | +0.00 | 1 | -0 | 0.021 | 0.041 |
| rally 8 [iron_sword=1.0] v 12 vindicator · village | 30 | 70 % | 0.14 | -0.14 | 60 | +15 | 0.032 | 0.016 |
| rally 8 [iron_sword=1.0] v 16 pillager[scguns:pax] · village | 15 | 100 % | 0.00 | +0.00 | 2 | +1 | 0.021 | 0.028 |
| rally 8 [iron_sword=1.0] v 20 zombie · flat | 1 | 100 % | 0.01 | +0.01 | 3 | -3 | 0.074 | 0.0074 |
| rally 8 [iron_sword=1.0] v 23 zombie · flat | 2 | 100 % | 0.00 | +0.00 | 4 | +1 | 0.096 | 0.02 |
| rally 8 [iron_sword=1.0] v 24 creeper · flat | 9 | 56 % | 0.07 | -0.02 | 6 | +6 | 0.01 | 0.00077 |
| rally 8 [iron_sword=1.0] v 25 zombie · flat | 2 | 100 % | 0.00 | +0.00 | 1 | +1 | 0.046 | 0.00088 |
| rally 8 [iron_sword=1.0] v 26 zombie · flat | 1 | 100 % | 0.00 | -0.00 | 2 | -2 | 0.055 | 0.002 |
| rally 8 [iron_sword=1.0] v 28 skeleton · flat | 12 | 100 % | 0.10 | -0.02 | 3 | +1 | 0.043 | 0.0011 |
| rally 8 [iron_sword=1.0] v 29 zombie · flat | 1 | 100 % | 0.01 | +0.01 | 1 | -1 | 0.063 | 0.0044 |
| rally 8 [iron_sword=1.0] v 31 zombie · flat | 7 | 100 % | 0.00 | +0.00 | 3 | +2 | 0.13 | 0.015 |
| rally 8 [iron_sword=1.0] v 32 pillager[scguns:pax] · village | 15 | 100 % | 0.00 | +0.00 | 1 | -0 | 0.022 | 0.016 |
| rally 8 [iron_sword=1.0] v 32 zombie · flat | 1 | 100 % | 0.00 | +0.00 | 3 | +3 | 0.12 | 0.013 |
| rally 8 [iron_sword=1.0] v 4 ravager · flat | 12 | 100 % | 0.00 | +0.00 | 1 | -0 | 0.0014 | 0.096 |
| rally 8 [iron_sword=1.0] v 6 guard · flat | 60 | 100 % | 0.05 | -0.00 | 5 | -0 | 0.033 | 0.0015 |
| rally 8 [iron_sword=1.0] v 6 vindicator · corridors | 30 | 83 % | 0.25 | -0.09 | 29 | -3 | 0.022 | 0.017 |
| rally 8 [iron_sword=1.0] v 8 vindicator · corridors | 30 | 40 % | 0.24 | -0.24 | 66 | +29 | 0.024 | 0.022 |
| rally 8 [primitive_club=1.0] v 4 ravager · flat | 30 | 53 % | 0.47 | +0.01 | 2 | +1 | 0.051 | 0.055 |
| rally 8 [primitive_club=1.0] v 8 ravager · flat | 60 | 52 % | 0.44 | -0.44 | 7 | +0 | 0.053 | 0.068 |
| rally 8 [silver_sword=1.0] v 4 iceandfire:dread_thrall · flat | 30 | 100 % | 0.00 | -0.00 | 1 | +0 | 0.046 | 1.9e-07 |
| rally 8 [void_forge=1.0] v 4 ravager · flat | 30 | 93 % | 0.15 | +0.06 | 1 | -1 | 0.068 | 0.071 |

## Los 10 peor predichos (fuera de muestra: (1 − acierto) + error de vivos)

- rally 8 [primitive_club=1.0] v 4 ravager · flat — acierto 53 %, error 0.47: resultado partido (blue 36/60, red 24/60)
- rally 8 [primitive_club=1.0] v 8 ravager · flat — acierto 52 %, error 0.44: resultado partido (red 67/120, blue 53/120)
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 vindicator · forest — acierto 33 %, error 0.23: resultado partido (blue 31/60, red 25/60); kite 24/corrida; stand-off 17/corrida; terreno forest
- rally 8 [iron_sword=1.0] v 8 vindicator · corridors — acierto 40 %, error 0.24: límite de tiempo 28 %; resultado partido (red 22/60, blue 21/60); terreno corridors
- rally 8 [ironLegs=1.0,iron_sword=1.0,shield=1.0] v 28 skeleton · flat — acierto 33 %, error 0.10: límite de tiempo 54 %; resultado partido (draw 13/24, blue 11/24)
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · village — acierto 50 %, error 0.19: límite de tiempo 40 %; resultado partido (blue 446/881, draw 350/881); stand-off 82/corrida; etiquetas standoff:losRelease; terreno village
- rally 8 [bow=0.2,ironLegs=0.8,iron_sword=0.8,shield=0.8] v 32 pillager[scguns:pax] · village — acierto 53 %, error 0.19: límite de tiempo 40 %; resultado partido (blue 18/30, draw 12/30); stand-off 46/corrida; etiquetas off:cover; terreno village
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village — acierto 52 %, error 0.16: límite de tiempo 44 %; resultado partido (blue 366/690, draw 305/690); stand-off 100/corrida; etiquetas off:cover; terreno village
- rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 64 vindicator · forest — acierto 50 %, error 0.13: resultado partido (red 32/60, blue 25/60); kite 22/corrida; stand-off 17/corrida; terreno forest
- rally 8 [callwell=1.0] v 16 vindicator · flat — acierto 70 %, error 0.29: resultado partido (blue 289/400, red 111/400); stand-off 13/corrida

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
| rally 8 [bow=1.0] v pillager[scguns:pax] · flat | 48 | 1320 | 77 % | 0.30 |

# F111 · modelo sin entidades v1 (P(azul gana) = logística del margen final de la v0)

Mismas filas, claves, exclusiones, leyes y a, b que la v0 de arriba. Margen m = vivos azules/azules iniciales − vivos rojos/rojos iniciales al final de la simulación v0 (bando a 0 o `capSeconds`). P = 1/(1+e^(−k·m)), una sola pendiente k global (sin término independiente) que minimiza el Brier en las semillas pares. Empate (tope de tiempo) = "no gana".

Pendiente ajustada k = 2.515 (deja fuera un tamaño: k = 4.425, ajustada en rojos ≤ 32).

## Brier

| validación | n | Brier v1 | referencia: clase mayoritaria del emparejamiento (0/1) | frecuencia del emparejamiento (informativo) | moneda |
|---|---|---|---|---|---|
| dentro de muestra (pares) | 5466 | 0.1379 | — | — | 0.25 |
| fuera de muestra (pares → impares) | 5457 | 0.1401 | 0.1776 | 0.1153 | 0.25 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1770 | 0.1591 | 0.2141 | 0.1728 | 0.25 |

## Calibración fuera de muestra (5 tramos de P)

| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |
|---|---|---|---|---|
| 0.0–0.2 | 456 | 0.131 | 0.064 | +0.067 |
| 0.2–0.4 | 433 | 0.270 | 0.180 | +0.090 |
| 0.4–0.6 | 75 | 0.410 | 0.267 | +0.143 |
| 0.6–0.8 | 1820 | 0.757 | 0.699 | +0.057 |
| 0.8–1.0 | 2673 | 0.873 | 0.883 | -0.011 |

Error de vivos azules (sin cambio, es el de la v0): fuera de muestra 0.151 (n 5457); deja fuera un tamaño 0.252 (n 1770).

Máxima diferencia de calibración en tramos con n ≥ 50: 0.143.

Veredicto (regla de F111): **NO APRUEBA** — Brier v1 0.1401 ≤ referencia 0.1776; tramos n ≥ 50 no todos a ≤ 0,10.


# F113 · modelo sin entidades v2 (término independiente + factor de daño azul; vivos con escala)

Mismas filas, claves, particiones y a, b que la v0/v1. P = 1/(1+e^(−(k·m + b))), m = margen final de la v0 con el ritmo de bajas del azul multiplicado por d (un solo d global, nada por emparejamiento). d por rejilla log 1/4..4 + sección áurea; k, b por descenso por coordenadas, minimizando el Brier en pares. Vivos v2 = min(1, s · vivos v0), una escala global s ajustada en pares (error medio absoluto).

Filas: ajuste (pares) 5466, prueba (impares) 5457; deja fuera un tamaño: ajuste 1109, prueba 1770.

Prueba de vida (b = 0, d = 1, k reajustado = 2.513): Brier fuera 0.1401 frente a v1 0.1401 → **VÁLIDA** (±0,001).

Parámetros v2: d = 0.898, k = 2.919, b = -0.213 (deja fuera un tamaño: d = 0.302, k = 1.961, b = +3.052). Escala de vivos s = 1.036 (deja fuera un tamaño: 1.096).

## Brier

| validación | n | v1 | v2 | frecuencia del emparejamiento (informativo) |
|---|---|---|---|---|
| dentro de muestra (pares) | 5466 | — | 0.1358 | — |
| fuera de muestra (pares → impares) | 5457 | 0.1401 | 0.1378 | 0.1153 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1770 | 0.1591 | 0.1679 | 0.1728 |

## Calibración v2 fuera de muestra (5 tramos de P)

| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |
|---|---|---|---|---|
| 0.0–0.2 | 759 | 0.107 | 0.115 | -0.008 |
| 0.2–0.4 | 205 | 0.244 | 0.195 | +0.049 |
| 0.4–0.6 | 15 | 0.542 | 1.000 | -0.458 |
| 0.6–0.8 | 2165 | 0.727 | 0.671 | +0.056 |
| 0.8–1.0 | 2313 | 0.884 | 0.936 | -0.052 |

Signo de la diferencia por tramo (con n > 0): −+−+−. Máxima diferencia con n ≥ 50: 0.056.

## Vivos azules (error medio absoluto, fracción del bando)

| validación | n | v0/v1 | v2 (escala s) |
|---|---|---|---|
| fuera de muestra (pares → impares) | 5457 | 0.151 | 0.150 |
| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | 1770 | 0.252 | 0.244 |

Veredicto (regla de F113): **NO** — Brier fuera 0.1378 (≤ 0,11 aprueba, ≥ 0,115 NO), dejando fuera un tamaño 0.1679 (≤ 0,176), peor tramo n ≥ 50 0.056 (≤ 0,08). **VIVOS NO APRUEBA** — error de vivos v2 fuera 0.150 (≤ 0,12).


# F437 · fuera de vista v3 (nitidez por tamaño y por clase; vivos bimodales)

Mismas filas, claves, particiones y a, b que v0/v1/v2. P = 1/(1+e^(−(k_c·m·(S/16)^γ + b))), m = margen v0 con el ritmo azul × d, S = A0 + R0. v3a: γ, d, k, b globales (γ por rejilla −0,5..1,5 + áurea; para cada γ, d por rejilla log 1/4..4 + áurea y k (log 0,01..1000), b por descenso por coordenadas), todo en semillas pares. v3b: v3a + k por clase bc×rc con ≥ 300 filas de ajuste (γ, d, b de la v3a). Vivos v3 = P · max(s · vivos v0, c). El Brier se cuenta por celda (emparejamiento, A0, R0, tope), que es exacto: dentro de una celda el margen es el mismo.

Filas: ajuste 5466 (117 celdas), prueba 5457 (113 celdas); deja fuera un tamaño: ajuste 1109, prueba 1770.

Prueba de vida (γ = 0, k global, d/k/b reajustados: d = 0.896, k = 2.902, b = -0.203): Brier fuera 0.1378 frente a v2 0.1378 → **VÁLIDA** (±0,001).

## 1. Descomposición del hueco de la v2 (prueba, por celda)

Exceso = Brier v2 de la celda − f(1−f), f = frecuencia de victoria del emparejamiento en el ajuste. Filas con emparejamiento en el ajuste: 5457. Brier v2 medio 0.1378 = suelo f(1−f) 0.1124 + exceso 0.0253.

| celda (emparejamiento) | n | P v2 | f ajuste | f prueba | Brier v2 | f(1−f) | exceso | exceso × n |
|---|---|---|---|---|---|---|---|---|
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 pillager[scguns:pax] · village | 440 | 0.75 | 0.51 | 0.50 | 0.311 | 0.250 | +0.061 | +27.0 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,scutum=0.5] v 32 pillager[scguns:pax] · village | 345 | 0.80 | 0.54 | 0.52 | 0.324 | 0.249 | +0.075 | +26.0 |
| rally 8 [bow=1.0] v 48 pillager[scguns:pax] · flat | 660 | 0.70 | 0.79 | 0.75 | 0.191 | 0.167 | +0.024 | +15.9 |
| rally 8 [primitive_club=1.0] v 8 ravager · flat | 60 | 0.12 | 0.40 | 0.48 | 0.385 | 0.240 | +0.145 | +8.7 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 16 vindicator · flat | 345 | 0.84 | 1.00 | 1.00 | 0.024 | 0.000 | +0.024 | +8.3 |
| rally 8 [bow=0.8,ironLegs=0.2,iron_sword=0.2,shield=0.2] v 32 pillager[scguns:pax] · village | 30 | 0.67 | 0.17 | 0.17 | 0.388 | 0.139 | +0.250 | +7.5 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 48 vindicator · forest | 30 | 0.17 | 0.47 | 0.57 | 0.406 | 0.249 | +0.157 | +4.7 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · forest | 134 | 0.68 | 0.87 | 0.89 | 0.144 | 0.110 | +0.033 | +4.5 |
| rally 8 [bow=0.5,ironLegs=0.5,iron_sword=0.5,shield=0.5] v 32 vindicator · flat | 60 | 0.73 | 1.00 | 1.00 | 0.072 | 0.000 | +0.072 | +4.3 |
| rally 8 [callwell=1.0] v 16 vindicator · flat | 199 | 0.72 | 0.75 | 0.70 | 0.211 | 0.189 | +0.022 | +4.3 |

| tramo A0 + R0 | n | exceso medio | exceso × n / N total |
|---|---|---|---|
| ≤ 16 | 690 | +0.0247 | +0.0031 |
| 17–40 | 3578 | +0.0268 | +0.0176 |
| 41–100 | 1189 | +0.0213 | +0.0047 |

| clase bc×rc | n | exceso medio | exceso × n / N total |
|---|---|---|---|
| mixto×pistola | 1712 | +0.0345 | +0.0108 |
| mixto×cuerpo | 824 | +0.0334 | +0.0050 |
| arco×pistola | 989 | +0.0263 | +0.0048 |
| cuerpo×cuerpo | 1155 | +0.0168 | +0.0035 |
| cuerpo×pistola | 450 | +0.0090 | +0.0007 |
| cuerpo×tiro | 48 | +0.0241 | +0.0002 |
| mixto×tiro | 228 | +0.0041 | +0.0002 |
| arco×tiro | 27 | +0.0039 | +0.0000 |
| arco×cuerpo | 24 | +0.0039 | +0.0000 |

## 2-5. Ajustes v3

v3a: γ = -0.207, d = 0.919, k = 3.317, b = -0.232 (deja fuera un tamaño: γ = -0.500, d = 0.313, k = 2.916, b = +2.960).

v3b, k por clase (filas de ajuste): `arco×pistola` 4.786 (988), `cuerpo×cuerpo` 3.415 (1165), `cuerpo×pistola` 2.767 (450), `mixto×cuerpo` 6.484 (825), `mixto×pistola` 2.306 (1711); con < 300 (k global): `arco×cuerpo` (24), `arco×tiro` (27), `cuerpo×tiro` (48), `mixto×tiro` (228).

Vivos v3 (con v3b): s = 1.125, c = 0.000 (deja fuera un tamaño: s = 1.011, c = 0.568).

| medida | v2 hoy | v3a | v3b | meta O10 |
|---|---|---|---|---|
| Brier fuera (pares → impares) | 0.1378 | 0.1371 | 0.1312 | ≤ 0,11 |
| Brier dejando fuera un tamaño (rojos ≤ 32 → ≥ 48) | 0.1679 | 0.1734 | 0.2354 | ≤ 0,176 |
| peor tramo de calibración n ≥ 50 | 0.056 | 0.086 | 0.123 | ≤ 0,08 |
| error de vivos fuera | 0.150 | 0.168 (v3b) | — | ≤ 0,12 |
| error de vivos dejando fuera un tamaño | 0.244 | 0.271 | — | — |

Aporte: tamaño (v2 → v3a) +0.0006; clase (v3a → v3b) +0.0059. Generado en 16 s.

Veredicto (regla de F437): **NO**. **VIVOS NO APRUEBA** (error de vivos v3 fuera 0.168, ≤ 0,12).

