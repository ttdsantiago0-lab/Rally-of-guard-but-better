# Manual de campo v0 (torneo de doctrinas, 2026-11-04; filas de esqueleto con rango confirmadas el mismo día, lote 20261104-202223)

Lo que la simulación **demostró** que funciona, con su evidencia. Cada fila salió de: calibración (la respuesta base
gana ≈ 50 %), descarte (n = 6), final (n = 30) y **confirmación con otras semillas** (n = 30, semillas 1001+). Una
fila entra como **CONFIRMADA** solo si gana a la base por más de 2 errores estándar, en victoria o en supervivientes,
en la final **y** en la confirmación. 8 guardias de rango 1, mobs nativos (su equipo, vida y daño reales), campo plano,
medianoche fija. Datos: `tools/torneo-data/t2/`, `t3/`, `t3-confirm/`; tablas: `python3 tools/torneo.py confirm …`.

Las respuestas de hoy son etiquetas; aquí cada una lleva el **nombre del comportamiento** que la hace ganar.

## Comportamientos con nombre

| Nombre | Qué hacen | Pieza de la simulación |
|---|---|---|
| **Tiro a quemarropa** | Los tiradores disparan aunque un amigo esté a menos de 5 bloques del blanco. Nuestras flechas ya atraviesan a los nuestros (`RallyFriendlyFireHandler`), así que esa distancia solo les quitaba disparos: con ella dejaban de tirar 2–5 veces por cada disparo. | `quemarropa` (`clearance:1`) |
| **Tirar desde donde están** | Los tiradores no se acercan a su "distancia óptima" (15 bloques): tiran quietos desde su sitio. Contra esqueletos los deja fuera del alcance enemigo. | `quietos` (STILL) y `volea` (VOLLEY corregida) |
| **Escudo arriba** | El escudo sube en cuanto hay blanco y solo baja el instante del golpe (Guard Villagers lo baja mucho más). | `escudoarriba` (`gv:shieldAlways`) |
| **Corro de escudos** | Los escudos forman en círculo. | `circulo` |
| **Creepers: tiradores y escudos atacan, espadas no** | Los tiradores y los escudos atacan a los creepers; la espada sin escudo no se les acerca. | `gv:creepers` |
| **Pantalla de escudos** (escolta) | Los escudos de una escolta se ponen entre los tiradores y el protegido, mirándolos; sin tiradores propios, la mitad va a por los del enemigo. | `escort:defend` (vs `off:screen`), ronda 17 |
| **Tortuga y carga** | Avanzar en tortuga (escudos arriba, sin romper filas) y atacar a 6 bloques del enemigo. | `march:TESTUDO` + `marchCharge:6`, ronda 19 |
| **Escudo contra lo que escupe** | Desde rango 1, escudo arriba y cara a blazes, ghasts y dragones que atacan a los nuestros. | `#rallyguard:shield_threats` (vs `off:threats`), ronda 20 |
| **Apartarse del cuerpo a cuerpo** | Un arquero a pie con un enemigo cuerpo a cuerpo (no tirador, no volador) a menos de 6 bloques corre hasta quedar a 11 y vuelve a tirar (mientras corre, 2 s, no se planta); si no hay camino, se queda y pelea. No en la tortuga ni montado. | `act:kite` (vs `off:kite`), ronda 27 |
| **Pelear contra el enderman enojado** | Los que no son tiradores atacan al enderman que ya se enojó (Guard Villagers lo tenía en su lista negra). Los arqueros no: sus flechas no le dan. | vs `off:enderman`, ronda 27 |

## Filas del manual

| Amenaza | Composición | Hacer | Final (victoria / superv., Δ vs base) | Confirmación (Δ vs base) | Estado |
|---|---|---|---|---|---|
| zombi | arqueros | Tiro a quemarropa | 100 % / 100 % (+17 / +38) | +19 / +42 | **CONFIRMADA** |
| zombi | arqueros | Tirar desde donde están | 100 % / 99 % (+17 / +37) | +19 / +38 | **CONFIRMADA** |
| zombi | línea (4 escudos + 4 arcos) | Tiro a quemarropa | 100 % / 99 % (+18 / +41) | +20 / +40 | **CONFIRMADA** |
| zombi | caballería (4 espadas + 4 arcos) | Tiro a quemarropa | 100 % / 96 % (+37 / +37) | +30 / +36 | **CONFIRMADA** |
| zombi | escudos | Corro de escudos | 70 % / 57 % (+20 / +19) | +47 / +39 | probable (positiva en ambos lotes, > 2 EE solo en la confirmación) |
| zombi | espadas | Corro | 63 % / 47 % (+21 / +15) | +37 / +29 | probable (ídem) |
| esqueleto | escudos | Escudo arriba | 55 % / 66 % (+23 / +32) | +29 / +50 | **CONFIRMADA** |
| esqueleto | escudos | Corro de escudos | 58 % / 54 % (+27 / +21) | +36 / +39 | **CONFIRMADA** |
| esqueleto | espadas | Corro | 87 % / 78 % (+16 / +19) | +13 / +11 | probable |
| esqueleto | arqueros | Tirar desde donde están (quietos) | 100 % / 93 % (+48 / +54) | +19 / +31 | **CONFIRMADA** |
| esqueleto | arqueros | Tirar desde donde están (volea, alcance máximo) | 100 % / 94 % (+48 / +55) | +19 / +34 | **CONFIRMADA** |
| esqueleto | línea | Tirar desde donde están (quietos) | 100 % / 96 % (+48 / +60) | +53 / +72 | **CONFIRMADA** |
| esqueleto | línea | Tirar desde donde están (volea, alcance máximo) | 97 % / 96 % (+45 / +60) | +55 / +72 | **CONFIRMADA** |
| esqueleto | caballería | Tiro a quemarropa | 87 % / 75 % (+47 / +50) | +50 / +50 | **CONFIRMADA** |
| creeper | arqueros / línea / escudos | Atacarlos | supervivientes +40 / +32 / +19 | +36 / +42 / +25 | **CONFIRMADA** |
| creeper | espadas sin escudo | No atacarlos | −11 atacando | −12 atacando | probable (mismo signo en ambos lotes) |
| creeper | caballería | — | +19 atacando | +4 | no confirmada |

Los creepers se midieron como supervivientes azules con 12, 24 y 40 creepers juntos (n = 30 por modo y lote).

## Comer (ronda 4, idea de David; final + confirmación, n = 30 cada uno, semillas 1 y 1001)

Pan ×16 por guardia. **En la mano izquierda** lo usa Guard Villagers (`GuardRunToEatGoal`: se aleja del atacante, come y
se cura); **en la mochila** lo come Rally en el sitio por debajo del 40 % de vida (`GuardPack.consume`). Los escudos no
pueden llevarlo en la mano (la ocupa el escudo). Datos: `tools/torneo-data/t4/`, `t4-confirm/`.

| Amenaza | Composición | Sin comida | Pan en la mano | Pan en la mochila |
|---|---|---|---|---|
| zombi | espadas | 26 % | **92–95 %** (+63–66) CONFIRMADA | 77–90 % (+51–58) CONFIRMADA |
| zombi | escudos | 70 % | — | 90–95 % (+20–35) CONFIRMADA |
| zombi | arqueros | 80 % | **94–97 %** (+13–14; superv. +28–37) CONFIRMADA | 80–88 % no confirmada |
| zombi | línea | 63 % | 93 % (+20–30) CONFIRMADA | 97–100 % (+23–37) CONFIRMADA |
| zombi | caballería | 63 % | **100 %** (+23–37) CONFIRMADA | 97–100 % CONFIRMADA |
| esqueleto | espadas | 84 % | 93–95 % CONFIRMADA | **98–100 %** CONFIRMADA |
| esqueleto | escudos | 13 % | — | **60–63 %, supervivientes 100 %** (+45–47) CONFIRMADA |
| esqueleto | arqueros | 87 % | 100 % CONFIRMADA | 100 % CONFIRMADA |
| esqueleto | línea | 42 % | **100 %** (+55–58) CONFIRMADA | 95–97 % CONFIRMADA |
| esqueleto | caballería | 40 % | **95 %** (+52–55) CONFIRMADA | 93–98 % CONFIRMADA |

(Los porcentajes de "sin comida" son de la final; la base gana más o menos según el lote, por eso cuentan los Δ.)

**Lectura:** la comida es **el efecto más grande medido hasta hoy**, más que cualquier formación o modo de fuego.
- Contra zombis (te rodean), **irse a comer** (mano) le gana a comer en el sitio (mochila): espadas 92 % frente a 77 %;
  los arqueros solo mejoran si se alejan a comer.
- Contra esqueletos, ambas sirven; los escudos con comida en la mochila **no pierden a nadie** (aunque la batalla dure
  más: 90–99 s).
- Dilema real de diseño: **escudo o comida en la mano**. La mochila resuelve el escudo, pero rinde menos contra hordas.
- Consecuencia para el plan de trabajo: la **logística de comida** (fase E3C: reponer, repartir) es oficio de primera,
  no un detalle. Falta medir **cuánta** comida hace falta (16 panes es generoso) y "rotar" de verdad (que alguien cubra
  al que se va a comer y otro tape su hueco).

## Ronda 5: los valores por defecto del juego frente a lo de antes (n = 30 por fila; `tools/torneo-data/t5/`)

Lo que David decidió llevar al juego (`combat/FieldManual`: tiro a quemarropa, creepers para tiradores y escudos, escudo
arriba contra tiradores, mano izquierda escudo > tótem > comida, comer de la mochila), comparado con el comportamiento
anterior (`antes`, con interruptores `off:*`). Victoria / supervivientes:

| Amenaza | Espadas | Escudos | Arqueros | Línea | Caballería |
|---|---|---|---|---|---|
| zombi | 13 / 8 frente a 20 / 13 | 50 / 39 frente a 53 / 40 | **100 / 100** frente a 83 / 62 | **100 / 98** frente a 67 / 45 | **100 / 99** frente a 73 / 68 |
| esqueleto | 90 / 77 frente a 77 / 65 | 7 / 6 frente a 22 / 20 | 70 / 53 frente a 77 / 55 | **78 / 57** frente a 48 / 31 | **87 / 78** frente a 33 / 27 |
| creeper (superv.) | 34 frente a 35 | **74** frente a 40 | **63** frente a 39 | **64** frente a 35 | **48** frente a 26 |

- El tiro a quemarropa por defecto se nota donde el manual lo predijo (todo lo que tira, contra zombis; la caballería
  contra esqueletos), y los creepers ya no matan a tiradores ni escudos.
- **Arqueros contra esqueletos no mejoraban**: lo que ganó ahí fue *tirar desde donde están* (quietos / volea), que no
  estaba entre los valores por defecto del juego. **Llevado al juego el 2026-11-05 y CONFIRMADO** (`holdGroundAgainstShooters`:
  un tirador cuyo blanco dispara tira quieto en vez de acercarse a 15 bloques). Contra esqueletos, victoria /
  supervivientes frente a `antes` (n = 30; semillas 1–30 y 1001–1030): arqueros 100 / 98 % frente a 63–77 / 52–57 %;
  línea 100 / 99–100 % frente a 33 / 21–28 %; caballería 83–90 / 73–74 % frente a 47–53 / 32–37 %. Espadas sin
  cambio (no aplica). Datos: `t5/20261105-070544`, `t5-confirm/20261105-070743`.
- **Escudo arriba, primera versión: no hacía nada.** La sonda `t5-shield-probe` (telemetría por segundo) mostró por qué:
  Guard Villagers ya sube el escudo cuando el blanco es un tirador a ≥ 5 bloques, y la regla "el blanco dispara" decía
  lo mismo (bloqueaban el 43 % del tiempo, igual que antes). El interruptor global de GV que ganó en la ronda 3 lo tenía
  arriba el 89 %, sobre todo en la **mitad del tiempo en que el guardia no tiene blanco pero le siguen disparando**.
- **Segunda versión (bajo fuego = su blanco dispara o un tirador le dio en los últimos 5 s): no confirmada.** El
  mecanismo se repite en los dos lotes (bloquean el 59–60 % del tiempo frente al 41–42 %, paran ≈ 100 golpes frente a
  ≈ 65, reciben ≈ 20 menos con el escudo bajo), pero los supervivientes no: +17 ± 8 con las semillas 1–30 y +3 ± 7 con
  las 1001–1030. Para acercarse al 89 % haría falta subirlo "mientras haya tiradores cerca", no solo 5 s tras un golpe.
  Ojo: lo que ganó en la ronda 3 fue **aguantar, no matar** (batallas hasta el tiempo límite con casi todos vivos).
- **Tercera versión, CONFIRMADA (David, 2026-11-05: contra tiradores, primero sobrevivir).** Bajo fuego = su blanco
  dispara, o un tirador le dio en los últimos 5 s, o **un tirador enemigo que lo ve está a ≤ 24 bloques**; y no está
  rodeado (< 2 enemigos cuerpo a cuerpo a ≤ 3 bloques). Supervivientes frente a `antes`, n = 30 por fila:

  | Contra esqueletos | Semillas 1–30 | Semillas 1001–1030 | Tiempo bloqueando |
  |---|---|---|---|
  | Escudos | 73 % frente a 10 % (+63 ± 6) | 65 % frente a 14 % (+51 ± 7) | 93–94 % frente a 43–44 % |
  | Línea | 60 % frente a 36 % (+23 ± 10) | 64 % frente a 44 % (+20 ± 10) | 90 % frente a 52–53 % |

  Las victorias de los escudos apenas cambian (+13 ± 10 y +3 ± 7: la batalla llega al tiempo límite), pero dejan menos
  esqueletos en pie (≈ 2,5 frente a ≈ 5,8). Contra zombis no cambia nada (bloquean el 18–20 % del tiempo en ambos
  casos; escudos +6 y +16 de supervivientes, sin significación), como se buscaba. Datos: `t5/` y `t5-confirm/`
  (`20261105-054149`, `20261105-054334`).

## Ronda 6: oleadas (David, 2026-11-05; `tools/torneo-data/t6/`, `python3 tools/torneo.py waves …`)

"Un grupo bien organizado debería sobrevivir varias oleadas; el límite es la comida o demasiados a la vez." Hasta 10
olas, una tras otra, con 20 s de pausa entre olas para comer y reagruparse; n ≈ 10 por fila. Olas superadas (media),
manual de campo nuevo (`base`) frente a `antes`:

| Olas | Composición | Sin comida: antes → ahora | Con comida (pan ×16 en la mochila): antes → ahora |
|---|---|---|---|
| 12 zombis | arqueros | 2,0 → **10** (11/11 todas) | 2,6 → **10** (10/10) |
| 12 zombis | línea | 5,4 → **10** (11/11) | 9,0 → **10** (10/10) |
| 12 zombis | escudos | 9,4 → 9,3 | 10 → 10 |
| 10 mezcladas | arqueros | 1,5 → 5,2 | 2,1 → 5,5 |
| 10 mezcladas | línea | 3,9 → 7,8 | 6,3 → **9,9** (9/10 todas) |
| 10 mezcladas | escudos | 5,5 → 6,1 | 8,1 → 8,6 |

- Con el manual nuevo, una línea con comida aguanta **las 10 olas mezcladas** en 9 de cada 10 corridas; antes caía
  hacia la sexta.
- **La comida pesa sobre todo en olas mezcladas** (línea 7,8 → 9,9; escudos 6,1 → 8,6). Contra 12 zombis por ola ya no
  hace falta. En la pausa de 20 s el grupo entero recupera poco (+4 a +11 de vida entre los 8). Comer es lo que sostiene.
- **Fallo encontrado**: en olas mezcladas, 13 de 28 corridas de arqueros con el manual nuevo terminaron atascadas
  contra los últimos 1–4 esqueletos. Los arqueros "tiran desde donde están", los esqueletos se quedan lejos o sin línea
  de tiro, y nadie hace daño en 45 s. Eso también le baja a los arqueros las olas superadas de esta tabla.

## Rondas 15–16: moral en olas grandes (`tools/torneo-data/t15/`, `t16/`)

Ronda 15 (olas mezcladas de 22, con comida): con la moral encendida, una línea de 8 se rompía casi siempre (hasta el
97 % de la unidad rota a la vez) y pasaba 5,8 de 10 olas frente a 10 sin moral. La causa medida
(`act:moraleDown:<causa>`): **"superados en número"** y el **contagio** que lo sigue, que restaban moral todo el rato
aunque la unidad estuviera ganando sin bajas. Ronda 16: **superar en número asusta solo al 20 % mientras la unidad no
tiene bajas**, y vuelve a pesar entero al llegar al 15 % de bajas (`Morale`, factor de intercambio; `off:moraleExchange`
= la regla vieja). Dos lotes por regla, n = 24–35:

| Unidad | Regla vieja | Regla nueva | Sin moral |
|---|---|---|---|
| línea de rango 1 | 7,0 olas, 3,5 en pie, hasta 91 % rota; 17 de 35 corridas se quedan sin pelea (los rotos huyen) | **10 olas**, 7,8 en pie, hasta 6 % rota | 10 olas, 7,9 en pie |
| línea de reclutas (rango 0) | 3,8 olas, 2,8 en pie, 98 % rota | **9,8 olas**, 5,0 en pie, hasta 57 % rota | — |

La moral sigue existiendo: los reclutas aún vacilan y se rompen más que los veteranos; lo que se quitó es el miedo a
un enemigo numeroso que no les está haciendo daño. **Se queda.**

## Rondas 22, 25 y 26: el bestiario (2026-11-08; 8 guardias de rango 1 en línea o arqueros, con pan; GitHub Actions)

"Gana" cuenta el empate como medio. `antes` = el manual de campo apagado; `base` = encendido. n = 4–10 por fila.

- **Vanilla (ronda 25, n = 10)**: con el manual, casi todo es 100 %. Donde el manual se nota: **husks ×40** 40 → 100 %
  (vivos 29 → 98 %), **esqueletos wither ×12** vivos 48 → 100 %, **ahogados ×24** vivos 65 → 100 %. Lo que falla:
  **endermans 0 %** con o sin manual (Guard Villagers los tiene en su lista negra: nadie les pega) y **vindicadores ×12**
  30 % (×6: 100 %).
- **Voladores del modpack** (endermaptera, pájaros estinfálidos, vex, ghasts, phantoms, hasta 8): 88–100 %.
- **Cuerpo a cuerpo y tiradores de Alex's Caves e Ice and Fire** (deeplings, dread thralls, vallumraptores, redcoats,
  disidentes, magos deep one): 100 % hasta 8–16. Se rompen al subir el número: troll ×4 50 %, deepling brute ×4 75 %,
  dread lich ×4 0 %, ignited revenant ×4 12 %, forsaken ×2 0 %, devastador ×4 0 %.
- **Depredadores de Alex's Mobs** (oso, tigre, rinoceronte, komodo, anaconda, cocodrilo, buitre de almas, tusklin):
  100 %, salvo el cocodrilo contra la línea (×4: 67 %, se mete al agua y la pelea se alarga).
- **Dragones de Ice and Fire por edad** (`redNbt:{AgeTicks}`): joven (25 días) 93–100 %; adulto (60 días) 33–67 %;
  **anciano (90 días) 0 %, sin matar ninguno**. Fuego, hielo y rayo igual.
- **Gigantes**: dread queen y cockatrice 100 %; warped mosco 67–83 %; dread knight ×4 50–67 %; gorgona: arqueros 0 %
  (la mirada los petrifica a distancia), línea 83 % con 31 % vivos; tremorsaurio ×2 14–17 %; luxtructosaurio y gusano
  del vacío 33–43 % (empates: no lo matan en 3 minutos); **Tremorzilla 12–28 %, 0 muertes, corridas atascadas**.
- **Jefes de Cataclysm** (Ignis, Harbinger, Monstruosidad de netherita, Guardián del End), **warden** y **cíclope**:
  **0 %, sin hacerles daño que cuente**. La hidra: 40 % (empates).

Lectura: 8 guardias bien llevados ganan a casi todo lo que aparece de noche, en cualquier mod. Lo que no ganan es lo
que el juego pone como jefe. La ronda 28 mide cuántos hacen falta (16 / 32 / 64, mitad escudos y mitad arcos).

**Jefes: calidad, no cantidad (rondas 28 y 30, 2026-11-08).** Con equipo de hierro, ni 64 guardias ganan a Ignis,
Harbinger, Guardián del End, Monstruosidad de netherita o Tremorzilla (0 %): el daño sube mucho menos que el número.
Los **mismos 16** con netherita encantada (Filo V, Poder V, Protección IV) ganan el **100 %** al dragón de fuego
anciano, al Guardián del End, al Harbinger y a la Monstruosidad, con 82–97 % vivos (n = 6 por fila). Diamante o
netherita sin encantar casi no cambian nada. Siguen sin ganar: Ignis (17 %), Tremorzilla (0 %, aunque le hacen seis
veces más daño) y el luxtructosaurio (su vida no baja nunca en el registro: revisar si es inmune o si la lectura falla).
Lectura para el diseño: lo que hace a un guardia capaz contra jefes es la calidad de su equipo, que es justo lo que da
la consagración con tributo (`docs/TRIBUTO.md`).
**Ronda 31 (2026-11-09):** ningún encantamiento solo, sobre hierro, gana a un jefe (Poder V, Filo V o Protección IV:
0–12 % de victorias). Protección es el que más acerca: los guardias viven mucho más (Harbinger: 2 → 72 % vivos) y le
bajan más vida, pero no lo matan. El paquete completo (netherita con los tres) sigue ganando: Monstruosidad y
Guardián del End 100 %, Harbinger 75 %, Ignis 38 % (n = 8). Tremorzilla: 0 % con todo (n = 11–15; con el paquete
completo le dejan 282 de vida en vez de 395). Lectura: lo que gana es aguantar **y** pegar a la vez; la consagración
debería subir las dos cosas juntas. Contra Tremorzilla e Ignis el equipo no basta: toca táctica y armas.
**Ronda 32 (2026-11-09): cada jefe pide otra composición.** Mismos 16 en netherita encantada, solo cambia cómo
pelean (% victorias, n = 8–16):

| Jefe | Línea | Solo arcos | Solo escudos | Solo espadas | Volea a 60 | Tortuga |
|---|---|---|---|---|---|---|
| Harbinger | **100** | 0 | **100** | 67 | 89 | 88 |
| Ignis | 11 | **50** | 0 | 0 | 11 | 38 |
| Tremorzilla | 0 | 0 | 0 (61 % vivos) | 0 | 0 | 0 |

Contra el Harbinger, solo arcos pierde siempre y solo escudos gana siempre; contra Ignis es al revés (los arcos son los
únicos que lo bajan a la mitad; de cerca los queman). No hay una composición buena para todo: elegir la composición
según el enemigo es justamente lo que debe hacer el Battle Planner (y la doctrina por amenaza). Tremorzilla sigue sin
caer con nada de esto: lo que más lo aguanta son los escudos.

**Muñeco y moral (rondas 33–34, 2026-11-09).**
- *La moral les cuesta la mitad contra los jefes.* En las peleas contra jefes se rompe el 79–90 % de los guardias (el
  primero a los ~20 s). Con la moral apagada, la misma táctica: Ignis 44 → **100 %**, y todas las peleas terminan en
  la mitad del tiempo (Harbinger 123 → 55 s); los guardias golpean 2–3 veces más por segundo vivo. Hasta el muñeco de
  1024 de vida los asustaba ("monstruo"). Tremorzilla: 0 → **33 %** sin moral (n = 12–16), lo primero que lo mata.
  **Decisión de David (2026-11-09): la funcionalidad primero.** En el juego, los veteranos (rango 3 o más,
  `[morale] fearlessRank`) nunca temen ni se rompen; las pruebas contra jefes se hacen sin moral (`off:morale`). La
  moral se retomará solo si mejora el mod.

**Cuántos guardias hacen falta (ronda 35, 2026-11-09).** Sin moral, línea mitad escudos y mitad arcos, n = 5–6 por
celda: el grupo más chico probado que gana el 80 % o más.

| Amenaza | Hierro | Netherita encantada |
|---|---|---|
| Dragón de fuego joven | 2 | 2 |
| Dragón de fuego adulto | 8 | 4 |
| Dragón de fuego anciano | más de 32 (60 % con 16 y con 32) | 8 |
| Monstruosidad de netherita | no gana ni con 16 | 4 |
| Guardián del End | no gana ni con 16 | 4 |
| Harbinger | no gana ni con 16 | 4–8 (71–83 %) |
| Ignis | no gana ni con 32 (20 %) | 8 (80 %) |
| Tremorzilla | no gana ni con 32 | 32 (83 %; 16: 20 %) |

La progresión que buscaba David sale sola: con buen equipo el número baja a la mitad o a un cuarto, y contra los jefes
el hierro no alcanza a ningún tamaño (la inmunidad de medio segundo por golpe pone el techo). Son pocas corridas por
celda: es la primera tabla, no la definitiva.
- *Daño máximo de un guardia solo contra el muñeco* (daño por segundo, sin moral, n = 7–9): arco de hierro 5,2;
  arco con Poder V 13,2; espada de hierro 2,4; espada de netherita con Filo V 4,2; escudo + espada 2,1 → 4,6. El arco
  pega 2–3 veces más que la espada.
- *Juntos contra un solo blanco, cada guardia pega mucho menos* (8 contra el muñeco: arcos 5,2 → 1,6 por guardia,
  espadas 2,4 → 0,9). Es una regla de Minecraft: un mob que acaba de recibir un golpe es inmune medio segundo, salvo a
  un golpe más fuerte. Contra un blanco único caben unos 2 golpes completos por segundo, vengan de 3 guardias o de
  300. Por eso más guardias casi no suben el daño contra un jefe y un golpe más fuerte (equipo, consagración,
  maestría) sí. Candidatas que salen de aquí: tiros coordinados que caigan justo cuando termina esa inmunidad, y
  repartir guardias entre varios blancos.

## Ronda 36: armas de fuego (2026-11-10; `tools/torneo-data/t36/`)

Meta de David: que contra pistoleros los guardias saquen resultados parecidos a los de contra esqueletos **sin tocar
el daño de las armas ni la defensa del escudo**: por coordinación. 8 guardias, sin moral, con pan, n = 6.

| Enemigo | Composición | Base (% victorias / % vivos) | Volea empezando a 60 |
|---|---|---|---|
| 16 saqueadores con Pax | arqueros | 0 / 0 | **83 / 71** |
| 16 saqueadores con Pax | línea | 100 / 46 | **100 / 94** |
| 16 saqueadores con Pax | línea con escudo romano | 100 / 50 | **100 / 94** |
| 16 saqueadores con Pax | escudos | 100 / 94 | — |
| 8 saqueadores con Pax | arqueros | 50 / 23 | **100 / 100** |
| 8 vindicadores con Callwell | arqueros / escudos | 100 / 100 · 100 / 73 | — |
| 8–16 casacas rojas, 8 disidentes | todas | 100 / ~100 | — |
| 16 esqueletos (control) | todas | 100 / 100 | — |

Lectura: los pistoleros propios de Scorched Guns no son el problema (su daño llega como flecha y el manual ya sabe
pelear contra tiradores). El problema es el saqueador con Pax: dispara rápido a media distancia. **Mantener la
distancia y disparar en volea** (nuestro alcance es mayor que el suyo) lo lleva a cifras de esqueleto sin cambiar
ningún número. Los escudos paran las balas. La cobertura empeora (los guardias se separan de la línea) y la tortuga no
cambia nada. Es la primera regla del "programa táctico" (`docs/RALLY_TACTICAL_SYSTEM.md` §3). Candidata: confirmar
con otras semillas (ronda 37) antes de ponerla por defecto.

## Noche del 2026-11-11: rondas 37–41 (`tools/torneo-data/night/`)

8 guardias, sin moral, con pan. % victorias / % vivos.

**Ronda 37, distancia contra pistoleros.** Confirmación con otras semillas (n = 20, semilla 1001), 16 saqueadores con
Pax: arqueros 5/1 → **100/81** con volea a 60; línea 80/29 → **100/98**; línea romana 85/35 → **100/96**. Confirmado.
Barrido (n = 8): la volea gana desde 50 bloques (arqueros a 40: 25/8; a 50: 100/67; a 80: 100/91) y **el modo volea
es lo que la sostiene**: "fuego normal empezando a 60" da 0/0 en arqueros (el guardia camina hasta su distancia
óptima y entra en la de ellos). Con volea a 60 una línea de 8 gana a 24 y a 32 Pax (100/83–86). Vindicadores con
Callwell ×16: línea 0/0 → 100/48, arqueros 67/31 → 100/100. Hornlins y piglins con armas: ya 100/≈100.

**Ronda 41, la regla puesta por defecto** (`standOffVsGuns`: un tirador cuyo blanco lleva un arma de Scorched Guns
dispara en volea y se aleja a 48–56 bloques), empezando a 30 bloques como en el juego, n = 10, regla / sin regla:

| Enemigo | arqueros | línea | línea romana | escudos |
|---|---|---|---|---|
| 16 Pax | **100/84** · 0/0 | **100/98** · 90/35 | **100/98** · 80/34 | 100/88 · 100/84 |
| 32 Pax | **80/39** · 0/0 | **100/60** · 40/19 | **100/96** · 100/41 | 90/75 · 100/88 |
| 16 vindicadores con Callwell | **100/100** · 50/8 | **100/50** · 60/24 | **100/54** · 10/4 | 0/0 · 0/0 |
| 16 casacas rojas, 16 esqueletos (control) | sin cambio (100/100) | sin cambio | sin cambio | sin cambio |

Es la meta de David cumplida para los saqueadores: resultados de esqueleto sin tocar daño ni escudos. Pendiente: los
escudos solos contra Callwell (0 %): la regla no los toca (no son tiradores); es un hueco de composición, no de regla.

**Ronda 38, fuego coordinado** (`combat/FireWindows`; dos lotes, semillas 1 y 1001, n = 6–8 cada uno):
- *Contra muchos blancos* (24 zombis, 16 esqueletos): mismo resultado (100/100) con **un tercio menos de flechas**
  (arqueros contra zombis 130 → 80; esqueletos 88 → 52–60) y la pelea **acaba antes** (16 → 12 s; 21 → 17 s). Los
  golpes dentro de la invulnerabilidad bajan de 25–50 por pelea a 2–9. Repartir y sincronizar dan lo mismo aquí.
- *Contra un solo blanco* (muñeco, dragón adulto, Harbinger, Ignis): **sincronizar** gasta 60–75 % menos flechas
  (muñeco 551 → 151, Ignis 388 → 152) con el mismo daño total: confirma que el techo contra jefes es la regla de
  invulnerabilidad, no la puntería. Repartir no cambia nada (no hay a quién repartir). No sube las victorias: las
  diferencias entre filas están dentro del ruido.
- *Contra Pax con volea a 60*: sin efecto (ya gana).
Lectura: es una mejora de **logística** (flechas = tributo y suministro) y de tiempo, no de victorias. Candidata a
regla por defecto ("no gastar flechas en un blanco invulnerable"), pendiente de decidir con David.

**Ronda 39, laboratorio de retirada** (arena de 96 con muro, n = 6; pelear / RETIRARSE):
- Contra 1 dragón joven: pelear 100/100; retirarse 83–100/83–90 y tarda 3 veces más.
- Contra 1 dragón adulto: pelear 100/65–81; retirarse **17/15** (línea) y **0/0** (caballería).
- Contra 3–5 dragones: nadie gana; al minuto 2 siguen vivos más **peleando** (línea contra 3 jóvenes 92 % vivos
  peleando, 64 % retirándose; caballería 69 % → 20 %).
Lectura: hoy la retirada es peor que pelear en todos los casos. Huir de un volador más rápido que tú sin dejar de
disparar ni cubrirse regala tiempo de aliento. Una retirada buena necesita retaguardia que siga tirando, escudos
detrás y un punto seguro (o terreno abierto para medir llegada): primera tarea concreta de la fase 4.

**Ronda 40, techo del cerebro contra jefes** (netherita encantada, n = 5): el oráculo completo (información perfecta)
contra Tremorzilla con 16 guardias pasa de 0 % a 14 %, con 32 de 80 % a 100 %; el fuego sincronizado sin trampas da
lo mismo que el oráculo (16: 25 %; 32: 100/68). Contra Ignis con 4: Rally 40 %, oráculo 60 %, sincro 80 %. El
cerebro tiene margen pequeño contra jefes; el resto es cuerpo y equipo.
Repetición con semillas 1001: igual (Tremorzilla 16: Rally 20 %, oráculo 29 %, sincro 33 %; 32: 100 % los tres).

**Ronda 42, "cuántos guardias" con fuego sincronizado** (la tabla de la ronda 35, n = 5): el número mínimo casi no
cambia (dragón adulto 4/8, anciano 8 en netherita, Ignis 8, Tremorzilla 32); Harbinger con 4 en netherita 71–83 % →
100 %, Tremorzilla con 16 20 % → 50 %. Señal pequeña, a confirmar. Contra los jefes, el fuego sincronizado ahorra
flechas, no guardias.

**Ronda 43 (parcial), techos de la ronda 24 con fuego sincronizado:** fantasmas ×20–35: mismo resultado dentro del
ruido, golpes en invulnerabilidad 22–31 → 2–13. Zombis, esqueletos y olas de quiebre: seguían corriendo al cerrar.

## Rondas 44–45: retirada nueva y distancia aprendida (2026-11-11 tarde; `tools/torneo-data/night/20261111-16*`)

**Ronda 44, retirada.** Causa del fracaso de la ronda 39: escudos y caballería dejaban de pelear al retirarse, y la
orden de retroceso marcaba a la escuadra como "en retirada", así que nadie respondía. La nueva (`RETREAT_FIGHTING`, por
defecto en RETIRARSE) aguanta disparando, retrocede un salto disparando y repite; si el enemigo queda fuera de alcance
sigue alejándose. % vivos al final (n = 6–12), nueva / vieja / pelear sin retirarse:

| Contra | línea | arqueros | caballería |
|---|---|---|---|
| 1 dragón adulto | **94** / 2 / 92 | 96 / 94 / 94 | 75 / 0 / 83 |
| 3 dragones jóvenes | **99** / 33 / 95 | 98 / 99 / 97 | 80 / 12 / 89 |
| 5 dragones jóvenes | **79** / 10 / 74 | 89 / 91 / 91 | **41** / 6 / 19 |
| 32 vindicadores | **48** / 9 / 46 (gana 100 %) | 100 / 88 / 100 | 0 / 0 / 0 |
| 3 dragones adultos | 2 / 0 / 2 | 2 / 7 / 0 | 0 / 0 / 0 |

Lectura: la retirada ya no cuesta vidas (igual o mejor que quedarse a pelear) y gana el doble de distancia al enemigo
(distancia media 20–29 frente a 8–15). Contra lo que no se puede ganar (3 dragones adultos) nadie sobrevive dentro de
una arena con muro: escapar de verdad necesita terreno abierto y un refugio (siguiente versión del laboratorio).

**Ronda 45, distancia contra pistoleros: fija contra aprendida** (n = 8; % victorias / % vivos). La aprendida empieza a
36, se aleja 4 por bala recibida, se acerca 1 cada 2 s sin balas, y dispara directo dentro del alcance del arco:

| Contra | Composición | fija (48–56) | aprendida | sin regla |
|---|---|---|---|---|
| 16 Pax | arqueros / línea / línea romana | 100/95 · 100/89 · 100/92 | 100/89 · 100/95 · 100/88 | 25/8 · 88/41 · 100/42 |
| 32 Pax | arqueros / línea / línea romana | **88/36** · 100/66 · 100/83 | 12/3 · 88/62 · 100/88 | 0/0 · 50/17 · 88/31 |
| 16 Callwell | arqueros / línea / línea romana | 100/100 · 100/55 · 100/66 | 100/100 · 100/61 · 100/66 | 100/91 · 75/39 · 75/38 |
| Pax y Callwell | caballería | 25/11 · 0/0 · 100/47 | 38/8 · 0/0 · 100/47 | 25/12 · 0/0 · 75/38 |

Lectura: para las líneas da lo mismo; para arqueros solos contra muchos Pax, aprender la distancia **cuesta caro**
(cada lección es una bala). Queda la fija por defecto; la aprendida sigue apagada (`standOffAdaptive`). **La caballería
es el hueco contra armas de fuego** (0–38 % contra Pax): la regla no la toca porque el jinete lo conduce la montura.

## Mecánicas de los jefes, leídas en su código fuente (2026-11-11; ficha F4, paso previo)

Fuente: Cataclysm `lender544/new1.20.1` rama `1.21`; Alex's Caves `AlexModGuy/AlexsCaves` rama `1.21.1`. Cambia la
lectura de las rondas 30–42: contra estos jefes el techo **no** es solo la invulnerabilidad de medio segundo.

**Cataclysm (Ignis, Harbinger, Monstruosidad, Guardián del End)**, en `hurt()` y en este orden:
1. Tope por golpe (`damage_cap`): 20–25.
2. **Caída por distancia del TIRADOR** (no de la flecha): daño completo hasta `range_cap`, cae a 0 en 1,5 ×.
   - Ignis: 15 → 22,5.
   - Guardián: 12 → 18.
   - Monstruosidad: 18 → 27.
   - Harbinger: 35 → 52,5.
   - Un arquero a 30 bloques de Ignis no le hace nada.
3. **Tope de daño por segundo compartido** entre todos los atacantes (`dps_cap`, antes de armadura): Ignis 14,
   Harbinger 14, Monstruosidad 20, Guardián 13. Muerte más rápida posible: 26–33 s, la ataque quien la ataque.
4. Luego la armadura (10–20).
5. Se cura 25 de vida por segundo si se queda sin blanco 10 s. Las flechas no reinician ese contador; solo los golpes
   cuerpo a cuerpo.

Extras por jefe:
- **Ignis:** su escudo para todo golpe de frente (flechas incluidas) hasta la fase 3; contraataque inmune; fases
  inmunes.
- **Harbinger:** **inmune a flechas por debajo de la mitad de su vida**; se cura 2/s en combate.
- **Guardián del End:** **inmune a flechas mientras tenga el casco** (hasta la mitad de su vida).
- **Monstruosidad:** la cabeza recibe × 1,5; inmune durante el rugido.

**Alex's Caves:**
- **Tremorzilla:** las flechas hacen 35 %. Golpear sus partes no hace nada desde un mob, solo el cuerpo principal.
  Se regenera en combate: 0,4/s, 3/s bajo la mitad y 10/s bajo el 20 %. Ataque 30, alcance de seguimiento 128.
- **Luxtructosaurio:** flechas al 55 %; tras cada golpe, 10 ticks a × 0,35; **se cura 12/s si no hay ningún jugador a
  150 bloques**. Por eso su vida "nunca bajaba" en la simulación, que no tiene jugadores cerca.

**Qué implica para la coordinación** (hipótesis para la ficha F4, sin medir):
- Contra Cataclysm, más guardias no suben el daño por encima de unos 14/s. La gracia es llegar a ese tope arriesgando
  lo menos posible: pocos golpeadores dentro del radio y el resto fuera.
- Los arqueros tienen que estar **dentro** del `range_cap` del jefe y, contra Ignis, de lado o por detrás.
- Contra el Harbinger, flechas en la primera mitad y cuerpo a cuerpo en la segunda. Contra el Guardián, al revés.
  Es un cambio de roles por fase: justo lo que el motor debe saber hacer.
- Contra Tremorzilla y el Luxtructosaurio, el arco vale un tercio o la mitad. El daño tiene que superar su
  regeneración, sobre todo al final.

## Rondas 46–49: caballería, atracción y reconfirmación con n = 30 (2026-11-11 noche; `tools/torneo-data/t46-48/`)

Norma de David desde hoy: n ≥ 30 por brazo, con las mismas semillas en todos los brazos, para todo valor por defecto.

**F2, caballería (ronda 46, n = 30).** 8 jinetes (4 espadas + 4 arcos), % victorias / % vivos:

| Brazo | 16 Pax | 32 vindicadores |
|---|---|---|
| (a) hoy | 30/10 | 0/0 |
| (b) a pie | 87/28 | 93/37 |
| (c) caballos inmortales | 97/62 | 0/0 |
| (d) solo arqueros montados | 100/66 | 0/0 |
| (e) quietos a 48–56 | 100/47 | 53/12 |
| (f) **alejarse** (pistolero: 48–56; cuerpo a cuerpo a menos de 14 → galopar a 24) | 100/47 | 83/30 |
| (g) solo arqueros montados que se alejan | **100/98** | **100/96** |

Diagnóstico: contra armas de fuego el lastre es el caballo (lo matan; inmortal gana). Contra cuerpo a cuerpo es la
táctica: el jinete arquero se plantaba a 12 bloques y lo rodeaban.

**Ronda 49, la regla "alejarse" contra la de hoy** (n = 30, semillas 3001):

| Enemigo | hoy | alejarse |
|---|---|---|
| 16 Pax | 47/12 | **100/47** |
| 32 Pax | 0/0 | **54/24** |
| 16 Callwell | 93/57 | 100/54 |
| 32 vindicadores | 0/0 | **87/30** |
| 40 zombis | 73/65 | **100/85** |
| 16 esqueletos | 100/100 | 100/100 |

Confirmado y **por defecto** (`riderKite`). Los arqueros montados solos, con la regla, son lo mejor medido contra
ambos (96–98 % vivos). Los jinetes con espada siguen cargando; ahí queda margen.

**F1, atracción (ronda 47, n = 10 por mob, 20 mobs).**
- **Ningún mob cambia de blanco hacia el último que le pegó** (`attrSwitch` 0,4–0,6 con golpes alternos: el valor de
  "se queda con el primero"). Es Minecraft: el objetivo "vengarse" que ya está corriendo no se reinicia con un golpe
  nuevo.
- Al salir del alcance de seguimiento lo suelta en 3–4 ticks. Alcances: esqueleto, araña, bruja y piglin 16;
  vindicador 12; zombi 34; saqueador y devastador 32; Cataclysm 40–50; dragón y Tremorzilla 128.
- Implicaciones:
  - El **"ping-pong" de fuego no funciona** por golpes alternos.
  - El **cebo sí**: quien entra primero se queda con el mob mientras siga vivo y dentro del alcance. El resto dispara
    tranquilo. La pantalla de escudos de la escolta ya ganaba por esto.
  - Contra 12–16 de alcance, retroceder rompe el contacto enseguida. Contra dragones y Tremorzilla (128), nunca.

**Ronda 48, reconfirmación de los valores por defecto de hoy** (n = 30, semillas 2001):
- **Distancia contra pistoleros:** confirmada en llano y en bosque (16 Pax, arqueros 20 → 100 %; 32 Pax, línea 43 → 97 %;
  Callwell en bosque, línea 13 → 100 %). **En la aldea no gana**: los guardias no mueren (100 % vivos contra 44 %)
  pero no rematan a los pistoleros escondidos entre las casas, y la pelea se estanca. La sospecha de Fable era
  cierta: hace falta una regla para terreno cerrado.
- **Fuego sincronizado:** la mejora de victorias de la ronda 43 **no se confirma** (95 esqueletos: 67/31 con, 70/41
  sin). Mismas victorias, menos flechas; algo mejor contra 75 zombis (74 frente a 65 % vivos) e Ignis (44 frente a
  34). Sigue por defecto como ahorro de flechas, no como ventaja de combate.
- **Retirada nueva:** confirmada contra la vieja (línea contra 1 dragón adulto 13 → 95 % vivos; contra 32 vindicadores
  6 → 47). Frente a quedarse a pelear: igual a pie (95 frente a 93; 73 frente a 75) y **peor a caballo** (69 frente
  a 84; 35 frente a 45). Fable tenía razón: hoy es "pelear a más distancia", no una huida. Escapar de verdad queda
  para el laboratorio de retirada real (F5).

## Rondas 50–51: qué mantiene vivo al caballo y los jinetes con espada (2026-11-12; `tools/torneo-data/t50-51/`)

**Ronda 50 (F2b, idea de David), n = 30, con la regla de jinete por defecto.** % de jinetes vivos:

| Caballo | 16 Pax, solo arqueros | 32 Pax, solo arqueros | 16 Pax, mixta | 32 vindicadores, mixta |
|---|---|---|---|---|
| sin armadura | 99 | 65 | 45 | 31 |
| hierro | 98 | 69 | 45 | 30 |
| diamante | 98 | 68 | 48 | 28 |
| "superarmadura" (20 + 8 de dureza) | 100 | 70 | 48 | 26 |
| +50 % de vida | 97 | 75 | 46 | 27 |
| diamante + 50 % de vida | 98 | **77** | 47 | 26 |
| escudo frontal | 98 | 65 | 46 | 30 |
| inmortal (techo) | 98 | **85** | 49 | 26 |

Victorias: 87–100 % en todas las filas.

Lectura:
- **Con la regla de alejarse, el caballo dejó de ser el problema casi siempre.** Solo pesa contra muchos pistoleros
  (32 Pax): ahí el techo es 85 % vivos y diamante con +50 % de vida cierra el 60 % de la diferencia (65 → 77). La
  superarmadura salva caballos (muertes 4,6 → 1,2) pero no tantos jinetes.
- **En la mixta lo que muere son los jinetes con espada**, no los caballos: el caballo inmortal no cambia nada
  (45 → 49; 31 → 26).
- **El escudo frontal no paró casi nada** (0–1,2 bloqueos por pelea): cuando el jinete se aleja, el caballo da la
  espalda a quien dispara. Un escudo trasero o lateral tendría más sentido; o nada.
- Propuesta para el juego: que el **vínculo jinete-caballo** (ya existe, crece con el tiempo montado y hoy solo
  cambia la obediencia) dé **hasta +50 % de vida al caballo**, y que la armadura de diamante tenga sentido. Es una
  mejora real pero chica (+10–12 puntos de vivos solo contra muchos pistoleros); no es la palanca grande.

**Ronda 51 (F2c), jinetes con espada que golpean y salen** (carga, golpe, salen 12 bloques 1,5 s, vuelven), n = 30:
**no sirve**. 32 vindicadores, mixta: 97 → 77 % victorias; 40 zombis, mixta: 88 → 77 % vivos. Ocho espadas montadas
pierden contra todo salvo esqueletos, con y sin la regla. Descartada. La caballería que funciona es la de arqueros.

## Ronda 52 (F5): laboratorio de escape con refugio, primera versión (2026-11-12; `tools/torneo-data/t52-53/`)

Arena de 160, refugio 50 bloques detrás; la orden llega a los 10 s de pelea; n = 30. % victorias / % vivos al final
(2 min):

| Contra | Composición | pelear | retirada que pelea | huida sin pelear |
|---|---|---|---|---|
| 40 zombis | línea / arcos / jinetes | 100/100 · 100/100 · 100/83 | 100/100 · 100/100 · 100/**96** | 0/76 · 0/100 · 100/60 |
| 32 vindicadores | línea / arcos / jinetes | 100/49 · 100/99 · 97/43 | 78/48 · 100/99 · 87/27 | 0/25 · 2/71 · 0/0 |
| 4 devastadores | línea / arcos / jinetes | 100/89 · 100/100 · 100/55 | 100/88 · 100/100 · 100/62 | 66/77 · 73/95 · 73/32 |
| 3 dragones jóvenes | todas | 0/94–96 | 0/94–98 | 0/92–95 |
| 3 dragones adultos | línea / arcos / jinetes | 0/2 · 0/13 · 0/22 | 0/2 · 0/3 · 0/18 | 0/0 · 0/0 · 0/3 |

Lectura:
- **Huir sin pelear es lo peor en todos los casos**; la retirada que pelea iguala a quedarse.
- Contra enemigos de tierra estos grupos ganan de todas formas, así que no miden un escape. Contra 3 dragones
  adultos nadie se salva con ninguna opción.
- **Casi nadie llega al refugio** (10–40 %, en 15–35 s los que llegan). Hay que diagnosticarlo antes de
  sacar conclusiones: posiblemente los guardias responden al que los golpea y se quedan peleando aunque la orden diga
  huir.
- Siguiente versión: enemigos de tierra que no se puedan ganar (80 vindicadores, 8 devastadores) y arreglar el
  movimiento hacia el refugio.

## Ronda 53 (F9): pistoleros entre casas (2026-11-12; `tools/torneo-data/t52-53/`)

Aldea (casas de piedra en dos hileras), n = 30 por brazo (más corridas repetidas por atasco). % victorias / % vivos:

| Contra | Composición | sin regla | regla de distancia | buscar vista (la regla suelta sin línea de visión) |
|---|---|---|---|---|
| 16 Pax | arcos / línea / línea romana | 14/10 · 46/39 · 56/41 | 0/80 · 50/90 · 52/88 | **45/60 · 62/82 · 60/80** |
| 32 Pax | arcos / línea / línea romana | 0/0 · 5/16 · 12/15 | 0/43 · 7/69 · 11/71 | 2/15 · 21/44 · 23/47 |
| 16 Callwell | arcos / línea / línea romana | 0/48 · 16/23 · 11/28 | 0/100 · 0/50 · 0/49 | 0/81 · 7/40 · 2/37 |

Lectura:
- Entre casas ninguna regla actual gana de verdad. La de distancia **salva vidas** (vivos × 2–8) pero casi no gana.
- "Buscar vista" gana más (16 Pax, arcos 0 → 45 %) a cambio de vidas (80 → 60).
- Las peleas duran 70–120 s y muchas se atascan.
- Hace falta una táctica propia de terreno cerrado: escudos delante que paran balas mientras los arcos se acercan
  por cobertura, o tiro alto por encima de las casas. Ficha F9 abierta para Fable.

## Rondas 52 v2 y 54 (F5 v2, F11): huida, supresión, pinza (2026-11-14; `tools/torneo-data/r52v2/`, `r54/`)

- Huida como directiva RETREAT (FALLBACK): sigue sin ganar a pelear (% vivos, arco contra 8 devastadores 100 → 73;
  caballería 0 % contra 32 y 80 vindicadores). Llegan al refugio y se quedan ≤ 5 %. Contra enemigos de tierra no hay
  ventaja en huir.
- Retroceso II no mejora supervivencia donde ya se gana (+0–5 puntos).
- Pinza: la estructura `unit:4` sube vivos de línea contra 32 vindicadores (9,2 → 11,6 de 16); FLANQUEAR no añade nada
  (11,8). Caballería: nada.

## Ronda 52 repetida (F23): la retirada con la orden viva (2026-11-17; `tools/torneo-data/f23/`)

Las rondas 52 v2 y 55 midieron una orden que moría tras un paso (arreglado en F16f). Repetida con las mismas semillas
(n = 30 por brazo, 8 guardias, refugio a 50 bloques):

- **Retirada que pelea**: ya dura toda la pelea, y aun así no salva más que quedarse. Donde se gana, da lo mismo
  (32 vindicadores: línea 50 % vivos con y sin orden); donde el enemigo es mucho, cuesta (arco contra 80 vindicadores
  67 → 49 % vivos; línea contra 8 devastadores 69 → 59 %). Al final hay ≤ 11 % de los guardias en el refugio.
- **Huida sin pelear**: a pie, 38–76 % llega al refugio en unos 20 s, pero no se queda (0–9 % al final; 29 % el mejor
  caso) y mueren 30–52 puntos más que peleando. A caballo no sobrevive nadie (0 %).
- Para el jugador, hoy: contra enemigos de tierra, **no ordenar retirada para salvar gente**; pelear deja igual o más
  vivos. Falta una retaguardia que cubra a los que se van (siguiente paso de O3).

## Ronda 48b (F19): dónde se pierde contra 32 pistoleros Pax en llano (2026-11-16; `tools/torneo-data/t48b/`)

n = 30 por brazo, semillas 5901–5930, 8 guardias contra 32 Pax. Solo medidas; no cambia ninguna regla.
- La ronda 48 se repite: arqueros con la regla de distancia 77 ± 8 % (antes 57 ± 9; juntos 67 ± 6, n = 60); línea
  con regla 97 %; línea con escudo romano 97 % y 6,7 de 8 vivos; sin regla 0 / 33 / 87 %.
- Todas las bajas son por bala. Los impactos perdidos (cancelados 0 %, en ventana de invulnerabilidad 2–3 %) no
  explican nada aquí.
- Arqueros solos: la distancia (39 bloques) baja el daño recibido de 27 a 5,4 de vida por segundo, pero no lo corta,
  y lo paga con la mitad de cadencia (0,73 contra 1,49 tiros por guardia-segundo) y menos puntería (73 contra 91 %;
  la mitad de los fallos son flechas paradas para no dar a un compañero). Las derrotas son por poco: quedan 8 de 32.
- Los escudos son lo que funciona: atraen el 77 % de la atención y paran el 93 % del daño que llega.

## Rondas 61–62 (F21, F22): composición contra jefes, confirmada (2026-11-16; `tools/torneo-data/t61/`, `t62/`)

n = 30 por brazo y lote, dos lotes con semillas distintas (6101–6130 y 6201–6230), sin moral (`off:morale`). No
cambia ninguna regla del juego: es lo que debería proponer el Battle Planner.
- **Tremorzilla, 16 guardias en netherita+: todo escudos (16 espada + escudo) gana 77 ± 5 %** (n = 60; línea 8 + 8:
  18 ± 5 %) y deja 10,0 vivos de 16 en vez de 2,6. El rayo hace la mitad de daño (114 contra 244 por corrida) y mata
  a 3,4 en vez de a 10,1. Cuando gana tarda 94 s (la línea, 70 s).
- **Solo vale con netherita+ (Protección IV y Filo V).** Los mismos 16 escudos con netherita sin encantar o con
  diamante ganan 0 de 30 y quedan igual o peor que la línea netherita+. El escudo para lo mismo en los tres niveles;
  lo que pasa hace 2–3 veces más daño. No está medido cuál de los dos encantamientos lleva el efecto.
- **Ignis, 8 guardias en netherita+: menos cuerpos delante.** 2 escudos + 6 arcos dejan 4,78 vivos de 8 (60 %) y
  8 arcos 4,65 (58 %), frente a 3,13 (39 %) de la línea 4 + 4, con las mismas victorias (98 %, n = 60) y algo más
  rápido (82 y 79 s contra 93). Mueren menos por llamarada (1,1 y 0,7 contra 2,7 por corrida).
- Peor que la línea (F21, sin repetir): 3 escudos por arco contra Ignis; todo espadas sin escudo contra Tremorzilla.
- Aviso: contra Tremorzilla 4–7 corridas de 30 por brazo se cortan con 1–8 guardias vivos y el jefe con casi toda la
  vida tras una pelea larga; cuentan como no victoria. Sustituidas por su reintento, todo escudos da 83 %.

## Ronda 63 (F24): el muro de la arena contra pistoleros (2026-11-17; `tools/torneo-data/f24/`)
8 arqueros contra 32 Pax en llano, n = 30 pareado, semillas 6301–6330. **Candidata, sin confirmar con semillas nuevas.**
- **Sitio para retroceder**: misma separación inicial, arena de 160 en vez de 96: 57 → 100 % victorias (30 de 30),
  1,8 → 6,6 vivos de 8, daño recibido por segundo 6,0 → 1,6 (vida Pax restante −34,9, z −3,7). La distancia media
  solo sube de 39 a 44 bloques (la regla quiere 48–56): los Pax avanzan casi tan rápido como los arqueros retroceden,
  pero esos 5 bloques bastan. Cuesta 26 % más flechas y 14 % más tiempo.
- **Soltar el tiro en vez de retenerlo** (`fire:spread`): +24 impactos por corrida, de los que +22 caen en
  invulnerabilidad; la vida Pax restante no cambia (z −0,1). Indicios en secundarias (menos daño recibido, z −3,0 y
  −2,3; 3–6 s menos), sin confirmar. **No mirar ventanas** (`fire:off`): igual o peor en todo; descartado.

## Lo que **no** funciona (candidatas a quitarse o rehacerse)
- **HOSTIGAR, doctrina HARASS (`hostil`) y AVOID_CASUALTIES (`prudente`)** quedaron entre las peores en casi todas las
  filas del descarte (0–33 % de victorias donde la base ganaba ≈ 50 %).
- **Escudo arriba en grupo contra zombis**: en el duelo es lo mejor (1 contra 3: 97 % frente a 50 %), pero en grupo
  rinde menos que la base (final 33 % frente a 50 %, sin confirmar). Para casi cuatro veces más golpes (79 frente a
  22 por batalla), pero los que le entran con el escudo arriba (por los lados o por detrás) pasan de 17 a 63: rodeado,
  el escudo frontal no basta. Contra esqueletos, que tiran de frente, en cambio gana.
- **El escudo de Guard Villagers tal como viene** apenas aporta: para 2–4 golpes por duelo y recibe 5–15 con el escudo
  bajo; contra esqueletos es peor que el mismo hierro sin escudo.

## Lo que esto pide decidir (no se ha cambiado nada fuera de la simulación)
1. **Tiro a quemarropa por defecto**: bajar la distancia de seguridad de los tiradores (5 → 1 bloque) para todos los
   guardias. Es la ganancia más grande y no tiene coste de fuego amigo, porque las flechas propias ya atraviesan.
2. **Creepers**: para que los tiradores y los escudos los ataquen fuera de la simulación hace falta quitar al creeper
   de la lista negra de Guard Villagers solo para nuestros guardias (un mixin pequeño en `Guard#setTarget`/`canAttack`)
   o cambiar la configuración de Guard Villagers para todos.
3. ~~**Escudo arriba como doctrina**~~: hecho en el juego por guardia (`combat/FieldManual` + `GuardRaiseShieldMixin`) y
   confirmado en la ronda 5 (ver arriba).
4. **Comida**: ¿los guardias de David llevan comida por defecto (mochila de guerra) y en qué cantidad? ¿Rally debería
   mover la comida a la mano izquierda cuando no hay escudo, para que Guard Villagers se aleje a comer?

## Rondas 70–78 (F31–F39): escudo, `kite:big` y `fire:spread` (2026-11-18; `tools/torneo-data/t70/…t78/`)
- Ignis: 8 arcos con `kite:big=14-22` dejan 6,4 de 8 (n=60, 100 % victorias) frente a 4,9; con 18–26 la pelea llega al tope de 240 s.
- Armas de fuego en abierto: `fire:spread` +1,78 ± 0,37 vivos contra 48 Pax (n=60). Aún no es defecto (regresión sin separar de mods).
- Caballería mixta: cambiar 4 espadas por 4 escudos con espada (también grebas) = 7,1 vivos en 23 s frente a 3,4; reserva y flanco empeoran.
- Aldea: espadas sin escudo mueren en ~11 s; 8 escudos vs 32 Pax 83 % / 4,7 frente a 65 % / 3,7; mezclar arcos no ayuda.
- Tremorzilla: en las no victorias los guardias están a 32–45 bloques del jefe; quitar los cráteres no ayuda.

## Rondas 79–88 (F40–F48): escudo contra balas, valores por defecto, tope contra jefes, la puerta (2026-11-19; `docs/equipo/COLA.md`)
- **Contra pistoleros, el cuerpo a cuerpo lleva escudo** (a pie y montado). A caballo, 32 Pax: 4 escudos con espada + 4
  arcos montados = 6,9 ± 0,2 vivos de 8 y 100 % (F40, n=30; con F39 n=60 ≈ 7,0), frente a 3,6 con espadas, en 24 s
  frente a 47. Contra 48 Pax: 100 % / 6,5 en 26 s (8 arcos: 100 % / 6,0 en 57 s). Sin arcos (8 escudos) baja a 83 % / 4,3.
  Ojo: el rol `shield` trae también grebas de hierro; no se ha separado cuál pesa.
- A pie en la aldea, espadas sin escudo mueren en 10–11 s (0 % de victorias, F31, n=30); 8 escudos contra 32 Pax 83 % /
  4,7 frente a 65 % / 3,7 (F38, n=30), pero no se confirmó contra 16 (F42: 78 % / 7,3 frente a 90 % / 6,1, n=30).
- **En abierto a pie, todo arcos**: escudos delante de los arcos contra 48 Pax no mejoran (F41, n=30 por brazo, todas
  las diferencias dentro de ±0,5 vivos).
- **Ya por defecto en el juego** (F48, n=30 por brazo + regresión sin mods con 0 filas rojas): fuego repartido
  (`spreadFire`): 48 Pax 90 % / 4,39 vivos frente a 80 % / 3,20 con el anterior (sincronizado); y **retroceso 14–22
  bloques ante enemigos de ≥ 200 de vida** (`kiteBig`): Ignis 100 % / 6,65 vivos frente a 87 % / 3,97 sin él.
- **Contra jefes, el tope de 8 guardias en el cuerpo a cuerpo es el óptimo medido** (Tremorzilla, 16 guardias).
  Curva de victorias por tope 4-6-8-12-16 = 8-28-69-57-32 % (F47 n=34–40 y F43 n=34–37): más dentro = más muertos por
  el daño de área; menos dentro = el jefe no baja.
- **El techo de la aldea era la puerta cerrada** (F44, n=30): con las puertas abiertas la victoria estricta pasa de
  57–73 % a 97–100 % y la pelea dura ~40 s en vez de ~112 s. La regla "abrir brecha" (`door:breach`, aún solo en la
  simulación) lo recupera casi todo: 16 Pax 65 → 97 % (vivos 70 %), con 8 escudos 67 → 90 %, 32 Pax 60 → 80 % (F46,
  n=30). Falta el 2.º lote y cerrar la puerta al acabar antes de que sea valor por defecto.

## Ronda 105 (F67): techo de la línea mixta en bosque (2026-11-20; `tools/torneo-data/t105/`)

Línea 4 escudos + 4 arcos en bosque (n=30, seed 9800): contra 32 Pax 100 % / 6,33 de 8 vivos; contra 48, 100 % / 5,83;
contra 64, 93 % / 4,30. El techo (≥ 70 % de victorias) está en 64 Pax o más. Proporción: 2+6 (-0,43 ± 0,40) y 6+2
(-0,10 ± 0,40) no mejoran a 4+4 contra 32; 6+2 contra 48 es peor (-1,50 ± 0,44). Receta de bosque: 4 + 4.

## Ronda 108 (F71): `standoff:cover` confirmada en la aldea (2026-11-20; `tools/torneo-data/t108/`)
- 16 Pax en la aldea: arqueros vivos +0,60 de 4 (z 2,6; con F68, n = 60: +0,62, z 3,6), vivos totales +1,27 de 8. 32 Pax: sin empeorar.
- Bosque 48 Pax y llano 32 Pax: vivos totales y victorias sin cambio (+0,33 / −0,20), pelea 3–6 s más corta; arqueros vivos −0,6 y escudos +0,3/+1,0 (la baja se reparte hacia el escudo).

## Ronda 109 (F72): índice de unidades a 800 guardias, 2.º lote (2026-11-20; `tools/torneo-data/f72/`)
- Con `simOnePassUnitXp` + `simUnitIndex`: peor tick de Rally sin GC 17,5 → 10,8 ms (−38 %), p99 11,8 → 7,5 (−36 %), media 2,24 → 1,72; la pelea no cambia. Se repite el efecto de F62.
- No basta para valor por defecto según el criterio escrito: el pico baja ≥ 30 % en 20 de 26 parejas (había un suelo de ~10–12 ms en el brazo con índice). El pico lo pone ahora `STANCE_LOOP` con `LADDER` anidado (~14 ms).

## Ronda 115 (F79): cuánto vale la coordinación sola (2026-11-22; `tools/torneo-data/t115/`)

Rally completo contra Rally "cada uno decide solo" (`off:group`: sin capitán, formación, órdenes de unidad, fuerza,
ventanas de fuego ni blanco compartido), misma cadencia y reglas individuales, 8 guardias, n = 30 parejas.
Contra pistoleros (`t88-pax48`) la capa de grupo **vale +1,6 vivos de 8** (5,2 vs 3,6; z +3,8) y sube la victoria de
87 % a 100 %. Contra la horda cuerpo a cuerpo (`t103-pax32-linea`, arena 160) no separa (6,2 vs 6,8; z −1,3, sin
decidir): las ventanas de fuego recortan un 10 % la cadencia y ahorran impactos en i-frames, y ahí se compensan.

## Ronda 117 (F81): qué pieza de la capa de grupo cuenta (2026-11-22; `tools/torneo-data/t117/`)

Una pieza apagada cada vez, n = 30 parejas, 8 guardias. Contra pistoleros lo que más vale son las **ventanas de fuego**
(sin ellas −1,2 vivos de 8, z −1,9; victoria 93 → 80 %): evitan impactos perdidos en i-frames. El **blanco compartido**
tiende a estorbar (sin él +0,8 vivos, z −1,5, 100 % de victorias); la formación (capitán, MUSTER, ATTACK) no mueve nada.
Ninguna pieza pasa el umbral sola; las tres suman ≈ la capa entera. Con F79 (n = 60) la capa vale **+1,1 vivos** contra
pistoleros (z +2,9) y −0,6 contra la horda (z −1,9, sin decidir). Nada cambia en el juego.

## Ronda 119 (F84): ventanas de fuego confirmadas; contra cuerpo a cuerpo la capa no pesa (2026-11-22; `tools/torneo-data/t119/`)

Contra pistoleros, sumando F81 (n = 60 parejas, 8 guardias): las **ventanas de fuego salvan +1,2 vivos de 8** (z +2,8;
victoria 95 vs 85 %, −33 de daño recibido) porque evitan disparos a rojos en i-frames. El **blanco compartido no
estorba** (−0,3, z −0,7): lo de F81 era ruido. Contra 32 vindicadores (bajas por hacha, no por bala) la capa de grupo
entera y cada pieza son neutras: sin ventanas se doblan los impactos perdidos pero no cambia nada. Nada cambia en el juego.

## Ronda 110 (F73b + F82): la cobertura del arquero no sirve en el juego real (2026-11-22; `tools/torneo-data/f73aldea/`, `f82aldea/`)
- Sin `losRelease` (que es solo de sim) el arquero que recula detrás del escudo **no** se salva: n = 60 pareado, dos
  semillas, arqueros −0,55 de 4 (z −5,1), escudos +0,78, vivos +0,23 (z 1,2) y estricta 82 vs 93 %. `standOffCover`
  vuelve a `false` por defecto; la etiqueta `standoff:cover` queda para pruebas.
- La aldea del juego sin la regla: 93 % estricta, 6,90 vivos de 8, los 4 arqueros vivos en las 60 peleas.

## Ronda 118 (F69): retirarse al ver la masa, no al sangrar (2026-11-22; `tools/torneo-data/t118/`)

- 8 en línea contra 80 vindicadores, casa con puerta a 16 bloques. Ordenar la retirada en cuanto se ven ≥ 4 enemigos
  por guardia a ≤ refugio + 22 bloques salva lo mismo que la orden perfecta (5,29 contra 5,38 de 8 cuando el enemigo
  aparece a 45) y 2,5 guardias más que retirarse al primer daño. Contra 16 (pelea ganable) no salta nunca.
- K = 2 (dos por guardia) salta igual de pronto pero salva menos (−0,83): mejor exigir la masa de 4 a 1.
- Si el enemigo aparece ya a 30, el disparador llega tarde como cualquiera: −1 guardia frente al oráculo.
- Solo simulación; que la escuadra se retire sola lo decide David. n = 24–25 por brazo.

## Ronda 124 (F90): la veteranía de hoy resta (2026-11-22; `tools/torneo-data/t124/`)

- Mismo equipo, moral apagada: rango 5 acaba con 1,2 de 8 vivos donde rango 0 deja 4,7 (pistoleros) y 3,9
  (vindicadores); z −6 a −9. Rango 3 también pierde contra pistoleros (−2,6) y es neutro contra vindicadores.
- Los veteranos aciertan más (65 → 79 %) pero disparan un tercio menos y, a rango 5, se retiran por inferioridad
  numérica una y otra vez (la pelea dura 108 s en vez de 41). Pasa a Fable para leer el código. n = 30.

## Ronda 126 (F92): en espejo, la capa de grupo no decide (2026-11-22; `tools/torneo-data/t126/`)

- 8 v 8 arqueros con el mismo equipo, las cuatro celdas (capa sí/no en cada bando), n = 60 pareadas: el efecto de la
  capa es +0,2 ± 1,3 puntos de vida a los 20 s; sin sesgo de bando. Victorias 47–55 % en todas las celdas.
- La pelea se decide muy pronto: a los 10 s se ha perdido el 90 % de la vida total. Donde la coordinación sí vale es
  contra pistoleros (+1,1 vivos, ronda 81/84), no en el espejo.

## Ronda 129 (F95): en calles y pasillos, la espada a pie (2026-11-22; `tools/torneo-data/t129/`)

- 8 espadas rango 1 contra 12 vindicadores, n = 30 pareadas. En pasillos, montarlas cuesta 1,8 vivos de 8 (z −4,2) y
  pasa de ganar la mitad a no ganar nunca; en la aldea sobreviven igual pero no terminan la pelea. Montadas golpean la
  mitad de veces. Consejo: en espacios pequeños, desmontar a la infantería de espada. Falta saber por qué (Fable).

## Ronda 130 (F96): en inferioridad, la capa de grupo tampoco salva a los arqueros (2026-11-22; `tools/torneo-data/t130/`)

- 8 arqueros rango 1 con capa contra 8, 10 y 12 sin capa, n = 30 pareadas por N: efecto −0,14 ± 0,24 vivos (z −0,6).
  Con 2 arqueros de más el azul ya pierde siempre (0 % en 10 y 12, muere entero en 11–18 s) y causa el mismo daño con o
  sin capa. Consejo: en arco, la superioridad numérica manda; la coordinación de hoy no la compensa. Por qué: Fable.

## Ronda 128 (F94): qué regla de la veteranía resta (2026-11-22; `tools/torneo-data/t128/`)

- Contra vindicadores, toda la pérdida del rango 5 es la retirada por inferioridad (`OUTNUMBERED`): apagada, el r5
  acaba con 3,8 de 8 vivos como el r0 (antes 1,5), en 42 s en vez de 112. n = 30 pareadas, z 8,8.
- Contra pistoleros, la banda que obliga a acercarse (×1,6 de la distancia preferida) explica la mitad: apagada, el r5
  dispara lo mismo que el r0 y gana el 83 % (antes 37 %), pero aún acaba con 2,2 vivos menos que el r0. La otra mitad
  sigue sin causa. Cambiar estas reglas en el juego es decisión de David.

## Ronda 127 (F93): la retirada anticipada, confirmada (2026-11-23; `tools/torneo-data/t127-retirada-conf/`)

- Contra 80 vindicadores, la línea de 8 que se retira a la casa en cuanto el enemigo se acerca (`early-4`) salva
  4,5 de 8, casi como la orden perfecta (5,0) y el doble que esperar al primer daño (2,5). Contra 16 no se dispara
  (6,07 vs 6,10). Dos semillas (F69 y esta). Es regla visible de juego: la decide David.

## Ronda 131 (F97): cuántos guardias aguanta el servidor sin mods (2026-11-23; `tools/torneo-data/t131-tope-*/`)

- 300 v 300 y 350 v 350 cumplen (p99 ≤ 43 ms, < 0,5 % de ticks lentos); 400 v 400 ya no (p99 55). Rally es el 6 %
  del tick en todos: el límite es Minecraft + Guard Villagers, no nuestro código. Sin jugador cerca.

## Ronda 132 (F99): derrotar al enemigo por partes paga (2026-11-23; `tools/torneo-data/t132-por-partes/`)

- 8 guardias contra 16 vindicadores a la vez: 4,4 vivos. Contra 8 y luego 8: 6,5 vivos (z 8,9). La 1.ª tanda muere en
  menos de 15 s, así que separarlas 15, 30 o 60 s da lo mismo. En Minecraft el número pesa: separar al enemigo vale.

## Ronda 133 (F101): la retirada por inferioridad de la veteranía nunca salva (2026-11-23; `tools/torneo-data/t133-outnumbered/`)

- Rango 5 contra 16, 32, 48 y 64 vindicadores, con y sin el paso `OUTNUMBERED`: neutro en 16 y resta en todos los
  demás (−2,5 / −2,1 / −1,0 vivos). Sin el paso, 8 guardias aún ganan el 77 % contra 64. Quitarlo lo decide David.

## Ronda 134 (F102): el paso estrecho no multiplica (2026-11-23; `tools/torneo-data/t134-termopilas/`)

- Con escudos y arcos contra vindicadores, defender el pasillo de `corridors` deja menos vivos que el llano (−0,9 con
  16, −3,2 con 32) y los arcos disparan un 35 % menos. En el llano, 8 ganan siempre contra 32.

## Ronda 137 (F105): separar al enemigo tiene que durar unos 8 s (2026-11-23; `tools/torneo-data/t137/`)

- 8 guardias contra 8 + 8 vindicadores: si la 2.ª tanda llega 4 s después, 5,5 vivos (con 16 a la vez, 4,6); a 8 s,
  6,1; a 12 s, 6,7 (igual que a 15 s o más). A los 4 s la 1.ª tanda sigue viva a medias; a los 8 s ya ha caído. Un
  cebo o un terreno que divida al enemigo tiene que retener a la 2.ª tanda al menos 8 s; 12 s da toda la ganancia.

## Ronda 136 (F104): caballos de velocidad desigual explican un tercio de la flojera de los jinetes con espada (2026-11-23; `tools/torneo-data/t136/`)

- 8 jinetes con espada contra el bestiario: con todos los caballos a la misma velocidad, los impactos por guardia-segundo
  suben de 0,42 a 0,46 en llano (a pie, 0,56) y de 0,26 a 0,30 en pasillos (a pie, 0,42). Pelean algo más cerca, pero
  no más juntos, y siguen 1,5-2 bloques más lejos que a pie. Igualar caballos no basta; queda probar el pánico del
  caballo herido y el ancho del caballo.

## Ronda 61 (F21, leída el 2026-11-23): composición contra jefes sin moral (2026-11-16; `tools/torneo-data/t61/`)

- Repite la ronda 32 sin moral (n = 30 pareadas, netherita+). Tremorzilla (16 guardias): 16 escudos ganan el 90 % y le
  dejan 18 de vida (línea 8 + 8: 23 %, 128); 12 escudos + 4 arcos, 67 %; 16 espadas, 3 %. Los arcos son blanco del
  rayo (231 → 118 de daño de rayo con todo escudos). Ignis (8 guardias): 2 escudos + 6 arcos o 8 arcos dejan 4,8 / 4,5
  vivos frente a 3,0 de la línea 4 + 4; 6 escudos + 2 arcos, 1,1 y 67 % de victorias. Con 8 arcos Ignis no se cura.
- Medido antes de `kiteBig` (F48): con la regla actual las cifras de Ignis son más altas; el orden de composiciones es
  el dato (para el planificador).

## `kiteBig` fuera de Ignis (F110, 2026-11-23, n=30 pareadas)

- Netherite Monstrosity (8 arcos netherite+): recular 14-22 bloques deja 7,27 de 8 vivos frente a 6,03 sin la regla
  (z 5,2), mitad de daño recibido; ambos ganan siempre, con la regla tarda ~4 s más.
- Tremorzilla: la regla no se activa (`act:kiteBig` 0). Ender Guardian: las flechas no le hacen daño; con la regla
  quedan 0,9 vivos menos (z −1,9, sin confirmar).
- Ender Guardian, 2.º lote (F114, t143, n = 30 + 30): la pérdida de vivos no se repite (+0,17; combinado n = 60
  −0,37, z −1,0): `kiteBig` no estorba, solo reduce el daño recibido (−68, z −4,4). Con 4 escudos + 4 arcos netherite+
  se gana siempre (7,4 vivos) con o sin la regla. Tremorzilla no es `Enemy` (es un `TamableAnimal`): por eso no recula.

## La altura no paga (F115-F116, t144/t146, n = 30 pareadas)

- Con MANTENER_LINEA en una meseta de +4 (`hillwide`, el 75 % del azul se queda arriba) contra 16 vindicadores:
  −0,33 vivos de 8 frente al llano (z −0,9): el cuerpo a cuerpo no gana nada por estar arriba.
- Contra 48 pillagers se gana 8/8 en ambos, pero desde arriba se recibe más daño (+16, z 5,3), se tarda 11 s más y la
  precisión de los arcos cae de 96 % a 57 %. No mandes arqueros a una colina esperando ventaja.

## Munición escasa desde la altura (F120, t150, n = 30 pareadas)

- Con 3 objetos de flecha por arquero (12 tiros) en la meseta contra 48 pillagers, callar el arco alto sin línea
  (`fire:noHighAbove`) saca +3,8 impactos de las mismas 48 flechas (z 3,4) y deja +0,37 guardias vivos de 8 (z 3,0).
  Los pillagers mueren igual en todos los brazos (los escudos rematan): sin confirmar que gane peleas más duras.
- F121 (t151, 96 y 144 pillagers, 3 objetos por arquero): los escudos siguen rematando (pillagers vivos en 1/30).
  `fire:noHighAbove` vuelve a sacar +4–5 impactos de las mismas flechas (z 5,6 / 3,7) sin más vivos. La munición
  escasa no es el contexto donde el arco alto decide.

## Por partes contra tiradores (F122, t152, n = 30 pareadas)

- 8 (4 escudos + 4 arcos) contra 32 pillagers en dos tandas de 16: ganan 8/8 en todos los brazos, pero separar las
  tandas baja el daño recibido de 49 a 31 (8 s), 26 (15 s) y 25 (30 s), z −9 a −13. Satura en ~15 s: es cuando la
  1.ª tanda ya está muerta. Falta la cifra en vivos (lote con 48).
- Con 48 y 64 pillagers (F125, t155) siguen 8/8 vivos; el daño recibido baja 86 → 54 (48, 15 s) y 114 → 77 (64,
  15 s), z ≈ −8 a −10; con 8 s ya se logra ~84 % de esa ganancia. Cuesta 4-9 s más de pelea. Cifra en vivos: no medible aquí.

## Coste del tick a 400 v 400: la IA de mob es ≈ 60 % (F127, t157, n = 24 pareadas)

- Sin mods, 400 v 400 cuesta 29,2 ms/tick en régimen; saltar `Mob#serverAiStep` 1 de cada 2 / 4 ticks (solo sim)
  lo baja a 20,1 / 16,3 ms y el p99 de 50,6 a 37,0 / 30,5: la IA de mob es ≈ 60 % del tick; Rally ≈ 6 %.
- Frenar la IA cambia la pelea (−30 a −40 % de bajas con 1 de 4). Frenarla solo lejos de un observador detrás de un
  bando no ahorra tick y da la victoria al bando cercano (12/13): un LOD por distancia tiene que ser simétrico entre
  bandos que se pelean. Nada cambia en el juego.

## Cebo a pie que reparte los golpes (F128 + F130, t158/t160, n = 60 pareadas, 2 semillas)

- 8 (4 escudos + 4 arcos a pie) contra 16 vindicadores: dar a 2 de los arqueros su propia unidad con HOSTIGAR desde
  el segundo 0 deja +1,23 guardias vivos de 8 (z ≈ 6,1 en dos lotes), el 59 % de lo que da recibirlos en dos tandas.
- No separa al enemigo (lo arrastrado vuelve en ~2 s): reparte sus blancos. Los rojos pasan menos tiempo encima de los
  escudos (48 → 38 rojo-segundos) y los escudos sobreviven (0,6 → 1,9). Partir en unidades sin la orden no da nada
  (`pie-sin` = base). Montar el cebo paga menos (+0,70). No es valor por defecto.
- Dosis (F131 + F133, t161/t163, n = 60 pareadas, 2 semillas): **un arquero hostigando basta**. 1 cebo da +1,28
  vivos de 8 (z 6,0); 4 cebos dan lo mismo (+0,03 en F133) y 2 cebos también (+0,87 en n = 60; el bajón de F131 era la
  semilla: con dos unidades de 1 sale igual que con una de 2). Con 1 cebo además se gana antes (15 s frente a 16-17 s).
- Alcance (F135, t165, n = 30 pareadas, 3.ª semilla): el cebo de 1 vale contra 16 vindicadores (+1,50 vivos, z 6,6)
  pero **se apaga** contra 24 (−0,07) y resta contra 32 (−0,40, z −2,1): arrastra más rojos, pero sobran para el grueso
  y la pelea se alarga (33 → 89 s). Úsalo a 2:1, no a 3-4:1.
- Tamaño contra 32 (F150, t178, n = 30 pareadas, 4.ª semilla): **más cebos no lo arreglan**. 1, 2 y 4 arqueros
  hostigando restan −0,40 / −0,77 / −0,20 vivos de 8 (z −3,0 / −3,1 / −2,0). Con 4 el cebo arrastra a casi todo el
  enemigo (31,7 de 32), pero los escudos mueren igual y la pelea dura 90 s en vez de 33. A 4:1 no hay reparto que valga.

## Concentrar el fuego de arco no paga, ni con cupo (F126, t156, n = 30 pareadas)

- Contra 48 pillagers con pistola, el foco de rango 3 cuesta 2 guardias de 8 (réplica de F106). Con un cupo de
  3 tiradores por blanco se pierde la mitad menos de daño en invulnerabilidad (550 → 277). Aun así deja 1 vivo menos
  que no concentrar (z −2,6), con menos disparos.
- A rango 1 (8 contra 8), sembrar el foco en el blanco más herido hace perder: −27 puntos de vida sin cupo y −16 con
  cupo 3. Dispara la mitad.
- Lo que se sabe: con arco, cada uno a su blanco. No es valor por defecto; lo que cuesta el cambio de blanco queda
  para Fable.

## Retirarse por fuerza vista, no por cabezas (F129, t159, n = 30 pareadas, 1 semilla)

- 8 guardias de línea: la orden de retirada salta cuando la fuerza roja vista (Σ vida × daño de ataque) dividida por los
  guardias vivos al primer avistamiento llega a 1500. Contra 48 vindicadores salta al segundo y deja 4,4 vivos de 8 en vez
  de 2,1; contra 80 deja 4,6.
- No salta en las peleas que se ganan: 32 vindicadores (80 % de victorias) y 64 pillagers (100 %, 7,5 vivos). Contar
  cabezas (5 por guardia) sí huye de los pillagers y pierde esa pelea (7 % de victorias).
- Fuerza medida por guardia: 32 vindicadores ≈ 1050, 48 ≈ 1640, 80 ≈ 2680 (72 vistos), 64 pillagers ≈ 880.
  No es valor por defecto: falta la decisión de David.
- 2.ª semilla (F136, t166, seed 14600, n = 30): lo mismo. 0 % de saltos contra 32 vindicadores y 64 pillagers; contra 48
  salta 30/30 y deja 4,6 vivos en vez de 2,7 (z 5,1); contra 80, 5,1. Umbral 1340 no mejora: se queda 1500.
- El precio: contra 48 vindicadores, esperar gana 42 % (25/60 en las dos semillas) y retirarse nunca gana; se cambia
  esa victoria posible por ~2 guardias más vivos.

## A 4:1 la línea de escudos cae en los primeros 5 segundos (F151, t179, n = 30 pareadas)

- 4 escudos + 4 arcos contra 16 o 32 vindicadores: los escudos mueren a los ~5-6 s del contacto, tanto contra 16 como
  contra 32 (a 32 eso es el 15 % de la pelea). Todos a menos de 8 bloques del que los mata. Ningún arquero muere.
- Los 4 arcos ganan solos los ~27 s restantes. La línea no "aguanta el desgaste": se hunde pronto. Hay margen para
  una regla que la salve (relevo o cerrar sobre los arqueros); está por diseñar.

## Contra 32 Pax en la aldea, el reparto intercambia vivos por victoria (F152, t180, n = 30 pareadas, 1 semilla)

- Más escudos (6+2) ganan más (60 % frente a 40 %) y antes, pero sobreviven menos (3,97 de 8). Más arcos (2+6) dejan
  6,13 vivos y casi nunca ganan (7 %): los Pax se quedan dentro de las casas hasta el final.
- Casi todas las bajas son de cuerpo a cuerpo a menos de 8 bloques; los arqueros apenas mueren.
- El scutum (4+4) es el único reparto que mejora las dos cosas (60 %, 5,17 vivos), sin confirmar todavía.
- Consejo provisional: contra muchos Pax en casas, no basta con cambiar quién va; hace falta una forma de entrar.

## Contra 32 Pax en la aldea, 4 scutum + 4 arcos (F156 + F152, t183/t180, n = 60 pareadas, 2 semillas)

- Con el mismo reparto (4 cuerpo a cuerpo + 4 arcos), cambiar el escudo por el scutum gana más y pierde menos:
  victoria estricta 67 % frente a 38 % (+28 puntos, z 3,3), 5,35 vivos de 8 frente a 4,75 (+0,60, z 2,7), 26 s antes.
- La mejora está en los de cuerpo a cuerpo (sobreviven 1,37 de 4 frente a 0,78); los arqueros quedan igual.
- Consejo: contra muchos Pax dentro de casas, lleva scutum en la mitad que entra.

## A 400 contra 320 la pelea se para sola hacia el minuto (F153, t181, n = 20 pareadas)

- Quitando el corte por falta de daño y dejando 240 s, la pelea solo añade ~6 bajas de 720 en 130 s más; ningún bando
  llega a 0. Los bandos quedan a ~44 bloques de media: el problema es volver a buscar blanco, no la regla del corte.

## Guardias contra guardias: la retirada al 30 % es parte de la derrota (F159, t186, n = 30 pareadas, 1 semilla)

- 8 con Rally contra 8 GV nativos en cuerpo a cuerpo: sin la retirada individual por vida baja, el azul quita +20 puntos
  de vida roja (66 → 86 %) y golpea un 27 % más por guardia-segundo, pero gana solo el 23 % (antes 3 %). Contra 12
  sigue perdiendo siempre. Dato de causa, sin cambio en el juego: retirarse sin comida ni refugio cuesta la pelea.

## Guardias contra guardias: sin la retirada, la capa de grupo no cambia el duelo (F162, t189, n = 30 pareadas, 1 semilla)

- 8 Rally rango 1 contra 8 GV nativos, espada de hierro, `off:lowRetreat` en todos: el control gana 27 % y quita el
  87,6 % de la vida roja. Sin blanco compartido: 87,4 % (z −0,07). Sin toda la capa de grupo: 85,7 % (z −0,56).
- Lectura: en una refriega cuerpo a cuerpo pareja, el foco y la formación de Rally no suman ni restan; la derrota
  está en el primer contacto, no en la coordinación. Dato, nada por defecto.

## A escala, no pisar el camino que ya va al blanco abarata mucho (F158, t185, 400 v 400, 1 semilla; candidato)

- Con `perf:closerYield`, el peldaño `REPOSITION_CLOSER` cede en ~95 % de sus llamadas y su coste cae −97 %; Rally p99
  en arcos 5,34 → 3,08 ms. Vivos −9,5 de 200 (z −1,44, no significativo), pero los arcos ganan menos a tiempo (25 → 6 %).
  Pendiente de 2.º lote antes de cualquier valor por defecto.

## Emboscada contra una carga cuerpo a cuerpo: no paga ni con el punto de espera bien puesto (F168, t195, n = 30 pareadas, 1 semilla)

- 12 guardias (6 + 6) contra 24 vindicadores. Con U2 a 20 bloques en el flanco, escondida (descubierta 0/36) y saliendo
  al ver U1 al enemigo: +0,32 vivos frente a mantener la línea (z 0,40). Esperar con disparo "contacto 4 s" es peor:
  los rojos encuentran a U2 sola en el 78 % y se pierden −2,97 vivos (z −3,7).
- Lectura: Minecraft no tiene daño de flanco; dividir 12 en dos frente a una carga no gana nada. Si se embosca, que
  sea saliendo pronto, no esperando el choque. Dato, nada por defecto.

## Ceder el camino en `REPOSITION_CLOSER`: confirmado con la pelea viva (F166, t194, n = 30 pareadas, 2.º lote)

- 400 arcos por bando con `reorder:30` (sin ejércitos congelados): el peldaño cuesta −96 %, Rally p99 4,69 → 2,83 ms,
  vivos 53,7 → 63,1 de 200 (z +0,82), victoria 43 → 50 %. La caída de victorias del 1.er lote (F158) no se repite.
- Regresión en verde (F176, commit ae01ff78: 0 filas rojas, 0 sin datos): **valor por defecto** desde 2026-11-25;
  la etiqueta de simulación `off:closerYield` lo apaga.

## AVANZAR a 100 guardias: avanza igual o más que a 8 (F178, t204, n = 20 pareadas, 1 semilla; solo telemetría)

- Orden AVANZAR, 8 o 100 guardias (mitad escudo, mitad arco) contra 8 vindicadores a 100 bloques: a los 10 s la
  cumplen todos; avance medio 5,3 bloques con 8 y 7,4 con 100; rezagados (menos de media mediana) 7 % y 16 %; nadie
  retrocede de más (3 % los dos). A 100 la línea se estira: los arcos van delante (8,8) y la infantería detrás (6,0).
- Sin dato a 20 s: el rojo carga en vez de esperar (`redwait` no actúa aquí) y la pelea acaba antes de los 20 s.
- A los 20 s, con el rojo quieto de verdad (F179, t205, n = 20 pareadas, misma semilla): la línea de 100 **aguanta**.
  Avance 13,6 bloques con 100 y 11,2 con 8; rezagados 3 % y 6 %: los rezagados de infantería de los 10 s (16 %) se
  recuperan. Los arcos siguen delante (15,1 frente a 12,2): la línea es más honda, no se rompe.
- A los 90 s, sin arcos y con el rojo quieto (F184, t210, n = 20 pareadas, misma semilla): la orden **no caduca**. Sigue
  viva en 20/20 con 8 y con 100 guardias, ninguna terminación en toda la pelea, y la línea avanza al mismo paso de 60 a
  90 s que de 30 a 60 (~0,8 bloques/s).

## Reparto de fuego cuerpo a cuerpo: la mitad del daño se pierde (F186, t212, n = 30 pareadas, 1 semilla; solo medida)

- 8 espadas contra 8 guardias rivales: por cada 100 de daño que entra, se tiran otros ~51 en vano: ~12 de exceso en el
  golpe que mata y ~40 en golpes que caen mientras el blanco aún es invulnerable (unos 10 golpes por pelea).
- La capa de grupo no junta más guardias en el mismo blanco (el más apuntado se lleva ~55 % con o sin capa): por eso
  el blanco compartido no cambió el duelo en F162. Con arcos el desperdicio es ~11 %, casi todo exceso (sin repetir aún).

- F187 (n = 30 pareadas): esos golpes perdidos **siempre** los da otro guardia que se amontona en el mismo blanco,
  nunca el mismo que golpeó antes (su espada no recarga tan rápido). Lo que falta es repartir los golpes en el grupo,
  no frenar a cada guardia. Con arcos (y bestiario, como F96) solo se pierde ~9 %, casi todo en el golpe que mata.

## Golpes escalonados: no golpear a un blanco invulnerable gana el duelo (F193, t217, n = 30 pareadas, 1 semilla; solo sim)

- Si el guardia retiene la espada mientras el blanco está en su ventana de invulnerabilidad (sin cambiar de blanco ni
  moverse), los golpes perdidos pasan de ~10 a 0 y 8 contra 8 guardias sin Rally pasa de 27 % (Rally solo) / 43 % (capa)
  a **70 %** de victorias; vida roja quitada 84 → 96 %. Con superioridad (8 contra 4) gana 2 s antes con más vida.
- 2.º lote con otra semilla (F196, seed 18800): **confirmado**, 13 % → 80 %; unido (n = 60) 75 % de victorias y vida
  roja quitada +11,3 pp sobre la capa (z 6,6). Falta la decisión de David (cambia el ritmo de golpes que se ve). Apagado
  fuera de sim.
- A escala (F197, t220, n = 30 pareadas): con 16 y 32 por bando la capa sola gana el 20-30 % y con la pieza el **100 %**,
  con 12-19 guardias más vivos y 1,5-4,7 s antes; los golpes en ventana por guardia crecen con el tamaño (1,3 → 1,7), y
  el coste del tick no cambia (p99 del servidor −15 % / +0,5 %).
- Contra Rally (F198, F202): en duelo igualado 8 contra 8 no aporta (cada uno pega a uno, no hay golpes perdidos); con
  superioridad (12 y 16 contra 8) sí: los golpes en ventana pasan de 15-23 a 0, el azul acaba con +8,5 / +4,7 pp de
  vida, 1,35 / 0,8 s antes y menos bajas (1,3 → 0,2 muertos a 12). La pieza paga siempre que haya amontonamiento.
- Con superioridad, 2.º lote con otra semilla (F203, seed 20600): **confirmado**; unido (n = 60) +8,4 / +4,7 pp de
  vida azul a 12 / 16 contra 8 (z 14 / 11) y ~1 s antes.

## Rendimiento: Alex's Caves y los objetos del suelo (F201, 2026-11-28)

- A 100 contra 100, Alex's Caves sube el tick del servidor de 3,6 a 47 ms (+43,8 ms pareado). El 95 % de ese exceso es
  `MagnetUtil.tickMagnetism` de AC llamado en cada tick de cada **objeto tirado en el suelo** (`ItemEntity`), no los
  guardias ni Rally (Rally ≈ 0,3–0,5 ms con o sin AC). Si caen menos objetos, debería bajar: lo mide F204.

## Rendimiento: desfasar la primera andanada no baja el p99 (F199, t222, n = 30 pareadas, 1 semilla; solo sim)

- Repartir el primer disparo de 400 arqueros en un segundo parte a la mitad las flechas del peor tick (54 → 28), pero el
  p99 de Rally baja solo un 5 % (no significativo) y el 1 % peor sigue en los primeros 10 s: es el arranque en frío, no
  la andanada. Además los arqueros tiran un 28 % menos de flechas y ganan menos (63 → 20 %). No se usa.
- Sin los primeros 10 s, a 400 arcos el p99 de Rally ya está en 2,9 ms (23 de 30 ≤ 3) y el peor tick en 9,8 ms.

## Rally contra Guard Villagers sin Rally, sin sesgo de lado (F205, t227, n = 30 pareadas, 1 semilla; solo sim)

- Con los dos bandos GV sin Rally la arena es pareja (azul 53 %). Rally + golpes escalonados (`melee:sync`) gana el
  80 % de los 8 contra 8 cuerpo a cuerpo tanto en azul como en rojo, y deja +13,1 pp de vida neta (z 6,5); el lado no
  cambia nada (sesgo +1,1 pp, z 0,3). La cifra de F196 (75 %, +11 pp) era real.

## Golpes escalonados a escala: Rally contra Rally individual (F211, t233, n = 30 pareadas, 1 semilla; solo sim)

- A 8 y 16 por bando `melee:sync` no pinta en duelo de iguales (cada uno pega a uno). A 32 y 64 por bando las líneas se
  rompen solas en melés de 3-4 contra uno (`tgtMax` 2,9 / 3,5) y la pieza paga: +12,7 pp de vida neta a 32 (z 11) y
  +19,7 pp a 64 (z 21), gana el 100 % y unos 3-5 s antes. A la escala del juego, la cifra de iguales es "sí pinta".
- Aviso: el espejo no salió parejo en esta arena (azul 100 % a 32, 77 % a 64); la cifra vale como diferencia pareada.

## Golpes escalonados a escala, en los dos lados (F213, t235, n = 30 pareadas, 1 semilla; solo sim)

- Con Rally completo + `melee:sync` en el azul o en el rojo contra Rally individual, 32 v 32 y 64 v 64 cuerpo a cuerpo,
  el bando con la pieza gana el 100 % en los dos lados y deja unos +24 pp de vida neta limpia de lado (z 39 / 75).
- La arena favorece al azul, pero no se suma con la pieza: en el rojo la pieza gana más sobre el espejo (+35 / +30 pp)
  que en el azul (+14 / +19). La cifra de F211 era prudente, no inflada. El porqué queda para Fable.

## Golpes escalonados a escala con arcos (F221, t243, n = 30 pareadas, 1 semilla; solo sim)

- Mismo duelo que F213 pero con la mitad de cada bando con arco: la capa completa sigue ganando, pero menos. A 32 por
  bando +14 pp de vida neta y 93-100 % de victorias; a 64, solo +5 pp y 65-67 %. Sin sesgo de lado.
- Casi todas las bajas son por flecha. La cifra de "Rally contra Rally individual" depende de la composición y el
  tamaño; el porqué de la caída a 64 queda para Fable.

## Capa de grupo con arcos puros (F223, t245, n = 30 pareadas, 1 semilla; solo sim)

- Mismo duelo que F213/F221 con todos arqueros en los dos bandos: la capa completa gana el 100 % a 32 y a 64 por
  bando, +18 / +16 pp de vida neta. Sin sesgo de lado. Cuerpo a cuerpo +24, arcos +16-18, mixto +14 / +5: cada parte
  pinta sola y la mezcla es la que se diluye a 64 (el porqué, para Fable).

## Golpes escalonados: coste a 400 (F214, t236, n = 30 pareadas, 1 semilla; solo sim)

- `melee:sync` en 200 v 200 cuerpo a cuerpo no cuesta tick medible: Rally media +0,06 ms (z 1,6), p99 igual, servidor
  +0,5 ms que desaparece al comparar peleas de la misma duración. La pieza acorta la pelea (−21 s) y deja más vivos.

## Golpes escalonados contra un jefe (F216, t238, n = 30 pareadas, 1 semilla; solo sim)

- 16 guardias de netherita con escudo contra Tremorzilla: con `melee:sync` ningún golpe cae en i-frames (200 → 0), el
  jefe se cura menos y muere antes (58 s frente a 141); victorias 67 → 97 %, +4 vivos. No estorba contra jefes.
- En el control, 5 empates se atascaron (`stuck`); con sus repeticiones la ventaja en vida del jefe es menor (z −1,6), pero vivos y
  tiempo siguen claros.
- Confirmado con otra semilla (F218, t240, seed 23600, n = 30): vida del jefe 13,2 → 0 % (z −3,2), victorias 73 → 100 %,
  +3,4 vivos, 131 → 55 s. Dos lotes, mismo resultado; el control vuelve a atascarse en 6 empates.

## Golpes escalonados en toda la suite de regresión (F207 + F222; solo sim)

- Con `melee:sync` puesta en las 36 filas de `tools/regresion.py` (8 semillas), ninguna fila empeora más que el ruido:
  0 ✗ de 68 con la seed 21800 (F207, t229) y otra vez con la seed 24400 (F222, t244). La pieza actúa en todas las
  filas con cuerpo a cuerpo y no estorba en arcos, olas, moral, escolta, testudo ni hordas vanilla.
- Única fila que baja en los dos lotes sin pasar el umbral: escolta con escudos contra esqueletos (vip 30 → 12 / 25 %).

## Golpes escalonados contra Ignis y Monstrosity, y montados (F224 + F219, n = 30 pareadas, 1 semilla; solo sim)

- Contra Ignis (16 escudos, netherita+), `melee:sync` deja al jefe con 18 % de vida en vez de 43 % (z −2,85) y gana
  el 60 % en vez del 20 %: Ignis se cura la mitad porque los golpes ya no caen en i-frames.
- 2.º lote contra Ignis (F229, otra semilla): 8 % de vida al jefe en vez de 51 % (z −5,95), gana el 83 % en vez del
  13 %. Confirmado en dos lotes.
- Contra Netherite Monstrosity los dos ganan siempre; con `sync` en 60 s en vez de 82 s. Con solo 8 guardias, igual: 100 % y 60 s en vez de 88 s (F229).
- Con jinetes de espada no cambia los impactos por guardia-segundo ni los vivos, pero el rojo acaba con menos vida.
  Montado no estorba.

## Escala: 800 guardias cumplen (F220, n = 15 pareadas; solo sim)

- 700 y 800 en total (mitad y mitad, mixto, pelea viva 3 min): servidor p99 29 / 33 ms, ≈ 0,02 % de ticks > 50 ms;
  Rally propio p99 4,5 / 5,2 ms. El límite medido ya no está en 800.

## Mixto a 64: la capa de grupo pinta poco, con o sin golpes escalonados (F230, t252, n = 60 pareadas, 1 semilla; solo sim)

- Duelo mixto 64 v 64: quitar la capa de grupo al rojo da al azul +2,6 pp de vida neta (z 2,7, n = 120 juntando las
  dos mitades) y +7-15 pp de victorias. Con `melee:sync` +3,5 pp, sin él +1,7: la diferencia cabe en el ruido.
- La cifra del mixto a 64 es +2,6 pp, no +5 ([[F221]]) ni 0 ([[F226]]): la mezcla se diluye a 64, pero no desaparece.

## Rally contra Guard Villagers sin Rally a escala, sin sesgo (F231, t253, n = 30 pareadas, 1 semilla; solo sim)

- Cuerpo a cuerpo, mismo equipo, con lados cambiados y espejo GV contra GV (50 % azul en los dos tamaños): Rally +
  `melee:sync` gana 100 % a 32 v 32 y a 64 v 64 en los dos lados, frente al 80 % de 8 v 8 ([[F205]]).
- Vida neta (Rally − GV): +13,1 pp a 8, +23,8 a 32, +23,5 a 64: la ventaja crece con la escala y se estabiliza.
  El bando Rally acaba con ≈ 55 % de sus guardias vivos y pelea ≈ 1/3 menos de tiempo. Sin sesgo de lado (|S| < 1 EE).
- Solo simulación; `melee:sync` sigue siendo etiqueta de sim (pasarlo al juego lo decide David).

## Golpes escalonados por defecto en el juego (F232, t254 + regresión, n = 30 pareadas ×3, 1 semilla; sim)

- Desde F232 el guardia propio espera hasta medio segundo en vez de golpear a un blanco en i-frames, sin etiqueta
  (`[combat] meleeSync` = true; `off:meleeSync` lo apaga en sim). Sin etiqueta rinde igual que con `melee:sync`
  (vida neta +12,6 contra +13,3 pp, z 0,15) y muy por encima de apagado (−9,7 pp, z 5,9; victorias 83 contra 30 %).
- La regresión completa sigue en verde con la clave puesta. Falta la confirmación en el juego de David.

## Salida de cuatro contra saqueadores (F233, t255, n = 30 pareadas ×4, 1 semilla; sim)

- 2 escudos + 2 arcos de hierro contra 8 saqueadores de vainilla: pelear gana el 100 % en 14 s sin bajas. Retirarse
  a un refugio a 40 bloques no salva a nadie más (ya nadie muere), tarda 120 s y recibe el doble de daño.
- Con RETIRARSE, en ninguna corrida vuelven los 4: llega la mitad y vuelven a salir de la casa. Con o sin capa de
  grupo da igual. Una línea base del momento jugable, no una regla todavía.

## Cuántos escudos pide Tremorzilla con golpes escalonados (F238, t259, n = 30 pareadas ×3, 1 semilla; solo sim)

- Netherita+, espada + escudo, golpes escalonados por defecto (`[combat] meleeSync`): 8 escudos ganan 67 % (jefe
  queda con 13,5 % de vida), **12 ganan 93 %** (3,6 %), 16 ganan 97 % (2,0 %). 12 y 16 no se distinguen en victorias;
  16 deja más vivos (12,5 frente a 9,8).
- Regla práctica: contra Tremorzilla lleva **12 escudos** en netherita+; con 8 pierdes uno de cada tres.
- Afinado (F240, t261, n = 30 pareadas, misma semilla): **10 escudos ganan 90 %** (jefe 3,6 %, 6,7 vivos, 68 s);
  12 ganan 30/30 (8,9 vivos, 58 s). Mínimo: 10; sin sustos: 12.
- Confirmado (F258, 2.ª semilla 27800, n = 30 pareadas): 10 ganan 90 % otra vez (jefe 2,4 %, 6,7 vivos, 68 s); 12 ganan
  30/30 (9,2 vivos, 57 s). Con las dos semillas (n = 60): **10 escudos ganan 90 %, jefe 3,0 %**; 12 no pierde nunca.

## Cuánto tarda una orden en plena pelea (F235, t256-responde-r4, n = 20 por celda, 1 semilla; solo sim)

- Con la pelea ya trabada, RETIRARSE es la orden que antes se cumple: a 64 y 100 guardias el 90 % está en marcha
  hacia el refugio en 4-5 s. AVANZAR tarda 6-8 s. MANTENER LÍNEA deja a la mitad fuera de su puesto 10 s después, y
  FLANQUEAR casi no se ve cumplida en 10 s. Con 16, un solo rezagado basta para que ninguna llegue al 90 %.
- Exploración (n = 20), una semilla; la meta de 3 s no se cumple todavía con ninguna orden.

## Arsenal: armas de otros mods en manos de guardias (F244, t265-arma, n = 8, 1 semilla; solo sim, exploración)

| arma | ¿la empuña? | ¿golpea? | efecto especial | nota |
|---|---|---|---|---|
| `iceandfire:dragonsteel_fire_sword` | sí (8/8) | sí | no medible | mata de un golpe a zombis; 8 guardias ganan 100 % a 16 zombis en 7 s (hierro: 25 %) |
| `iceandfire:dragonsteel_ice_sword` | sí (8/8) | sí | no medible | igual que la de fuego |

Para medir si prende / congela hacen falta blancos que sobrevivan al golpe (pendiente).

## Capa de grupo a 8 contra 8 vindicadores en llano (F247 + F250, t268 + t270, n = 90 pareadas, 2 semillas; solo sim)

- 8 guardias (4 escudos + 4 arcos) contra 8 vindicadores: con la capa de grupo la pelea dura ~0,8 s menos (−11 %,
  z −6,5 unido; pasa en los dos lotes). Vivos +0,40 ± 0,13 de 8 unido (z 3,0), pero en el 2.º lote solo z 2,05: la
  ventaja en bajas es probable, no confirmada. Ambos brazos ganan el 100 %.

## Ignis: solo arcos, nada de escudos (F243, t264, n = 30 pareadas ×3, 1 semilla; solo sim)

- 8 arqueros en netherita+ contra Ignis siguen igual con los valores de hoy: 100 % victoria, 6,77 de 8 vivos (O6).
- Cambiar 4 arcos por 4 escudos cuesta 2,7 guardias (4,07 de 8, z −10,6): los escudos mueren casi todos por el
  golpe de llamas. `meleeSync` mata a Ignis 19 s antes (z −4,3) pero no salva vivos (z 1,8).
- Cuántos hacen falta (F307, t332, n = 30 por fila, 1 semilla): 6 arqueros bastan (97–100 % victoria, 74 % vivos,
  4,45 de 6); 4 aún ganan el 93 % pero pierden el 42 % de la tropa (2,33 de 4). Con 8: 84 % vivos, 16 s antes que 4.

## Escala: cuántos guardias aguanta el servidor sin mods (F236, t257, n = 15 pareadas ×3, 1 semilla; solo sim)

- 900 guardias (450 v 450) cumplen: servidor p99 43,7 ms, 0,32 % de ticks > 50. 1000 queda en el borde: p99 49,6 de
  media, pero solo 9 de 15 peleas cumplen. Cada 100 guardias más cuestan ≈ 6-7 ms de p99 del servidor; Rally solo
  ≈ 0,8 ms de eso.
- 2.º lote (F255, t275, n = 30, otra semilla): 900 cumple en 28 de 30 (p99 43,6), 1000 en 18 de 30 (p99 48,8). Con
  los dos lotes (n = 45): **900 confirmado** (42/45); 1000 sigue en el borde (27/45).

## Shield Grid contra arqueros: con pocos arcos decide la pelea (F254, t274, n = 30 pareadas ×2, 1 semilla; solo sim)

- Un escudo `shieldgrid:diamond` montado tras 2 o 4 arcos (hierro, rango 1) contra 24 esqueletos a 40 bloques.
- 2 arcos: sin escudo pierden 29 de 30 peleas (vida 0,4 %); con escudo ganan 30/30 con 83 % de vida. 4 arcos: ganan
  siempre, pero la vida final pasa de 62 % a 99,9 %. Las flechas rojas que hieren bajan 84 % y 99,6 %.
- En peleas de ~25 s el escudo no se agota (durabilidad ≥ 388/500, energía intacta). No tapa las flechas propias.
- Creepers: en 8 peleas ninguno llegó a explotar; no hay dato sobre explosiones dentro de la caja.

## Shield Grid contra Pax con pistola: estorba (F256, t276, n = 30 pareadas, 1 semilla; solo sim)

- Mismo escudo tras 4 arcos contra 16 Pax (`scguns:pax`) a 40 bloques. Sin escudo ganan 63 % con 24,5 % de vida; con
  escudo ganan 3 % con 1,4 %. Las balas no se paran (su daño sube un tercio) y los aciertos propios caen a la mitad
  (62 → 32 %), cosa que contra esqueletos no pasó. Contra 8 Pax, igual signo: vida 92 → 40 %.
- Regla: **no montar Shield Grid si el enemigo tiene armas de Scorched Guns.**

## Shield Grid contra blazes y creepers: no para nada (F259, t277, n = 30 pareadas ×2, 1 semilla; solo sim)

- Mismo escudo tras 4 arcos contra 8 blazes a 30 bloques, y tras 4 guardias cuerpo a cuerpo contra 8 creepers.
- Blazes: las bolas de fuego aciertan igual (vida final 54 % sin escudo, 52 % con él). No baja la puntería propia.
- Creepers: las explosiones hieren igual (vida 72 % en los dos brazos). El escudo apenas pierde durabilidad.
- Regla: **Shield Grid solo sirve contra flechas** (F254); contra fuego, explosiones o balas no aporta.

## Rally contra Guard Villagers sin Rally, con arcos: gana igual o más (F260, t278, n = 30 pareadas, 1 semilla; solo sim)

Mixto (mitad espadas, mitad arcos), 8 y 32 por bando, los dos bandos disparan y el Rally juega en los dos lados. El Rally
gana el 100 % en los dos tamaños, termina con ~80 % de su vida y deja al rival a 0 en ~14 s (GV contra GV: 35–42 s,
43 / 60 % azul). Sin sesgo de lado (S < 1 EE). Con arcos el margen es mayor que en cuerpo a cuerpo (F205: 80 % a 8).
Pendiente de 2.º lote para que la cifra quede.

## Frenar la IA solo lejos del observador decide la pelea y no ahorra (F264, t284, n = 20 pareadas, 1 semilla; solo sim)

A 1000 (500 por bando), frenar la IA de todos los mobs a 1 de cada 2 ticks baja el p99 del servidor 14 ms sin cambiar
quién gana, pero la pelea va a la mitad de ritmo. Frenar solo a los que están a más de 48 bloques del observador
(que está detrás del azul) toca casi solo al rojo: el azul lo barre (E 0,69 frente a 0,49, rojo vivo 1 de 500) y el
p99 no baja (+0,3 ms). A 96 bloques casi nadie queda fuera y no cambia nada. Un LOD de juego por distancia al jugador
no sirve así; queda probar el freno por estado (sin blanco / lejos de enemigo), igual para los dos bandos.

## La orden tarda por las colas, y el flanqueo se quedaba sin puesto (F265, t285, n = 20 pareadas, 1 semilla; solo sim)

Entre la orden del jugador y el primer paso hay tres esperas de diseño; la grande es la del líder (0–2 s según su
calidad). Quitándolas, AVANZAR con 100 guardias pasa de 7,5 a 2,7 s y RETIRARSE de 4,6 a 3,5 s, pero se pierden más
guardias al avanzar (llegan antes) y el tick más caro dobla su coste: no es un cambio por defecto. FLANQUEAR fallaba
por otra cosa: cada vez que el enemigo se movía la cola mandaba al guardia al final y nunca recibía puesto. Conservando
su turno, nadie se queda sin puesto, y a 100 por bando se gana el 95 % en vez del 50 %. Falta un 2.º lote para fijarlo.

## Frenar la IA de los mobs "ociosos" tampoco sale gratis (F267, t287, n = 30 pareadas, 1 semilla; solo sim)

A 1000 (500 por bando), frenar solo a los mobs sin blanco cerca (a menos de 8 o 16 bloques) y sin daño reciente baja
el p99 del servidor 9–14 ms y no favorece a ningún bando. Pero esa regla atrapa a unos dos tercios de los ticks de IA,
también a los que están disparando: se disparan un 34–43 % menos flechas y la pelea va a medio ritmo, como al frenar a
todos. Con el freno de IA, ahorrar tiempo de servidor a 1000 cuesta ritmo de pelea; no hay versión limpia medida.

## Las armas de Ice and Fire solo funcionan en un guardia si Rally llama a su efecto (F270, t290, n = 8 pareadas, 1 semilla; solo sim)

- Un mob que pega (`Mob#doHurtTarget`) no llama a `Item#hurtEnemy`; solo el jugador lo hace. Ahí viven los efectos del
  dragonacero, así que un guardia con espada de fuego o de hielo pega como con una espada normal muy fuerte.
- Con la etiqueta de sim `arsenal:hurtEnemy` (Rally llama a `hurtEnemy` tras cada golpe que deja vivo al blanco): el
  fuego prende en el 100 % de los golpes; con el hielo, el daño que recibe el escuadrón baja de 61 a 25 y sobrevive
  1,25 guardias más de 8. En el juego sigue apagado: decide David.
- Confirmado con 2.ª semilla y contador arreglado (F271, t292, n = 30 pareadas): con la etiqueta cada blanco queda
  helado o quemado desde el primer golpe vivo (4/4 en 30/30 corridas; 0 sin ella). Daño recibido: hielo 57 → 25
  (+1,2 vivos de 8), fuego 59 → 43 (+0,7). El hielo es el que más pesa.
- Probado más allá (F276, t298, n = 30 pareadas, 1 semilla): la espada de plata contra no muertos (`dread_thrall`)
  mata 1,3 s antes con la etiqueta (9,4 → 8,2 s). El dragonacero de rayo contra ravagers va **peor** con ella: tarda
  1,2 s más, recibe 9 puntos más de daño y pierde 0,6 guardias de 8. Si se enciende en el juego, sin el rayo.
- Cataclysm y Alex's Caves (F280, t305, n = 30 pareadas, 1 semilla, contra 4 ravagers): con la etiqueta las dos
  forjas de Cataclysm (empuje) matan 0,8 s antes, reciben ~25 puntos menos de daño y salvan 1,2-1,3 guardias de 8; el
  garrote primitivo (aturdir) pasa de perder el 80 % a ganar siempre con 7,7 vivos de 8. La daga desolada pierde igual
  con o sin ella (blanco demasiado duro para medirla).
- La capa de grupo (blanco compartido + esperar los i-frames) sigue mandando con estas armas (F281, t306, n = 30
  pareadas, 1 semilla): con la forja contra 4 ravagers, sin grupo se pierde casi siempre (0-27 %) y con grupo se gana
  97-100 %; con el empuje vale todavía más (+1,1 vivos de 8). Con el garrote aturdidor contra 8 ravagers el grupo
  suma +0,8 vivos (no significativo). No hace falta cambiar la doctrina según el arma.
- Corrección (F282, t307, n = 30 pareadas, 1 semilla, contra 3 ravagers para que sin grupo no se pierda todo): el grupo
  vale lo mismo con o sin el empuje de la forja (+1,5 frente a +2,0 vivos de 8; diferencia no significativa). Lo de
  "vale más con el empuje" de F281 era efecto del suelo. Grupo y forja suman cada uno por su lado.

## En la retirada ordenada, el que se salió del camino vuelve a su puesto (F269, t289, n = 30 pareadas, 2.ª semilla; en el juego)

- Sin esto, en una salida de cuatro hacia un refugio, los guardias salían del refugio por su propio camino (no por un
  golpe) y nadie los devolvía: solo un 28–38 % estaba dentro al final.
- Ahora (clave `[command] retreatRepath` = true), el guardia sin blanco que quedó a más de 2 bloques de su puesto vuelve
  a caminar hacia él: dentro 77–82 %; contra vindicadores sobreviven 3,27 de 4 frente a 1,93, con un tercio del daño.
  Confirmado con dos semillas (F266, F269) y la regresión en verde. Se apaga con la clave.

## Al re-dar una orden de formación, el que ya esperaba puesto no pierde su turno (F268, t288, n = 30 pareadas, 2.ª semilla; en el juego)

- Sin esto, cada nueva orden mandaba al final de la cola al guardia que ya esperaba puesto y le reiniciaba la espera:
  al FLANQUEAR, un tercio de los guardias seguía sin puesto a los 10 s y se perdían 1 de cada 4 (64) o casi la mitad
  (100) de las peleas.
- Ahora (clave `[command] slotKeepTurn` = true) conserva turno y espera; solo cambia el destino: 0 % sin puesto,
  victoria 100 % (64) y 93 % (100), 6 pp más de guardias vivos, sin coste de tick. Confirmado con dos semillas
  (F265, F268) y la regresión en verde. Se apaga con la clave.

## El arquero que recibe una orden de moverse no se para a apuntar hasta llegar (F274, F275, F277; n = 30 pareadas, 2 semillas; en el juego)

- Antes, la meta de tiro del arco pisaba la ruta de la orden: con 100 guardias, AVANZAR tardaba 5,3 s en tener al
  90 % en su puesto y RETIRARSE 4,2 s.
- Ahora (clave `[combat] bowWalk` = true) el arquero con un puesto nuevo a más de 2 bloques (dado hace ≤ 10 s) sigue
  andando: AVANZAR −0,70 s, RETIRARSE −0,39 s, sin perder guardias vivos ni flechas. Regresión en verde (F277). Se
  apaga con la clave.
- También con menos guardias (F278, n = 30 pareadas): AVANZAR con 64, de 6,3 a 5,0 s; con 16, de 11,2 a 8,6 s (no
  empeora). Con 16 el 10 % más lento sigue tardando ~15 s: ahí el retraso no viene del arco.
- Entre casas (F284, aldea del juego, 8 contra 32 Pax, n = 30 pareadas): la regla actúa pero no cambia ni la
  victoria ni los guardias vivos (40 frente a 43 % y 50 frente a 57 %, todo dentro del ruido). No estorba en la aldea.

## Cuánto tarda hoy una orden en cumplirse (F279; n = 30 pareadas por fila; en el juego)

- Con los tres arreglos de hoy juntos (`[combat] bowWalk`, `[command] slotKeepTurn`, `[command] retreatRepath`), el
  90 % de los guardias llega a su puesto en (media, con 16 / 64 / 100 guardias): AVANZAR 6,6 / 5,0 / 4,6 s,
  RETIRARSE 6,8 / 4,3 / 3,9 s, FLANQUEAR 15,3 / 19,6 / 21,2 s. Sin ellos: AVANZAR 14,7 / 8,1 / 7,5 s, RETIRARSE
  6,5 / 5,8 / 4,5 s, FLANQUEAR 24,9 / 26,5 / 27,2 s. Ninguna fila pierde guardias.
- El 10 % de peleas más lentas con 100: AVANZAR 5,5 s, RETIRARSE 4,5 s, FLANQUEAR 27 s (meta: 3 s; aún no).
- FLANQUEAR con 100 contra la horda gana 90 % de las veces (antes 53 %).
- Con 16 lo que tarda es el camino de los arqueros, no el arco ni el cuerpo a cuerpo.

## A 8 contra 12 vindicadores, la capa de grupo salva escudos (F283 + F285, n = 90 pareadas, 2 semillas; solo sim)

- 8 guardias (4 escudos + 4 arcos) contra 12 vindicadores en llano ganan siempre, con o sin capa de grupo. Con ella
  quedan **+0,62 guardias vivos de 8** (z 5,1), la pelea dura ~2 s menos y gastan ~30 % menos flechas.
- Los arcos viven siempre en los dos casos: lo que salva la capa son los escudos (de 0,3 a 0,9 vivos por pelea).
- Contra 16 vindicadores mueren todos los escudos igual (F283): ahí solo acorta la pelea.
- Contra un rojo mixto (8 vindicadores + 4 saqueadores, F286, n = 30) la capa de grupo solo acorta la pelea ~1 s y
  gasta ~25 % menos flechas; los guardias vivos no cambian (+0,23, ruido). Los arcos siguen viviendo siempre.

## En la huida, no responder al tirador lejano lleva a los cuatro al refugio (F266 + F287 + F290, n = 150 pareadas, 3 semillas; solo sim)

- Salida de cuatro guardias contra 8 saqueadores, refugio a 40 bloques, con el re-encaminado por defecto: vuelven los
  4 al refugio en el 36 % de las corridas. Con `retreat:deaf` (no se vuelven contra quien les pega si está a más de
  3 bloques) llegan en el 59 % (+22,7 pp, z 3,9), con la mitad de daño recibido y los mismos vivos.
- Coste: el azul deja de contestar y quedan ~1,4 saqueadores más vivos; casi nunca gana la escaramuza.
- Contra vindicadores no actúa (están a ≤ 3 bloques). Sigue siendo etiqueta solo-sim: ponerla en el juego lo decide David.

## En la aldea con pistoleros, la capa de grupo paga con espadas (F291 + F294, n = 60 pareadas, 2 semillas; solo sim)

- 8 guardias (4 espadas + 4 arcos) contra 32 Pax armados entre casas: con capa de grupo ganan sin dejar Pax vivo el
  **45 %** de las veces; sin ella, el 23 % (+22 puntos, 2,5 EE, justo en el umbral). Las peleas duran ~21 s menos.
- La ganancia está en las espadas que sobreviven (1,0 frente a 0,55 de 4); los arcos viven igual con o sin grupo.
- Con escudos (4 escudos + 4 arcos) la capa de grupo no cambia nada medible (+7 puntos, ruido).
- La aldea del juego ya juega con grupo: esto confirma que no hay que quitarlo, no cambia ninguna regla.

## Montados, los golpes escalonados salvan jinetes (F296, n = 30 pareadas por tamaño; solo sim)

- 8 jinetes con espada contra 8 vindicadores en pasillos: con golpes escalonados (defecto desde F232) terminan con
  **2,7** jinetes vivos de 8; sin ellos, 1,0 (+1,7, 4 EE). Ganan el 47 % frente al 23 %.
- Contra 6 vindicadores pasa lo mismo: 4,6 frente a 2,6 vivos y peleas 22 s más cortas.
- Ningún golpe cae en la invulnerabilidad del enemigo con sync (8-11 por pelea sin él). No cambia ninguna regla: el
  defecto ya está puesto; esto confirma que vale también a caballo.

## La caballería mixta sigue en meta con los defectos de hoy (F298, n = 30 pareadas por tamaño; solo sim)

- 4 jinetes con escudo + 4 arqueros montados contra 32 saqueadores con armas: ganan **siempre** y terminan con 7 de 8
  vivos (88 %); contra 48, 6,7 de 8 (84 %). Igual o algo mejor que en noviembre (F40: 87 % y 81 %).
- Los arqueros montados no mueren nunca (120 de 120 peleas); todas las bajas son jinetes con escudo.
- Los golpes escalonados no cambian nada aquí (diferencias de ruido): sirven en el choque de espadas, no estorban
  contra pistoleros. No cambia ninguna regla.

## Ir montado vale casi el doble de supervivientes contra muchos pistoleros (F301, n = 30 pareadas por tamaño; solo sim)

- 4 jinetes con escudo + 4 arqueros montados contra 64 saqueadores armados: ganan **siempre** con 6,8 de 8 vivos; contra
  80, siempre y con 6,4. Todavía no hemos encontrado dónde se rompe (lo siguiente es 112).
- El mismo equipo a pie: 3,9 vivos a 64 (pierde el 7 %) y 2,8 a 80 (pierde el 17 %). Montar salva ~3 guardias más de 8
  (8-10 EE) y acaba la pelea 14-23 s antes.
- Montados, los arqueros no mueren nunca; las bajas son escudos. A pie, contra 80, no queda ningún escudo vivo.

## Cuánto vale la coordinación en guardias (F302, F305, n = 30 pareadas; solo sim, espejo llano hierro)

- 32 guardias coordinados (capitán, formación, fuego repartido) empatan con **36 espadachines** sueltos (comprobado sin
  interpolar) y con **~38 arqueros** sueltos: la coordinación vale ~4 guardias de espada o ~6 de arco por cada 32.
- Con arco la ventaja a igualdad es menor (+17 pp de vida frente a +24 con espada) pero se pierde más despacio al
  crecer el enemigo. A 40 individuales el coordinado pierde casi siempre en los dos casos.
- La cifra de arco se repitió con otras 30 semillas (F331): ~37,5 sueltos por 32 (1,17×); con 60 semillas, 37,6.
- El valor no crece con el tamaño: 64 coordinados empatan con ~74 sueltos (1,16×, F306), casi lo mismo que a 32.
  En cambio **8 contra 8 la coordinación no da ventaja** (gana 55 %, vida igual): con tan pocos apenas hay golpes
  perdidos que repartir mejor.

## Dónde se rompe la caballería mixta y cuánto vale Rally contra guardias sin Rally (F304, F308, F309, n = 30 pareadas; solo sim)

- 4 jinetes con escudo + 4 arqueros montados contra 112 saqueadores armados: ganan **siempre** con 4,7 de 8 vivos.
  Contra 144 aún ganan el 97 %, pero solo quedan 3,2 de 8 y ya caen también arqueros: **el límite práctico es ~112**.
  A pie el mismo equipo pierde la mitad a 112 y casi siempre a 144; montar salva ~3-3,5 guardias de 8.
- 32 guardias con Rally empatan con **~37 guardias de Guard Villagers sin Rally** (cuerpo a cuerpo, hierro, llano):
  Rally vale ≈ 1,15×. Contra 40 GV ya pierde casi siempre.
- A escuadra de 8 (F369): 8 con Rally ganan el 87 % contra 8 GV, pero contra 10 GV pierden el 97 %; empatan con
  **~8,8 GV** (≈ 1,10×). A 8 la ventaja vale menos de un guardia: no lleves 8 contra 10.
- Con la composición mixta (mitad arcos, mitad espadas) la coordinación vale ~36 sueltos por 32 (1,12×): lo mismo que
  con espadas. Todas las medidas a 32 caen entre 1,12× y 1,17×.

## Retirarse con 100 no está roto: era la forma de llegar (F311, n = 30 pareadas por tamaño; solo sim)

- Con la orden RETIRARSE la unidad forma una columna de marcha **centrada en el refugio**: con 100 guardias mide ~47
  bloques, así que un tercio queda lejos del refugio aunque obedezca. Por eso "solo llegaban" el 69 %.
- Con la forma compacta (bloque apretado, solo en simulación) llegan el **98 %** con 100, igual que con 8, y antes
  (~1,7 s menos). Nadie desobedecía.
- Pero llegar no es quedarse: con el bloque, casi 3 de cada 4 vuelven a salir del refugio con la orden aún puesta, más
  que con la columna. Y un refugio sin puerta no salva a nadie si el enemigo es igual de numeroso (casi todos mueren
  con las dos formas). No cambia ninguna regla; qué forma debe tomar una retirada grande al llegar es una decisión
  pendiente.
- Segundo lote con otra semilla (F323): se repite (llegan el 98 % con 100 frente al 68 %, ~1,7 guardias más vivos). Y
  en la retirada pequeña a la casa con puerta (8 contra 80 vindicadores) la forma compacta no cuesta nada: los mismos
  vivos (5,5 de 8) y los mismos dentro. Sigue sin cambiar ninguna regla: es candidata, lo decide David.

## Quedarse en el refugio: no es que se giren contra quien les pega (F316, n = 30 pareadas; solo sim)

- Con la retirada "sorda" (no devuelven golpes durante la retirada, solo en simulación) casi nadie sale ya del refugio
  por girarse contra un enemigo, pero salen igual: la mayoría de las salidas vienen de la propia orden de retirada, que
  los vuelve a mover. A 100 contra 100 no salva a nadie y los rojos acaban con ~7 más vivos (−23 % de daño hecho).
  No cambia ninguna regla.

## Mantener firme: volver al puesto sí, quitar el paso atrás del arquero no (F310, n = 30 pareadas; solo sim)

- Con la vuelta al puesto bajo MANTENER (solo en simulación), los arqueros acaban en su sitio (a ~1 bloque, antes a
  ~14), ganan todas las peleas contra 4 vindicadores por guardia (antes 50–83 % con empates por tiempo) y ~30 s antes.
  Pero vuelven tarde: durante la pelea pasan la mayor parte del tiempo fuera de su puesto.
- Si además se les prohíbe el paso atrás ante el cuerpo a cuerpo, llegan al puesto en 5–6 s… y mueren todos. El paso
  atrás es lo que los saca del puesto y lo que los mantiene vivos. No cambia ninguna regla.
- Segundo lote con otra semilla (F314): se repite que ganan siempre y ~25–30 s antes; el aumento de vivos a 100
  guardias no se repite con claridad (+2 pp, dentro del ruido). Es una ventaja de tiempo, no de bajas; activarlo en el
  juego lo decide David.

## Aldea contra 32 pistoleros: con 10 basta para casi todo, lo que falta es sacarlos de las casas (F312, n = 30 por tamaño; solo sim)

- Mitad escudo, mitad arco, en la aldea del juego contra 32 Pax con armas: con 8 guardias se gana limpio ~la mitad de
  las veces; con 10, el **83 %**; con 12, también el 83 %, pero con más vivos (82 % contra 73 %) y ~13 s antes.
- Lo que no se gana no es por falta de tropa: al acabar el tiempo los Pax que quedan están **dentro de las casas** y los
  guardias fuera, sin verlos. Más guardias no lo arreglan; hace falta entrar o cercar las puertas. No cambia ninguna regla.

## Arcos montados contra cuerpo a cuerpo: lo que cuesta es ir montado, no el kiteo (F317, n = 30 pareadas; solo sim)

- Contra 32 / 48 vindicadores, 4 arcos montados viven menos que a pie (3,6 / 2,0 frente a 3,9 / 3,0 de 4). Dejar los
  escudos a pie no lo arregla. Quitar el kiteo de los jinetes (`rider:off`) es mucho peor: dejan de tirar y caen todos
  en 10–15 s. El kiteo de jinetes (regla del juego desde la ronda 49) se queda; contra cuerpo a cuerpo, arcos a pie.

## Ir a romper puertas lejanas no saca a los pistoleros de las casas y cuesta guardias (F315 + F318, n = 60 pareadas; solo sim)

- Mandar al guardia a la puerta cerrada junto a un Pax hasta a 48 bloques (`door:far`) no gana más aldeas: el +30 pp
  del primer lote a 8 guardias no se repite con otra semilla (unión +10 pp, ruido).
- Sí cuesta: el que cruza la calle hacia la puerta recibe las balas. A 8 guardias contra 32 Pax quedan vivos un tercio
  en vez de seis de cada diez; en la aldea del juego (16 Pax) se gana igual pero con menos vivos (69 % contra 87 %).
- Los que no terminan siguen a ~50 bloques del último Pax: el problema es a quién buscan, no la puerta. No cambia
  ninguna regla.

## Escudos a caballo y arcos a pie: la mezcla que vale contra todo (F319, n = 30 pareadas; solo sim)

- 4 escudos montados + 4 arcos a pie igualan a la mejor composición en los dos casos: contra 32 / 48 vindicadores viven
  como todo a pie (4,0 / 3,2 de 8) y contra 48 Pax como todo montado (6,6 frente a 6,9). Todo montado pierde contra
  vindicadores (1,8 de 8 a 48) y todo a pie pierde contra Pax (4,2 de 8).
- Contra Pax lo que salva es que los escudos vayan montados (viven 2,6 de 4 frente a 0,5 a pie); los arcos viven igual.
  Composición = elección del jugador; no cambia ninguna regla.
- Repite con otra semilla y aguanta el techo (F321, seed 35100): contra 112 / 144 Pax viven 4,2 / 2,8 de 8 frente a
  4,6 / 3,2 todo montado (87 % de victorias a 144 en los dos), y contra 48 vindicadores 3,2 frente a 3,5 a pie. Iguala
  en todo, con un coste pequeño (~0,4 vivos) que no llega a medirse; no supera a la mejor de cada caso.

## MANTENER firme: volver al puesto gana antes y salva gente (F310 + F322, n = 60 pareadas; solo sim)

- Con `hold:firm` los guardias bajo MANTENER vuelven al puesto en vez de perseguir. Arcos con escudos contra 4 veces su
  número de vindicadores: ganan siempre (la base empata por tiempo 10–50 %), unos 33 s antes, acaban a 1–5 bloques del
  puesto (base 12–14) y con más vivos: +2,5 pp a 16, **+6,5 pp a 100** (4,7 EE). Dos semillas, mismo signo.
- No es obediencia inmediata: llegan al puesto a los 35–50 s (mediana), no a los 10 s. En 100 contra 200 la orden se
  cumple más (37 % en su sitio a los 10 s). Coste: +0,23 ms/tick a 100. No está activado en el juego (decide David).

## Netherite Monstrosity: 3 escudos netherita+ bastan (F330, n = 30 pareadas por tamaño; solo sim)

- Con espada de netherita + escudo y el golpe escalonado del juego (`melee:sync`), 3 / 4 / 6 / 8 guardias ganan el
  100 % y vuelven todos (6 escudos: 5,9 de 6). Lo único que compra cada escudo más es tiempo: 91 / 75 / 67 / 61 s.
- Con 3 aún no se ha visto el límite. Comparado con Tremorzilla (10 escudos) e Ignis (6 arcos), Monstrosity es el jefe
  más barato. Composición = elección del jugador; no cambia ninguna regla.
- Suelo (F332, n = 30): con 2 escudos se gana el 90 % (0,88 de los guardias vuelven); con 1 se pierde siempre (el jefe
  queda a 1/3). **2 es el mínimo, 3 para no perder a nadie.**

## Ender Guardian: 2 escudos netherita+ bastan (F337, n = 30 pareadas por tamaño; solo sim)

- Las flechas no le hacen daño (F110); la espada de netherita sí. 2 / 3 / 4 / 6 escudos con `melee:sync` ganan el
  94 / 97 / 100 / 100 % en 67–74 s; vuelven 0,76 / 0,86 / 0,90 / 0,92 de los guardias. Más escudos compran
  supervivencia, no velocidad.
- Con 1 escudo no basta (F342: 27 %, el jefe queda al 22 %). 2 repetidos ganan el 80 % (juntando F337+F342, 87 %):
  2 es el suelo práctico; para ≥ 90 % fiable, lleva 3.

## Harbinger: 2 escudos netherita+ bastan (F348, n = 30 pareadas por tamaño; solo sim)

- Con espada de netherita + escudo y `melee:sync`, 2 / 3 / 4 / 6 escudos ganan el 94 / 100 / 94 / 86 % en 84 / 70 /
  71 / 69 s y vuelven casi todos (1 baja en todo el lote, por wither). El jefe acaba a ≤ 1 % de media salvo con 6.
- Las no-victorias son peleas cortadas tras ≈ 44 s sin golpes, con los guardias pegados al jefe y el escudo alzado
  mientras se cura; con más escudos pasa más (6: 5 de 35). Causa sin diagnosticar. Lleva 2–3, no más.
- **Suelo = 2** (F349, otra semilla, n = 30): 1 escudo gana solo el 60 % (jefe al 10 % de media; muere por el láser o
  se queda sin golpear); 2 vuelven a ganar el 100 % sin bajas. Unido con F348, 2 escudos: 97 % (59/61).

## Coordinación cuerpo a cuerpo = 4 guardias a 32 (F336, n = 30 pareadas; solo sim)

- 32 guardias con Rally completo empatan con 36 que solo pelean cada uno por su cuenta (Ē(36) = −0,4 ± 1,0 pp; a 34
  ganan, a 38 pierden). Factor 1,125×, el mismo que con arcos (1,17×) dentro de un guardia.

## Ronda 349 (F325): el tope sin mods sube a 400 por bando (2026-12-02; `tools/torneo-data/t349/`)

- Con los defectos de hoy, 400 v 400 sin mods cumple en 20/20 (p99 43,7 ms, 0,29 % de ticks lentos); 450 v 450 ya no
  (p99 52,1, 6/20). Rally sigue en ≈ 6 % del tick. Sin jugador cerca; peleas cortadas por `stuck` a ≈ 110 s.

## Ronda 358 (F334): con el freno de IA el tope sin mods llega a 500 por bando (2026-12-03; `tools/torneo-data/t358/`)

- `lod:ai:2:0` (todos los mobs piensan 1 de cada 2 ticks) baja el p99 del servidor ≈ 12 ms: 450 v 450 31,8 ms, 500 v 500
  35,3 ms, 20/20 cumplen. Sin freno, 450 v 450 cumplió 19/20 en este runner (p99 43,8). Solo sim, sin jugador cerca.
- Coste: las flechas caen a la mitad y el espejo se aparta de 0,5 con freno (a 500, E 0,473): no es neutro a gran escala.

## Ronda 362 (F338): el goal de armas de Rally no corría; con él, el culatazo salva (2026-12-03; `tools/torneo-data/t362/`)

- Scorched Guns pone su `GunAttackGoal` crudo (prioridad 1) a cada guardia con arma; el de Rally (prioridad 2) nunca
  arranca: 0 ticks propios en base. Quitando el crudo (`gun:own`, solo sim) corre y cobra ~26 rondas por pelea, pero
  sin cambio medible (vivos −0,33, z −0,5; daño por bala igual).
- Con el goal propio el culatazo por fin actúa: 8 pistoleros contra 16 vindicadores pasan de 2,10 a 5,23 vivos y de
  47 a 97 % de victorias (n = 30 pareadas, z 4,85). Llevarlo al juego lo decide David.

## Ronda 368 (F344): el culatazo funciona sin el goal propio de Rally (2026-12-03; `tools/torneo-data/f344/`)

- El culatazo como goal aparte, sin banderas, junto al goal de disparo crudo de Scorched Guns: 8 pistoleros contra 16
  vindicadores pasan de 2,83 a 4,47 vivos (z 2,8) y del 57 al 87 % de victorias; casi igual que montado sobre
  `gun:own` (4,87, diferencia no medible).
- A distancia no cuesta: contra 8 Pax pistoleros 7,10 → 6,90 vivos (z −0,4); no hay culatazos porque nadie llega cerca.
- Tercera semilla a favor (F338, F339, F344). Sigue solo-sim; activarlo en el juego lo decide David.

## Ronda 370 (F347): el culatazo se confirma con otra semilla (2026-12-03; `tools/torneo-data/t370/`)

- Misma prueba que la ronda 368 con semilla 37900: contra 16 vindicadores 2,40 → 4,43 vivos de 8 y 63 → 87 % de
  victorias. Juntando las dos semillas (n = 60 pareadas): +1,83 vivos (z 4,4), +27 pp de victorias.
- A distancia contra 8 Pax pistoleros no hay culatazos, pero las dos semillas dan un pequeño coste: −0,55 vivos
  (z −1,7, dentro de la regla), victoria 100 → 92 % (z −2,3), −8,6 de daño (z −2,8). Causa sin medir.
- Sigue solo-sim; activarlo en el juego lo decide David.

## Ronda 369 (F345): el goal de armas de Rally no dispara peor a distancia (2026-12-03; `tools/torneo-data/t369/`)

- 8 pistoleros contra 8 Pax pistoleros, crudo de Scorched Guns frente a `gun:own` (n = 30 pareadas): mismo daño
  (186 / 188), misma distancia de tiro (17 bloques), algo más de aciertos por disparo (61 → 66 %) y de vivos
  (6,53 → 7,53), ninguno a 2,5 EE. Con 16 Pax (suelo) tampoco hay diferencia: el −44 de F339 fue ruido.
- Quitar el goal crudo en el juego sigue siendo decisión de David; a distancia no cuesta.

## Ronda 364 (F340): con el freno de IA, 600 por bando cumple el tiempo pero el freno sesga (2026-12-03; `tools/torneo-data/t364/`)

- Sin mods ni jugador: `lod:ai:2:0` deja 600 v 600 en p99 47,5 ms (19/20 cumplen); sin freno 600 v 600 da p99 71 y 45 %
  de ticks > 50 (0/20). 550 con freno: p99 45,1, 17/20.
- Pero el freno cambia quién gana: con él el azul cae más que el rojo (E 0,474 frente a 0,498 sin freno, z −3,0), y el
  sesgo crece con la escala. No sirve aún como palanca; queda para un diagnóstico que lea el código.

## Ronda 373 (F350): coordinación en mixto = 2–4 guardias a 32 (2026-12-03; `tools/torneo-data/t373/`)

- 32 con Rally completo contra 34 / 36 / 38 con solo lo individual, mitad arcos y mitad espada, los dos lados
  (n = 30 pareadas): empate a 34 (+1,8 pp, 1,5 EE) y a 36 (−0,3 pp); a 38 pierde claro (−18,5 pp). Vale 1,06–1,13×.
- Los tres tipos (cuerpo a cuerpo 1,125×, arcos 1,17×, mixto 1,06–1,13×) dan ≈ 1,1× a 32. En mixto casi todas las
  bajas son por flecha. Solo sim.

## Ronda 375 (F353): coordinación cuerpo a cuerpo a 64 = ≈ 10 guardias (2026-12-03; `tools/torneo-data/t375/`)

- 64 con Rally completo contra 68 / 72 / 76 con solo lo individual, los dos lados (n = 30 pareadas): a 68 y 72 gana
  claro (+45,8 / +20,5 pp), a 76 pierde (−17,3 pp). Empata hacia 74: vale ≈ 1,16×, algo más que a 32 (1,125×). La
  coordinación no se diluye al doblar el tamaño. Solo sim.

## Ronda 376 (F354): coordinación en mixto a 64 = ≈ 2 guardias (2026-12-03; `tools/torneo-data/t376/`)

- 64 con Rally completo contra 66 / 68 / 70 con solo lo individual, mitad arcos y mitad espada, los dos lados
  (n = 30 pareadas): empate a 66 y 68 (−4,6 / −3,2 pp, dentro del ruido pero los dos negativos), pierde claro a 70
  (−23,7 pp). Vale ≈ 1,03×, menos que a 32 (1,06–1,13×): en mixto la coordinación se diluye al doblar el tamaño,
  al revés que cuerpo a cuerpo (1,16× a 64). Bajas ≥ 92 % por flecha. Solo sim.

## Ronda 379 (F357): coordinación con arcos a 64 = ≈ 11–12 guardias (2026-12-03; `tools/torneo-data/t379/`)

- 64 arqueros con Rally completo contra 68 / 72 / 76 arqueros con solo lo individual, los dos lados (n = 30 pareadas):
  gana claro a 68 y 72 (+9,6 / +4,6 pp; 100/87 % y 70/73 % de victorias), empate a 76 (−2,3 pp, 2,4 EE). Vale
  ≈ 1,17–1,19×, igual que a 32 (1,17×): con arcos la coordinación no se diluye al doblar el tamaño. La caída del
  mixto a 64 (1,03×) viene de la mezcla, no de los arcos. Solo sim.

## Ronda 374 (F352): el Luxtructosaurus se cura más rápido de lo que pegan 8 escudos (2026-12-03; `tools/torneo-data/t374/`)

- 2 / 4 / 6 / 8 escudos netherita+ cuerpo a cuerpo (n = 30 pareadas): 0 victorias en todas las filas. El jefe recupera
  ≈ 93 % del daño recibido y acaba siempre al 100 % (600). Más escudos solo aguantan más (vivos 20 → 65 %); el 24–29 %
  de las bajas son por fuego. Doctrina: no se le gana a cuerpo a cuerpo con 8; queda por probar una ráfaga a distancia.
  Solo sim.

## Ancient Remnant: 4 escudos netherita+ bastan (F356, n = 30 pareadas por tamaño; solo sim)

- Con espada de netherita + escudo y `melee:sync`, 2 / 4 / 6 / 8 escudos ganan el 83 / 100 / 93 / 73 % y vuelven
  0,78 / 0,95 / 0,98 / 0,97 de los guardias. Con 4 se gana siempre en ≈ 65 s; más escudos no lo acortan.
- Con 2 se pierde 1 de cada 6 (mueren los dos; el jefe queda al 3 %). Con 6 u 8 hay peleas cortadas tras ≈ 45 s sin
  golpes, con los guardias pegados al jefe (igual que con el Harbinger); causa sin diagnosticar. Lleva 4.
- 2.ª semilla con los defectos de diciembre (F539, seed 74300): 90 / 97 / 83 / 50 %; 4 escudos ganan 59 de 60 en las
  dos semillas. Con 8 la mitad de las peleas se corta (empates `stuck`): más de 4 no ayuda.

## Rondas 381 y 384 (F359, F362): a escuadra de 16 la coordinación no vale un guardia (2026-12-04; `tools/torneo-data/t381/`, `t384/`)

- 16 con Rally completo contra 17 / 18 / 19 / 20 con solo lo individual, los dos lados (n = 30 pareadas): cuerpo a
  cuerpo pierde ya contra 17 (−33 pp, gana 10–20 %); arcos pierde contra 17 por poco (−10 pp, gana 33–37 %). Las dos
  valen menos de 1,06×. La curva: cuerpo a cuerpo < 1,06× / 1,125× / 1,16× a 16 / 32 / 64; arcos < 1,06× / 1,17× /
  1,17–1,19×. La ventaja de coordinar crece con el tamaño; a escuadra de jugador es pequeña. Solo sim.

## Ronda 367 (F343): mixto a 16 contra 20 vindicadores, la capa de grupo no ahorra bajas (2026-12-04; `tools/torneo-data/t367/`)

- Con F341 juntos (60 parejas): +0,43 vivos de 16 (z 1,4, ruido). Sí gana ≈ 0,7 s antes y gasta ≈ 30 flechas menos
  (un tercio). Eficiencia sí, vidas no. Solo sim.

## Ronda 377 (F355): tope de escala sin freno = 450 por bando (sin mods, sin jugador; `tools/torneo-data/t377/`)

- 500 por bando: p99 66 ms, 20 % de ticks > 50, cumple 0/32; 550: p99 75, 0/31. 450 cumplía 19/20 (F334). Solo sim.

## Rondas 380 y 383 (F358, F361): Luxtructosaurus y Ancient Remnant (2026-12-04; `tools/torneo-data/t380/`, `t383/`; solo sim)

- Luxtructosaurus: ni 16 arqueros netherita+ lo bajan (600/600 al final de 5 min, 0 victorias); se cura casi todo el
  daño. Más arqueros no ayudan: los impactos que hacen daño se quedan en ≈ 400 por pelea con 4 o con 16 (el resto
  pega en sus i-frames). Doctrina: hoy no hay composición que lo gane; no gastes guardias en él.
- Ancient Remnant: los golpes escalonados (`meleeSync`, en el juego por defecto) ayudan: sin ellos 4 escudos ganan
  12 s más tarde. Las peleas cortadas con 8 escudos pegados al jefe ocurren igual sin ellos; la causa es otra.

## Ronda 382 (F360): culatazo crudo contra 16 Pax pistoleros (2026-12-04; `tools/torneo-data/t382/`; solo sim)

- 8 contra 16 Pax pistoleros se pierde siempre en ≈ 7 s, con o sin culatazo; el culatazo no cambia el daño (−6, z
  −0,45) y no llega a darse ni uno. No dice nada de vivos (0 en los dos).

## Ronda 386 (F364): guardias contra guardias 16 contra 16 (2026-12-04; `tools/torneo-data/t386/`; solo sim)

- 16 Rally completos contra 16 guardias sin capa de grupo (mismo equipo): se gana la mitad, tanto con espadas como con
  arcos (empate estadístico). Con 15 enfrente se gana siempre; con 17, se pierde (rondas 381 y 384).
- Doctrina: en escuadras pequeñas (≈ 16) la coordinación no sustituye a un solo guardia más; tampoco resta. Lleva
  uno más que el rival antes de confiar en la formación.

## Ronda 387 (F365): culatazo crudo contra 11 y 13 Pax pistoleros (2026-12-04; `tools/torneo-data/t387/`; solo sim)

- 8 contra 11 Pax pistoleros se gana un tercio de las veces; con el culatazo, un 13 %. Contra 13 se pierde siempre.
  Ninguna diferencia cruza el umbral, y contra pistoleros el culatazo no llega a darse nunca.
- Doctrina: el culatazo es para pelear cuerpo a cuerpo (vindicadores, rondas 338-344). Contra pistoleros no aporta
  nada y en tres lotes deja un coste pequeño, siempre del mismo lado.

## Ronda 388 (F366): ventanas de fuego contra el Luxtructosaurus con 16 arcos (2026-12-04; `tools/torneo-data/t388/`; solo sim)

- Con fuego sincronizado (esperar a que el jefe salga de i-frames) los arqueros tiran 7 veces menos flechas y casi
  ninguna se pierde en i-frames, pero aciertan un 28 % menos impactos útiles. El jefe se cura igual (96–99 %): nadie
  le baja la vida en 5 minutos.
- El reparto de fuego por defecto (SPREAD) no cambia nada contra un jefe solo frente a no repartir.
- Doctrina: contra un jefe que se cura, sincronizar no es la palanca; solo sirve para ahorrar flechas (≈5× menos por
  impacto útil).

## Ronda 392 (F370): Rally 8 contra Guard Villagers nativo, mixto y arcos (2026-12-04; `tools/torneo-data/392/`; solo sim)

- 8 de Rally ganan 360 de 360 contra 8, 10 y 12 GV con el mismo equipo, en mixto (escudos + arcos) y en solo arcos,
  sin perder casi a nadie con arcos (7,98 de 8 vivos contra 12). En cuerpo a cuerpo (F369) el empate era ≈ 8,8 GV.
- Con arcos la ventaja es de fuego: Rally hace ~6,5 de daño por impacto contra ~2,9 de GV y dispara 3–4 veces más.
  Pendiente comprobar en código si es la velocidad de flecha; hasta entonces la cifra es "más de 1,5×", con reserva.

## Ronda 393 (F371): Rally 8 contra GV con la misma flecha (2026-12-04; `tools/torneo-data/393/`; solo sim)

- Con la flecha de GV (velocidad 1,6, sin crítico) Rally pierde mucha ventaja (23–58 pp de vida neta menos que en la
  ronda 392), pero sigue ganando: con arcos, 8 de Rally vencen a 12 GV el 77 % (vida neta +12 pp, claro); en mixto
  a 10 y 12 GV la pelea queda casi pareja (62–65 % de victorias, diferencia no clara).
- Lo que queda es fuego propio de Rally: con la misma flecha dispara unas 2,5 veces más por arquero (cadencia de 1 s y
  apuntado). Factor contra GV a 8: arcos > 1,5×; mixto ≈ 1,25–1,5×; cuerpo a cuerpo ≈ 1,10× (F369).

## Ronda 394 (F372): Rally contra GV con la misma flecha, a 32 y cierre a 8 (2026-12-04; `tools/torneo-data/394/`; solo sim)

- A 32, con la flecha de GV: 32 arqueros de Rally vencen a 48 de GV el 100 % de las veces perdiendo poco (29 de 32
  vivos); en mixto 32 de Rally vencen a 48 GV el 63 % (vida neta +6 pp, justo clara).
- A 8 queda cerrado: arcos aguantan hasta ≈ 13–14 GV (≈ 1,7×), mixto hasta ≈ 12 (≈ 1,5×; a 14 pierde casi siempre).
- Factor contra GV sin sesgo de arco: cuerpo a cuerpo ≈ 1,1×; mixto ≈ 1,5×; arcos ≈ 1,7× a 8 y bastante más a 32.
  Rally dispara 3–7 veces más flechas por arquero que GV (cadencia y apuntado).

## Ronda 396 (F374): Rally contra GV sin el freno de arco de GV (2026-12-04; `tools/torneo-data/396/`; solo sim)

- El arquero de GV suelta la cuerda si ve un guardia (aunque sea enemigo) delante; en guardias contra guardias eso lo
  callaba: a 32 tiraba ≈ 3 flechas por pelea. Con el freno apagado tira 7–8 (2,2–3,1×), igual que a 8.
- Rally sigue ganando: 32 arqueros de Rally vencen a 48 de GV el 100 % (25 de 32 vivos, antes 29); mixto 32 contra 48
  queda en tablas (47 %). Factor contra GV limpio: arcos ≥ 1,5× a 32 y ≈ 1,8× a 8; mixto ≈ 1,5×; cuerpo a cuerpo ≈ 1,1×.

## Ronda 397 (F375): arcos a 32 contra GV sin freno, más GV (2026-12-04; `tools/torneo-data/397/`; solo sim)

- 32 arqueros de Rally vencen a 56, 64 y 72 arqueros de GV el 100 % (quedan 23,5 / 21 / 18 vivos). La ventaja baja
  en línea recta ≈ 5 pp cada 8 GV más, sin desplome: el factor con arcos a 32 es **> 2,25×** (extrapolado ≈ 3,4×).
- Con su freno apagado GV pierde el 13–17 % de sus bajas por flechas propias: parte de la ventaja viene de ahí.

## Ronda 398 (F377): el arquero montado sin flechas y la espada de repuesto (2026-12-04; `tools/torneo-data/t398/`; solo sim)

- 4 escudos + 4 arcos montados contra 32 Pax (`redHand:scguns:pax`), arena 160, n = 30 pareadas por brazo.
- Munición llena: 7,00 vivos de 8, gana 100 %. Con 8 flechas por arquero (`ammo:2`): 3,00 vivos, gana 43 %.
- Con una espada en la mochila (`sidearm:sword`), al secarse el arco `GuardPack` la pasa a la mano y el arquero sigue
  peleando a caballo (52 s montado frente a 5 s a pie de media): 6,13 vivos, gana 97 %. Recupera el 78 % de lo perdido.
- Consejo para el jugador: un arquero montado lleva siempre un arma cuerpo a cuerpo en la mochila. Sin ella, sin
  flechas y sin HQ, se desengancha y la caballería pierde la mitad de la fuerza.

## Ronda 399 (F378): el arquero a pie sin flechas y la espada de repuesto (2026-12-04; `tools/torneo-data/t399/`; solo sim)

- Arqueros con 8 flechas (`ammo:2`) y espada en la mochila (`sidearm:sword`), n = 30 pareadas, seed 40500, bestiario.
- Abierto (8 arcos contra 48 Pax): sin flechas mueren todos, con espada o sin ella (0 de 8; con flechas 4,47). La espada
  mata 11 Pax más, pero los arqueros mueren corriendo hacia los pistoleros, 3,5 s antes.
- Aldea (4 escudos + 4 arcos contra 16 Pax): mismos vivos (3,70 → 3,87, 0,3 EE; con flechas 6,90). Cambia quién vive:
  −1,33 arqueros, +1,50 escudos; menos Pax vivos (2,8 → 0,3) y victoria estricta 63 → 90 %.
- **Regla:** la espada de repuesto salva al arquero **montado** (ronda 398, recupera 78 %), no al arquero a pie. A pie, lo
  que salva es llevar flechas (abierto +4,47 vivos, aldea +3,20).

## Ronda 395 (F373): tope sin freno de IA, 400/450/500 en un mismo lote (2026-12-04; `tools/torneo-data/t395/`; solo sim)

- Sin mods, sin jugador, sin `lod:ai`, seed 38700, 27–28 corridas por fila. Cumplen (p99 ≤ 50 ms y ≤ 1 % de ticks
  > 50 ms): 400 → 23/28 (p99 48,7, al borde), 450 → 0/28 (57,6), 500 → 0/27 (66,4).
- **Tope sin freno = 400 por bando** con el commit de hoy. La fila 500 repite el lote de F355 casi exacto, así que
  dos lotes del mismo runner sí se comparan; el 450 que cumplió en F334 no se repite.

## Rondas 400 y 402 (F379, F381): el arquero que cambia de blanco no espera el ciclo entero (2026-12-05; `tools/torneo-data/t400/`, `t402/`; solo sim)

- Con `fire:quickRetarget` (tras no disparar porque el blanco está en invulnerabilidad y cambiar de blanco, el arquero
  espera 2 ticks, no 10) el mixto coordinado a 64 pasa de empatar a ganar siempre: Ē contra 66 −2 → +30 pp, dos
  semillas (40600, 41200), n = 60, +31,1 pp a 31,7 EE; también a 32 (+14,6) y arcos a 64 (+10,6). Tiros por arquero
  +25 %. Contra Pax (O1) es inerte (el rebote es raro).
- **Confirmado** en dos semillas y sin rojas en la regresión con la etiqueta: listo para ir por defecto (pendiente
  del ejecutor: clave de config).
- Multiplicador del mixto a 64 con la etiqueta: M\* ≥ 74 (≈ 1,16–1,19×; antes ≈ 1,03×). La escalera no es monótona a
  82 (causa sin medir): el cruce a 76 es provisional.
- **Por defecto desde F382 (ronda 403, seed 41800)**: clave `[combat] quickRetarget` = true (en el juego también;
  `off:quickRetarget` lo apaga en la sim). Sin etiqueta rinde igual que con ella (Ē(66) +29,7 vs +29,3; 0,5 EE) y
  apagado vuelve al empate (−2,4; diferencia 23,8 EE). Regresión sin rojas. Escalera con otra semilla: M\* ≥ 76
  (≥ 1,19×), con la misma caída en 78 que en F381 (no monótona, causa sin medir).
- **A 32 y a 16 con el defecto (F386, ronda 406, seed 42900; `tools/torneo-data/t406/`)**: defecto − apagado, mixto
  32 contra 36 +13,6 pp (7,6 EE), mixto 16 contra 16 +9,0 (4,2 EE); unión con F379 (n = 60): a 32 Ē −1,6 → +12,7
  (el completo gana ~90 %, vivos ×3–4), a 16 +10,0 → +18,0. Con los defectos de hoy el mixto a 32 vale más de 36
  solo individuales (≥ 1,125×; la escalera está por medir) y a 16 ya no es neutro.
- **Escalera del mixto a 32 con el defecto (F387, ronda 407, seed 42900; `tools/torneo-data/t407/`)**: Ē(40) +2,2
  (2,2 EE, empate), Ē(44) −10,6, Ē(48) −23,8; monótona. M\* = 40 (1,25×; cruce interpolado ≈ 40,7). 32 guardias
  completos valen ~40 solo individuales.
- **Escalera del mixto a 16 con el defecto (F389, ronda 409, seed 42900; `tools/torneo-data/t409/`)**: Ē(16) +18,5,
  Ē(18) −4,6 (−2,7 EE), Ē(20) −7,6, Ē(22) −38,7; monótona pero en escalón. M\* ≈ 17,6 (≈ 1,10×): a 16 el completo
  gana casi siempre en espejo, pero dos individuales más ya lo superan. Vale menos que a 32 (1,25×).
- **Escalera del mixto a 8 con el defecto (F399, ronda 419, seed 42900; `tools/torneo-data/t419/`)**: Ē(8) +19,0
  (15,7 EE, gana 93–97 %), Ē(9) −17,0, Ē(10) −24,8; monótona. M\* ≈ 8,5 (≈ 1,07×, provisional: la fila 9 pasa la
  prueba de vida en 77 %). A 8 la coordinación paga a igualdad, pero un guardia más la borra.
- **2.ª semilla del mixto a 8 (F400, ronda 420, seed 44000; `tools/torneo-data/t420/`)**: Ē(8) +17,5 (8,1 EE, gana
  80–87 %), Ē(9) −15,1; unión con F399 (n = 60) Ē(8) +18,3, Ē(9) −16,1. **Confirmado**: a 8 el mixto completo paga a
  igualdad, M\* ≈ 8,5 (≈ 1,07×). Con 9 individuales la pelea depende mucho del bando (el completo azul pierde 60/60).
- **Contra GV sin sesgos con el defecto (F388, ronda 408, seed 40200; `tools/torneo-data/t408/`)**: el mixto a 32
  contra 48 GV pasa de empate (Ē −0,6) a ganar 77 % (Ē +10,7; +11,4 pp a 4,7 EE); contra 56 ya pierde (Ē −19,5).
  M\* ≈ 51 → mixto contra GV ≈ 1,6× a 32 (antes ≈ 1,5×; contra Rally individual 1,25×).
- **Contra GV a 8 con el defecto (F390, ronda 410, seed 40200; `tools/torneo-data/t410/`)**: 8 de Rally mixto contra
  12 GV pasa de 43 a 62 % de victorias con `quickRetarget` (Ē −2,0 → +7,4), pero a 1,6 EE no se separa del ruido; contra
  14 pierde 90 %. Sigue ≈ 1,5× (a 32 ≈ 1,6×): a 8 el cambio rápido de blanco no se nota con n = 30.
- **Contra GV a 16 con el defecto (F392, ronda 412, seed 40200; `tools/torneo-data/t412/`)**: 16 de Rally mixto
  contra 16/20 GV gana 98–100 %; contra 24 empata (57 %, Ē +6,3); contra 28 pierde 92 % (Ē −24,6). M\* ≈ 25 → mixto
  contra GV ≈ 1,55× a 16 (≈ 1,5× a 8, ≈ 1,6× a 32; contra Rally individual a 16 solo 1,10×).
- **Arcos a 32 con el defecto (F391, ronda 411, seed 42900; `tools/torneo-data/t411/`)**: 32 arqueros de Rally completo
  ganan a 36 individuales el 100 % (antes 78 %) y a 40 el 65 % (antes 10 %): `quickRetarget` sube Ē 7–11 pp y lleva
  M\* de ≈ 37,5 a ≥ 40 (≥ 1,25×). A 16 contra 16 la pelea dura 9 s sin golpes en i-frames y el cambio rápido de blanco
  casi no salta: sigue ≈ 1,0×.
- **Arcos a 32, dónde cruza (F393, ronda 413, seed 42900; `tools/torneo-data/t413/`)**: contra 44 individuales el
  completo pierde el 93 % (Ē −9,7) y contra 48 siempre (Ē −21,2). Con Ē(40) +3,4 el cruce queda en ≈ 41 → arcos de Rally
  completo a 32 valen ≈ 1,28× (cada arquero rival de más resta ~3 pp).
- **Arcos a 16 contra Guard Villagers (F394, ronda 414, seed 40200; `tools/torneo-data/t414/`)**: 16 arqueros de Rally
  ganan siempre a 24 arqueros de GV y el 90 % a 28; a 32 pierden el 75 % (Ē −4,2). Cruce ≈ 31 → ≈ 1,92× (≈ 1,8× a 8,
  más de 2,25× a 32). Rally dispara ~2× más flechas por arquero (17–20 frente a 8–9).
- **Arcos a 32 contra Guard Villagers (F395, ronda 415, seed 40200; `tools/torneo-data/t415/`)**: con los defectos de
  hoy 32 arqueros de Rally ganan siempre a 72, 88 y 104 arqueros de GV (Ē(104) +15,3 pp, 13 de 32 vivos) → **≥ 3,25×**
  (cota; la recta cruzaría hacia 137). Frente a t397, `quickRetarget` suma +7,8 pp a 72. Parte de la ventaja es fuego
  amigo de GV (14–21 % de sus bajas).
- **Arcos a 32 contra GV, la escalera alta (F398, ronda 418, seed 40200; `tools/torneo-data/t418/`)**: Ē(120) +9,5,
  Ē(136) +4,0, Ē(152) +0,3 ± 0,5 (empate en vida); Rally gana 98 / 67 / 38 %. Por la regla dicha antes **≥ 4,75×** (cota),
  pero en la práctica el empate en vida está en M ≈ 152 (≈ 4,75×) y en victorias hacia 145 (≈ 4,5×). La caída se aplana
  (−5,8 / −5,5 / −3,7 pp por 16 GV) mientras el fuego amigo de GV sube a 26 / 32 / 35 % de sus bajas: dato de GV.
- **Arcos a 64, dónde cruza (F396, ronda 416, seed 41200; `tools/torneo-data/t416/`)**: con los defectos de hoy 64
  arqueros de Rally completo ganan el 85 % a 76 individuales (Ē +9,9), empatan a 80 (Ē +2,0) y pierden el 90 % a 84
  (Ē −5,6). Cruce ≈ 81 → **≈ 1,27×**, igual que a 32 (≈ 1,28×). La fila 88 sale rara en una sola orientación (el completo
  azul gana 30/30); se toma el primer cruce.

## Ronda 405 (F385): el cambio rápido de blanco cuesta tick a 400 v 400 (2026-12-05; `tools/torneo-data/t405/`; solo sim)

- `quickRetarget` por defecto contra `off`, 400 v 400 sin freno de IA, sin mods, 40 semillas pareadas: srv p99
  56,9 contra 51,4 ms (+5,5, 6,1 EE); ticks > 50 ms 4,6 % contra 1,5 %; ninguna corrida `def` cumple (off 15/40).
- El coste es del servidor, no de Rally (Rally ms/tick igual): más flechas en vuelo (+27 % las azules).
- Consecuencia: con los defectos de hoy el tope sin freno baja de 400. Nada cambia sin decisión.

## Ronda 417 (F397): tope sin freno con los defectos de hoy (2026-12-06; `tools/torneo-data/t417/`; solo sim)

- Sin mods, sin jugador, sin `lod:ai`, seed 38700. Cumplen (p99 ≤ 50 ms y ≤ 1 % de ticks > 50): 350 → 34/35 (p99 43,6);
  400 → 13/34 (50,9); 400 con `off:quickRetarget` → 30/34 (46,6).
- **Tope sin freno hoy = 350 por bando.** El 400 sin la regla repite t395 (sin deriva de código); la caída de F385 fue
  del runner. El coste de `quickRetarget` a 400 se repite: +4,3 ms de p99, todo en el servidor (más flechas).

## Ronda 422 (F402): la espada de repuesto también salva contra 48 Pax (2026-12-06; `tools/torneo-data/t422/`; solo sim)

- 4 escudos + 4 arcos montados contra 48 Pax, arena 160, n = 30 pareadas, seed 45200, bestiario.
- Llenos 6,90 vivos de 8; con 8 flechas por arquero 1,37 (gana 20 %); con espada en la mochila 5,03 (gana 87 %).
  Recupera el 66 % de lo perdido (ronda 398: 78 % contra 32).
- **Confirmado en dos contextos:** el arquero montado lleva siempre un arma cuerpo a cuerpo en la mochila.

## Ronda 423 (F403): Rally mixto contra Guard Villagers a 64 (2026-12-06; `tools/torneo-data/t423/`; solo sim)

- 64 de Rally (32 arcos + 32 espadas) contra 96/104/112/120 de GV sin sesgos, n = 30, seed 40200.
- Empate en vida hacia 109 GV: **≈ 1,70×** (a 8 ≈ 1,5×, a 16 ≈ 1,55×, a 32 ≈ 1,6×). GV pierde el 17–21 % de sus
  bajas por flechas propias cerca del empate.

## Ronda 424 (F404): el asedio parado en la aldea dura (2026-12-06; `tools/torneo-data/t424/`; solo sim, no en el juego)

- 8 guardias contra 32 Pax en la aldea; sin regla la mitad de las peleas acaban en empate con los arqueros a 50 bloques
  de Pax bajo techo.
- `standoff:stale` (soltar la distancia tras 10 s sin ver el blanco y sin recibir daño): estricta 53 → 100 % y
  47 → 90 %, a cambio de ~1 arquero de 8 que muere por bala al cruzar la calle. Soltar en seguida (`losRelease`) es peor
  en todo. En la aldea del juego y en campo abierto no cuesta nada. Pendiente de David.
- Ronda 428 (F408, seed 46200): **confirmado (solo sim)** — estricta 47 → 87 % y 40 → 83 % (unión n = 60: +43 pp,
  +6,0 / +5,4 EE), coste estable ≈ 1,1 arquero de 8. Esperar 20 s en vez de 10 no abarata de forma medible y deja
  peleas sin terminar. Sigue pendiente de David.

## Ronda 427 (F407): el despliegue por arma en el mixto (2026-12-06; `tools/torneo-data/t427/`; solo sim)

- Mixto de 64 (espada y arco alternos) en `LINE`: con ancho 16 las filas quedan en columnas de la misma arma.
- Cruzar o alinear solo la última fila (12–14 guardias) mueve ~22 pp de vida: la escalera rara del mixto (F382) era el
  despliegue, no el número de guardias.
- Las columnas de la misma arma son el peor despliegue: ajedrezado (espada detrás de arco) o espadas delante valen
  ~15 pp al bando sin capa de grupo y +9 / +5 pp al completo. **Confirmado (solo sim): en un grupo mixto, no apilar
  la misma arma en columna; ajedrezado es lo mejor medido.**

## Ronda 429 (F409): el mixto a 64 con despliegue fijo (2026-12-06; `tools/torneo-data/t429/`; solo sim)

- Con ajedrezado en los dos bandos (también la última fila), la escalera es recta: cada guardia de más del bando sin
  capa de grupo le quita ~1,7 pp al completo, sin saltos.
- 64 con Rally completo empatan con ~76 guardias que solo tienen la parte individual (**≈ 1,19×**); a igualdad (64
  contra 64) el completo gana siempre con ~18 vivos. **Confirmado (solo sim): la capa de grupo en mixto a 64 vale
  ≈ 1,19× con el mejor despliegue en los dos bandos.**

## Ronda 448 (F428): el mixto a 16, segunda semilla (2026-12-06; `tools/torneo-data/t448/`; solo sim)

- Otra semilla, mismo resultado: 16 guardias con Rally completo empatan con ~18 que solo tienen la parte individual
  (este lote 18,0; con F427, 60 peleas por fila y 2 semillas, **≈ 17,8, ≈ 1,11×**). A igualdad el completo gana el
  97 % con ~5 vivos; a 18 la pelea es una moneda; a 20 pierde siempre.
- **Confirmado con 2 semillas (solo sim): la capa de grupo en mixto vale ≈ 1,11× a 16, ≈ 1,12× a 32 y ≈ 1,18× a 64.**

## Ronda 447 (F427): el mixto a 16 con despliegue fijo (2026-12-06; `tools/torneo-data/t447/`; solo sim)

- Con ajedrezado en los dos bandos, 16 guardias con Rally completo (8 arcos, 8 espadas) empatan con ~18 que solo tienen
  la parte individual (**≈ 1,10×**); la escalera 16–22 es recta. A igualdad (16 contra 16) el completo gana el 93 % con
  ~5 vivos (+18 pp de vida); a 18 ya pierde algo más de la mitad; a 20 pierde siempre.
- Igual que la cifra de F389: aquí el despliegue solo inflaba la fila de 20. **Confirmado (solo sim): la capa de grupo
  en mixto vale ≈ 1,10× a 16, ≈ 1,12× a 32 y ≈ 1,18× a 64.**

## Ronda 431 (F411): el mixto a 32 con despliegue fijo (2026-12-06; `tools/torneo-data/t431/`; solo sim)

- Con ajedrezado en los dos bandos, la escalera a 32 también es recta: cada guardia de más del bando sin capa de grupo
  le quita ~2–3,5 pp al completo, sin saltos.
- 32 con Rally completo empatan con ~36 guardias que solo tienen la parte individual (**≈ 1,12×**); a igualdad (32
  contra 32) el completo gana siempre con ~7 vivos (+12 pp de vida). La cifra vieja de 1,25× venía de que el
  individual luchaba en columnas de la misma arma. **Confirmado (solo sim): la capa de grupo en mixto a 32 vale
  ≈ 1,12×, menos que a 64 (≈ 1,19×).**

## Ronda 430 (F410): Rally 64 contra GV con despliegue fijo (2026-12-06; `tools/torneo-data/t430/`; solo sim)

- Con ajedrezado en los dos bandos, 64 guardias Rally en mixto empatan con ~111 guardias de Guard Villagers sin Rally
  (**≈ 1,73×**); la escalera 100–120 es recta y cae de golpe entre 108 y 116.
- Frente al despliegue en columnas ([[F403]], mismas semillas) la diferencia no se mide (≤ 3 pp, < 2 EE): a 64 contra
  GV el despliegue no infla la cifra. **Confirmado (solo sim): Rally mixto a 64 vale ≈ 1,7× contra GV.**

## Ronda 433 (F413): Rally 32 mixto contra GV con despliegue fijo (2026-12-06; `tools/torneo-data/t433/`; solo sim)

- Con ajedrezado en los dos bandos, 32 guardias Rally en mixto (16 arcos, 16 espadas) empatan con ~48 guardias de Guard
  Villagers sin Rally (**≈ 1,49×**); la escalera 32–64 es recta. A igualdad (32 contra 32) Rally gana el 100 % con
  22 de 32 vivos.
- Cifras contra GV con el mismo despliegue: mixto 32 ≈ 1,49×, mixto 64 ≈ 1,73× (ronda 430); cuerpo a cuerpo 32 ≈ 1,15×.
  **Confirmado (solo sim, una semilla): Rally mixto a 32 vale ≈ 1,5× contra GV.**

## Ronda 432 (F412): la escalera del mixto a 64, otra semilla (2026-12-06; `tools/torneo-data/t432/`; solo sim)

- Misma escalera que la ronda 429 con otra semilla: fila a fila sale igual (diferencias < 1 pp) y M\* cae en ≈ 75,6.
  **Confirmado (solo sim, 2 semillas, n = 60): la capa de grupo en mixto a 64 vale ≈ 1,18× (M\* ≈ 75,8)**; a igualdad
  el completo gana el 100 % con ~18 de 64 vivos (+20,7 pp de vida).

## Ronda 426 (F406): las flechas clavadas cuestan el tope de 400 (2026-12-06; `tools/torneo-data/t426/`; solo sim)

- A 400 v 400 hay ≈ 2000 flechas clavadas en el suelo de media (máx ≈ 3600): las de guardia no se recogen y viven
  hasta el despawn vanilla. Cada 1000 cuestan ≈ 5 ms de p99 del servidor. Quitarlas a 1–2 s (`arrows:ttl:20`) baja el
  p99 de 53,0 a 42,9 ms y 400 pasa de cumplir 6/28 a 28/28, sin cambiar la pelea. **Confirmado solo en sim**; en el
  juego no existe hasta que David decida (se vería: las flechas clavadas desaparecen antes).
- 2.º lote (ronda 436, F416, seed 48900, 14 pares): el ahorro repite a 400 (p99 −10,5 ms, 4,2 EE; ≈ 5,5 ms/tick por
  cada 1000 clavadas), pero con `ttl:20` solo 400 entra, y al borde (9/14 aquí, 37/42 con F406); 450 (p99 55,5) y 500
  (66,8) no cumplen en ninguna corrida. Quitar las flechas clavadas sostiene 400, no sube el tope.

## Ronda 434 (F414): la escalera del mixto a 32, otra semilla (2026-12-06; `tools/torneo-data/t434/`; solo sim)

- Con otra semilla la escalera vuelve a ser recta y cruza en el mismo sitio (35,9 frente a 35,7). Con las dos semillas
  juntas (60 peleas por fila): 32 con Rally completo empatan con ~36 guardias que solo tienen la parte individual, y a
  igualdad ganan siempre con +11,6 pp de vida. **Confirmado (solo sim, 2 semillas): la capa de grupo en mixto a 32
  vale ≈ 1,12×.**

## Ronda 435 (F415): Rally mixto a 32 contra Guard Villagers, otra semilla (2026-12-06; `tools/torneo-data/t435/`; solo sim)

- Con otra semilla la escalera vuelve a ser recta y cruza en el mismo sitio (47,5 frente a 47,7). Con las dos semillas
  juntas (60 peleas por fila): 32 guardias Rally mixtos (16 espadas, 16 arcos, ajedrezado) empatan con ~48 guardias de
  Guard Villagers con el mismo despliegue, y a igualdad ganan siempre con +49 pp de vida. **Confirmado (solo sim, 2
  semillas): contra GV, el mixto a 32 vale ≈ 1,49×.** El fuego amigo de GV crece con su número (≈ 25 % de sus bajas a 56–64).

## Ronda 437 (F417): cuánto vale la coordinación cuerpo a cuerpo a 32, otra semilla (2026-12-06; `tools/torneo-data/t437/`; solo sim)

- Con los valores por defecto de hoy (golpe sincronizado, cambio rápido de blanco) y otra semilla, la escalera fina
  32–40 baja recta y cruza en 36,2: 32 espadachines con Rally completo empatan con ~36 que solo tienen la parte
  individual, y a igualdad ganan siempre con +24 pp de vida. A 38 ya pierden el 93 %. **Confirmado (solo sim, 3
  semillas: F302, F336, F417): la capa de grupo cuerpo a cuerpo a 32 vale ≈ 1,13×.**

## Ronda 438 (F418): Rally cuerpo a cuerpo contra Guard Villagers a 32, otra semilla (2026-12-06; `tools/torneo-data/t438/`; solo sim)

- Con la escalera fina 32–44, fila 32 propia y el golpe sincronizado en juego, 32 espadachines con Rally empatan con
  ~37 de Guard Villagers nativo (cruce 36,7, igual que F308). A igualdad ganan siempre con +24 pp de vida; a 36 ganan
  el 70 %; a 40 pierden el 97 %. **Confirmado (solo sim, 2 semillas: F308, F418): contra GV, Rally cuerpo a cuerpo a
  32 vale ≈ 1,15×** (frente a ≈ 1,49× del mixto: la ventaja contra GV está sobre todo en el fuego).

## Ronda 439 (F419): cuánto vale la coordinación de arcos a 64, otra semilla (2026-12-06; `tools/torneo-data/t439/`; solo sim)

- Con otra semilla y malla de 2 en 2 (76–84), la escalera baja recta y cruza en 80,9 (antes 81,0): 64 arqueros con
  Rally completo empatan con ~81 que solo tienen la parte individual; a 76 ganan el 90 % con +8 pp de vida, a 84 pierden
  el 92 %. **Confirmado (solo sim, 2 semillas: F396, F419): la capa de grupo en arcos a 64 vale ≈ 1,26×** (igual que a
  32, ≈ 1,28×).

## Ronda 441 (F421): Rally cuerpo a cuerpo contra Guard Villagers a 64, otra semilla (2026-12-06; `tools/torneo-data/t441/`; solo sim)

- Con otra semilla y malla fina 64–76, 64 espadachines con Rally empatan con ~73 de Guard Villagers nativo (cruce 72,9;
  F420 73,0; unión 73,1). A igualdad ganan siempre con +22 pp de vida; a 72 ganan el 68 %; a 76 pierden el 87 %.
  **Confirmado (solo sim, 2 semillas: F420, F421): contra GV, Rally cuerpo a cuerpo a 64 vale ≈ 1,14×**, igual que a 32
  (≈ 1,15×): en cuerpo a cuerpo la ventaja no crece con el tamaño; en mixto sí (1,49× → 1,73×).

## Ronda 443 (F423): coordinación cuerpo a cuerpo a 64, otra semilla (2026-12-06; `tools/torneo-data/t443/`; solo sim)

- Con otra semilla y malla de 2 en 2 (68–78), 64 espadachines con Rally completo empatan con ~74 que solo tienen la
  parte individual (cruce 74,1; F422 74,4; unión 74,3). A 68 ganan siempre con +17 pp de vida; a 74 es una moneda; a 78
  pierden el 97 %. **Confirmado (solo sim, 2 semillas: F422, F423): la capa de grupo cuerpo a cuerpo a 64 vale
  ≈ 1,16×** (a 32 ≈ 1,13×): no se diluye al doblar el tamaño, pero crece mucho menos que en arcos (≈ 1,26×).

## Ronda 445 (F425): caballería mixta contra 112 / 144 Pax con los defectos de hoy (2026-12-06; `tools/torneo-data/t445/`; solo sim)

- 4 jinetes con espada y 4 arqueros montados ganan siempre a 112 Pax y vuelven con 4,6 de 8 (F304, antes de
  `quickRetarget`: 4,7). A 144 ganan el 87 % pero quedan 3,1 vivos, y casi ningún espadachín (0,03 de 4).
  **Confirmado (solo sim, n = 30): la cifra "aguanta 112" sigue en pie; `quickRetarget` no cambia nada en caballería**
  (vivos +0,2 ± 0,3 a 112, 0 a 144).

## Ronda 449 (F429): 16 guardias Rally contra guardias GV, con ajedrezado (2026-12-06; `tools/torneo-data/t449/`; solo sim)

- 16 guardias Rally mixtos (8 arcos, 8 espadas) empatan con **≈ 23 guardias GV** también mixtos (≈ 1,43×; antes del
  ajedrezado, F392 daba 25). A igualdad ganan siempre con 13 vivos; contra 20 ganan el 93 % con 8 vivos; contra 24
  pierden 3 de cada 4.
- Serie con ajedrezado (solo sim): **16 → ≈ 1,43×, 32 → ≈ 1,49×, 64 → ≈ 1,73×**; la de 16 con una sola semilla.

## Ronda 444 (F424): flechas clavadas y cambio rápido de blanco a 400 por bando (2026-12-07; `tools/torneo-data/t444/`; solo sim)

- A 400 contra 400, el cambio rápido de blanco hace tirar ≈ 20 % más flechas y eso cuesta ≈ 2,6 ms de p99 de servidor.
  Si las flechas clavadas desaparecen al segundo (`arrows:ttl:20`), ese coste baja a 0,8 ms y 32 de 32 corridas
  cumplen el umbral. **Confirmado (solo sim): el coste era de las flechas clavadas, no de la regla.**

## Rondas 450 y 451 (F430, F431): segundas semillas de las escaleras (2026-12-07; solo sim)

- 32 arqueros coordinados empatan con **≈ 41 arqueros individuales (≈ 1,28×)**; 16 guardias Rally mixtos empatan con
  **≈ 23 guardias GV (≈ 1,45×)**. **Confirmado con dos semillas (n = 60 por punto).**

## Ronda 452 (F432): composición de la caballería contra 144 Pax (2026-12-07; `tools/torneo-data/t452/`; solo sim)

- Cambiar jinetes de escudo por arqueros montados no ayuda: con 2 escudos y 6 arcos se gana el 33 % (4 + 4: 80 %);
  con 8 arcos, 0 %. Los de escudo mueren casi todos, pero protegen a los arqueros. **Confirmado (solo sim, n = 30):
  la caballería mixta 4 + 4 es la recomendada.**

## Ronda 454 (F434): la capa de grupo dentro de una mazmorra (2026-12-07; `tools/torneo-data/t454/`; solo sim)

- En la cabaña subterránea contra 12 vindicadores, con la coordinación de grupo vuelven 3,1 de 4 escudos (sin ella
  2,2) y con más vida; contra 10 y 14 pasa lo mismo. Una semilla; falta la segunda antes de darlo por firme.

## Ronda 455 (F435): cuánto tardan en obedecer en plena pelea pareja (2026-12-07; `tools/torneo-data/t455/`; solo sim)

- En un espejo 100 contra 100, el 90 % de los guardias cumple cualquiera de las cuatro instrucciones en 3,8–4,7 s
  (flanquear es la más lenta, por los arqueros). Obedecen siempre; lo que cuesta es la decisión: **mantener la línea
  o retirarse a los 10 s de empezar contra un rival igual pierde la pelea entera (30 de 30)**; avanzar salva 12
  guardias más que no dar ninguna orden.

## Ronda 456 (F436): retirada grande sin refugio con puerta (2026-12-07; `tools/torneo-data/t456/`; solo sim)

- Retirar 100 guardias contra 100 vindicadores a un punto abierto es una ejecución: quedan 3 vivos (8 de 8: 0,3),
  porque la orden de no pelear seguía viva al llegar. Si al llegar con el enemigo encima la unidad se planta
  (`retreat:arriveHold`, solo sim), ganan siempre con 89,6 vivos; pelear desde el principio deja 93,4. **Sin casa con
  puerta, no retirarse: pelear.** Plantarse al llegar solo reduce el daño de una retirada ya dada.
- Con casa con puerta (t456b), plantarse al llegar es un error: los guardias ven a los vindicadores a través de la
  pared, salen a buscarlos, la puerta queda abierta y entran: 1,77 vivos de 8 frente a 5,43 quedándose quietos dentro.
  **Dentro de un refugio cerrado, la retirada debe seguir siendo no pelear.**

## Ronda 460 (F440): el retraso de las órdenes no depende del tamaño (2026-12-07; `tools/torneo-data/t460/`; solo sim)

- Con 16, 64 o 100 guardias por bando, el 90 % cumple la instrucción en unos 4 s (3,9–4,8 s) y la mitad en ~3,3 s.
  El retraso es fijo, no crece con el ejército: viene de cómo arranca la orden, no de cuántos la reciben.
- En espejos pequeños (16 y 64) ninguna de las tres instrucciones dadas a los 10 s mejora no dar orden; retirarse
  pierde casi siempre.

## Ronda 461 (F441): el mixto a 8 con despliegue fijo (2026-12-07; `tools/torneo-data/t461/`; solo sim)

- Con ajedrezado en los dos bandos, 8 guardias con Rally completo (4 arcos, 4 espadas) ganan a 8 que solo tienen la
  parte individual el 80 % de las veces (+16 pp de vida), pero ya pierden siempre contra 10. Empatan con ~8,7
  (**≈ 1,09×**, una semilla; entre 8 y 10 seguro).
- La capa de grupo paga desde 8 guardias, poco: la serie mixta queda ≈ 1,09× a 8, 1,10× a 16, 1,12× a 32, 1,18× a 64.

## Ronda 462 (F442): la capa de grupo en mazmorra, cifra firme y techo (2026-12-07; `tools/torneo-data/t462/`; solo sim)

- Cabaña subterránea contra 14 vindicadores, tres semillas (n = 90): con la coordinación de grupo vuelven 1,2 escudos
  más de 4 y 17 puntos más de vida. **Firme.**
- Contra 16 casi no vuelve ningún escudo en ningún brazo (0,9 frente a 0,5): la capa de grupo ya no los salva, pero
  termina la pelea 27 s antes y sin atascos. La ganancia en supervivencia toca techo hacia 14–16.

## Ronda 463 (F443): el mixto a 8, segunda semilla (2026-12-07; `tools/torneo-data/t463/`; solo sim)

- Se repite con otra semilla: 8 con Rally completo ganan a 8 individuales el 80–90 % (+16 pp de vida, igual que la
  ronda 461) y pierden siempre contra 10. Con las dos semillas (n = 60): empate en ~8,7, **≈ 1,09×. Confirmado.**

## Ronda 464 (F444): 8 guardias Rally contra guardias GV, con ajedrezado (2026-12-07; `tools/torneo-data/t464/`; solo sim)

- 8 con Rally ganan siempre a 8 de GV (+49 pp de vida), el 77 % a 10, empatan a 12 y pierden a 14. Empate en ~11,9:
  **≈ 1,49×**, igual que a 16 y 32. Una semilla. Frente a 8 individuales con la misma IA la ventaja es solo 1,09×
  (ronda 463): a 8, lo que gana es sobre todo que los arqueros de GV disparan la mitad.

## Ronda 466 (F446): 2.ª semilla de la ronda 464 (2026-12-07; `tools/torneo-data/t466/`; solo sim)

- Con otra semilla sale lo mismo: gana el 98 % a 8 de GV, el 82 % a 10, empata a 12 (48 %) y pierde a 14. Empate en
  ~11,7; con las dos semillas juntas (n = 60) **≈ 11,8 GV por cada 8 de Rally: ≈ 1,48×, confirmado**. La serie contra
  GV queda 8 → 1,48×, 16 → 1,46×, 32 → 1,49×, 64 → 1,73×.

## Ronda 465 (F445): más jinetes de escudo contra 144 Pax (2026-12-07; `tools/torneo-data/t465/`; solo sim)

- Con 6 escudos y 2 arcos montados se gana el 100 % (4 + 4: 80 %) y en 38 s en vez de 57, con los mismos vivos
  (3,2 frente a 2,7 de 8: empate). Con 8 escudos y ningún arco se gana el 27 % y mueren todas las monturas.
  **Confirmado (solo sim, n = 30): hace falta algún arquero montado; entre 4 + 4 y 6 + 2 da igual en vivos, y 6 + 2
  remata antes.** Contra 144 ninguna composición deja la mitad viva.

## Ronda 467 (F447): 6 escudos + 2 arcos montados contra 144 Pax, 2.ª semilla (2026-12-07; `tools/torneo-data/t467/`; solo sim)

- **A 144 Pax, 8 jinetes: 6 escudos + 2 arcos ganan siempre** (60 de 60 en dos semillas, frente a 50 de 60 con 4 + 4;
  +3,4 EE) y terminan unos 14 s antes (−6,7 EE). Los vivos no cambian (≈ 3 de 8 con cualquier mezcla 4+4 a 6+2): con
  6 escudos sobrevive uno de ellos y dos arqueros; con 4 escudos, casi solo los arqueros.
- 5 + 3 cae en medio sin destacar: no hay un pico entre 4 + 4 y 6 + 2. Todo escudos (8 + 0, F445) sigue siendo peor.

## Ronda 471 (F451): 6 escudos + 2 arcos montados contra 176 y 208 Pax (2026-12-07; `tools/torneo-data/t471/`; solo sim)

- **8 jinetes 6 + 2 dejan de ganar siempre por encima de 144 Pax**: 100 % a 144 (F447), 79 % a 176, 52 % a 208
  (n = 29 decisivas por fila). El techo en victorias sigue en 144 con cualquier composición probada.
- A 176, cuando gana, 6 + 2 termina antes que 4 + 4 y deja muchos menos Pax en pie; la diferencia en victorias no es
  significativa (control con 26 % de atascos, no mide).

## Ronda 430b (F455): 2.ª semilla de Rally 64 mixto contra GV con ajedrezado (2026-12-07; `tools/torneo-data/t430b/`; solo sim)

- Con otra semilla sale lo mismo: 64 de Rally ganan el 95 % a 100 de GV, el 68 % a 108, el 22 % a 116 y el 7 % a 120.
  Empate en ~111; con las dos semillas juntas (n = 60) **≈ 111 GV por cada 64 de Rally: ≈ 1,73×, confirmado**. Toda la
  serie contra GV tiene ya 2 semillas: 8 → 1,48×, 16 → 1,46×, 32 → 1,49×, 64 → 1,73×.

## Ronda 473 (F454): 6 escudos + 2 arcos montados contra 160 y 176 Pax (2026-12-07; `tools/torneo-data/t473/`; solo sim)

- **8 jinetes 6 + 2 ganan ≥ 80 % hasta 176 Pax** (2 semillas): 93 % a 160, 83 % a 176 (n = 59; 77 % si los atascos
  cuentan como derrota, así que 176 es el borde). Corrige la ronda 471: el techo en victorias de 6 + 2 es 176, no 144.
- Curva completa: 100 % (144) → 93 % (160) → 83 % (176) → 52 % (208). En vivos quedan 2,6 de 8 a 160 y 1,9 a 176.

## Ronda 476 (F460): el mixto a 8 en monte y bosque (2026-12-10; `tools/torneo-data/t476/`; solo sim)

- 8 con Rally completo siguen ganando a 8 individuales fuera del llano: bosque +12,6 pp de vida (igual que llano,
  +14,2), monte +8,2 pp (menos ventaja: la cresta corta la vista, las peleas duran 19 s en vez de 12 y la puntería de
  los dos bandos cae al 62 %). **La coordinación aguanta en terreno roto; en monte paga menos.**

## Ronda 480 (F464): el monte con 2.ª semilla (2026-12-10; `tools/torneo-data/t480/`; solo sim)

- Con dos semillas (n = 60) el monte queda claramente por debajo del llano: la ventaja del Rally completo baja de
  +14–17 pp de vida a +8–10 pp (−6,7 ± 2,2, −3,1 EE). **Tras una cresta la coordinación sigue ganando, pero paga la
  mitad**; la puntería de los dos bandos cae del 85 % al 62 % y las peleas duran el doble.

## Ronda 479 (F463): qué espera de las órdenes da la velocidad (2026-12-10; `tools/torneo-data/t479/`; solo sim)
- Espejo 100 v 100, n = 30 pareadas. Quitar `Leadership.responseDelay` (`ord:nodelay`) da ~2/3 de la rapidez de
  quitar las dos esperas: `ordT90` 4,3 → 2,2 s (avanzar) y 4,5 → 2,0 s (flanquear). Dar el primer paso al instante
  (`ord:now`) solo baja a 3,1–3,4 s y es lo que más sube el pico de tick (2,4–4,6× base); `nodelay` lo sube 1,85–2,9×.
- Nada cambia en el juego: quitar esperas lo decide David. Siguiente medida: acortar la espera en vez de quitarla.

## Ronda 484 (F468): el vado con 4 escudos + 4 arcos contra 40 vindicadores (2026-12-10; `tools/torneo-data/t484/`; solo sim)
- n = 30 pareadas. Con un río delante, 8 guardias que mantienen la línea terminan con 3,93 vivos de 8 frente a 3,10
  en llano (+0,83, z 4,1), más vida, menos daño recibido y la pelea en 56 s en vez de 100.
- El río no evita las ~4 bajas de siempre; quita las malas corridas del llano (15/30 perdían más de 4, y 1 la ganó el
  rojo). Soltar la línea en el río (`libre`) es igual en bajas y más rápido. Una semilla; nada cambia en el juego.

## Ronda 486 (F470): el vado, 2.ª semilla (2026-12-10; `tools/torneo-data/t486/`; solo sim)
- **Confirmado con 2 semillas** (n = 60 pareadas): 8 guardias (4 escudos + 4 arcos) que mantienen la línea detrás de
  un río contra 40 vindicadores terminan con +0,83 vivos de 8 más que en llano (z 5,9), +16,7 de vida, menos daño
  recibido y la pelea ~44 s más corta. La 2.ª semilla repite la 1.ª (+0,83, z 4,2).
- Regla de campo: si hay un río entre la línea y una horda cuerpo a cuerpo, defiéndelo; no salva las primeras bajas,
  evita las malas peleas (en llano 17/30 perdían más de la mitad, en río 2/30). Nada cambia en el juego.

## Ronda 490 (F474): ¿el grupo acorta la defensa del río? (2026-12-10; `tools/torneo-data/t490/`; solo sim)
- n = 30 pareadas, unida a la ronda 488 (n = 60, 2 semillas). Con un río delante, 8 guardias coordinados (Rally
  completo) acaban con 40 vindicadores ~28 s antes que los mismos guardias sin grupo (57 s frente a 86 s, z −4,8) y
  reciben menos daño (−9, z −3,5). En llano la diferencia es pequeña y no significativa (−7 s).
- Regla de campo: defender un río con la línea coordinada no salva más guardias que defenderlo sin ella (el río ya
  pone el techo), pero termina la pelea un tercio antes. Nada cambia en el juego.

## Ronda 489 (F473): el grupo en caballería, 2.ª semilla (2026-12-10; `tools/torneo-data/t489/`; solo sim)
- **Confirmado con 2 semillas** (n = 60 pareadas, unida a la ronda 487): 4 escudos + 4 arcos montados contra 112 Pax
  terminan con +0,53 vivos de 8 si van coordinados (Rally completo) que sin grupo (z 2,7), ~7 s antes y con menos daño
  recibido. Las bajas evitadas son los escudos cuerpo a cuerpo; los arcos sobreviven igual.
- La ventana de fuego da algo más de la mitad (57 %); el resto es otra pieza del grupo aún sin aislar. Nada cambia en
  el juego.

## Ronda 492 (F476): el grupo acorta solo en el agua (2026-12-10; `tools/torneo-data/t492/`; solo sim)
- **Confirmado con 3 semillas** (n = 90 pareadas, unida a las rondas 488 y 490): con un río delante, la línea
  coordinada acaba con 40 vindicadores ~29 s antes que sin grupo (z −5,9) y recibe menos daño (−12, z −4,5); en
  llano no cambia nada (−3 s, z −0,5). La diferencia entre terrenos es real (−26 s, z −3,4).
- Regla de campo: la coordinación del grupo rinde donde el enemigo llega escalonado (un vado); en campo abierto da
  igual. Nada cambia en el juego.

## Ronda 495 (F478): de qué pieza sale la ventaja del grupo cuerpo a cuerpo (2026-12-10; `tools/torneo-data/t495/`; solo sim)
- n = 30 pareadas por fila, 32 contra 32 cuerpo a cuerpo en las dos orientaciones. El grupo completo saca +23,5 pp de
  vida a uno sin grupo (3.ª semilla, igual que la ronda 437). Apagando solo la ventana del golpe (esperar a que el
  blanco salga de i-frames) la ventaja cae a 0,0; apagando el blanco compartido o la forma (formación, capitán,
  órdenes) no cambia nada.
- Regla de campo: en cuerpo a cuerpo de igual a igual, toda la ventaja de la coordinación es no gastar golpes en
  i-frames. Es la pieza a dar a las facciones enemigas. Nada cambia en el juego.

## Ronda 491 (F475): 600 por bando no cabe ni con las dos palancas (2026-12-11; `tools/torneo-data/t491/`; solo sim)
- n = 60 / 59 pareadas. Con freno de IA (`lod:ai:2:0`) y flechas que se borran a los 20 s, 500 por bando cumple 59/59
  (p99 42,4) y 600 solo 21/60 (p99 51,7); cada 100 por bando más cuestan ≈ 9 ms de p99. El 22/28 de la ronda 482 fue
  suerte del lote. Tope de la simulación sin jugador: 500 por bando. Nada cambia en el juego.

## Ronda 494 (F477): en el río, la ventaja del grupo es la ventana de golpe (2026-12-11; `tools/torneo-data/t494/`; solo sim)
- n = 30 pareadas, 8 Rally contra 40 vindicadores que cruzan un vado. El grupo completo acaba 31 s antes que uno sin
  grupo; apagando solo la ventana (no golpear a un blanco en i-frames) se pierden 27 s (87 %); el blanco compartido
  (+9 s) y la forma (+1 s) no se distinguen del ruido. Vivos y vida casi iguales: la ventana ahorra tiempo, no sangre.
- Regla de campo: igual que en el espejo cuerpo a cuerpo (ronda 495), la pieza que paga es la ventana. 1 semilla.
- **Ronda 498 (F482, 2.ª semilla 61900): confirmada.** Sin ventana +23 s (81 % del efecto); unión n = 60: +25,0 ± 5,3 s
  (z 4,7, 84 %). Blanco y forma, ruido. En el río, la coordinación que vale es no golpear a un blanco en i-frames.

## Ronda 497 (F481): montada, la ventaja del grupo también es la ventana de golpe (2026-12-15; `tools/torneo-data/t497/`; solo sim)
- n = 30 pareadas por fila, 4 escudos + 4 arcos montados contra 112 Pax. Unida a las rondas 487 y 489 (n = 90): el
  grupo completo vale +0,39 vivos de 8 sobre uno sin grupo (z 2,5), y apagar solo la ventana (no golpear a un blanco
  en i-frames) quita +0,34 (87 %). Apagar el blanco compartido o la forma (formación, capitán, órdenes) no quita nada;
  en esta semilla hasta dejan más escudos vivos (z −2,2, sin confirmar).
- Regla de campo: en las tres peleas medidas (río, espejo cuerpo a cuerpo, caballería contra Pax) la coordinación que
  paga es la ventana de golpe. Nada cambia en el juego.

## Ronda 503 (F489): los arqueros montados no deben girar en círculo; parados en su banda viven más (2026-12-15; `tools/torneo-data/r503/`; solo sim)

8 arqueros montados, `rider:ring` (girar +25° a galope alrededor del blanco dentro de la banda) contra `rider:kite`
(el juego: pararse en la banda y disparar), n = 30 pareadas, seed 63100. Contra 80 vindicadores el anillo pierde 2,47
vivos de 8 (z −5,3; victorias 77 → 20 %, 38 % menos flechas); contra 32 Pax pierde 1,17 (z −5,9; daño recibido ×6).
Contra 8 guardias a pie con espada los dos ganan siempre sin bajas; el anillo recibe menos daño pero tarda más. Regla
de campo: el círculo cántabro tal cual no paga; `riderKite` sigue siendo lo correcto. Fidelidad del anillo sin medir
directamente (`ring:in` no se exporta).

## Ronda 509 (F496): espadas frente a escudos en la aldea contra Pax con armas (2026-12-15; `tools/torneo-data/t509-aldea-tabla/`; solo sim)

- 8 guardias en la aldea del juego contra 8, 10, 20 y 28 Pax con armas de fuego, n = 30 por fila. Con espada sola se
  gana 28 / 10 / 0 / 2 %; con escudo y espada 100 / 97 / 100 / 88 %; 4 escudos + 4 arcos 100 / 100 / 90 / 83 % (más
  rápido y con más vivos a 8–10 Pax, algo peor a 28). Regla de campo: contra tiradores en la aldea el escudo no es
  opcional; sin él 8 guardias pierden incluso contra 8 Pax.
- Para el modelo sin entidades: "cuerpo a cuerpo" con y sin escudo no es la misma clase; la tabla de aldea prudente
  aún promete de más (F496 NO).

## Ronda F499: la casa a 16 bloques sigue salvando con los defectos de diciembre (2026-12-15; `tools/torneo-data/F499/`; solo sim)

- 8 guardias contra 80 en campo abierto con una casa con puerta a 16 bloques, n = 30 pareadas, 3.ª semilla. Retirarse a
  la casa desde el segundo 0 deja **5,6 de 8 vivos** (nadie muere dentro); pelear deja 0,8. Diferencia +4,8 (16 EE).
  Con tres semillas (n = 90): casa ≈ 5,2 vivos, pelear ≈ 1,0.
- La orden a los 15 s sigue sin servir (0,5 vivos, peor que pelear por 0,3, ruido): la retirada se ordena antes del
  contacto o no se ordena.

## Ronda F502: 6 arqueros siguen bastando contra Ignis con los defectos de diciembre (2026-12-15; `tools/torneo-data/F502/`; solo sim)

| arqueros netherita+ | n | victoria | vivos/N | segundos |
|---|---|---|---|---|
| 4 | 30 | 97 % | 0,66 | 100 |
| 6 | 30 | 100 % | **0,78** | 85 |
| 8 | 30 | 100 % | 0,81 | 81 |

- Igual que F307 (0,58 / 0,74 / 0,84): sin deriva. Con dos semillas (n = 60): 6 arqueros bastan contra Ignis.
- Lo que mata es `flame_strike`; 4 arqueros ganan casi siempre pero pierden un tercio.

## Ronda F508: el paquete de #5 junto no se estorba (2026-12-15; `tools/torneo-data/t508paq/`; solo sim)

Paquete = `standoff:stale` + `arrows:game` + `hold:firm` + `retreat:deaf`, contra los defectos de hoy, n = 30 pareadas, seed 66500.

| escenario | métrica | defectos | paquete |
|---|---|---|---|
| MANTENER 16 contra 64 | `holdIn` (en su puesto) | 0,09 | **0,32** |
| MANTENER 100 contra 400 | `holdIn` | 0,03 | **0,35** (y +2,3 vivos) |
| salida de 4 contra 8 saqueadores, retirada | vuelven los 4 | 27 % | **60 %** |
| aldea dura, 4 escudos + 4 arcos contra 32 Pax | victoria estricta | 50 % | **80 %** (−1,3 vivos) |

- Cada regla paga lo mismo que medida sola; ninguna anula a otra. Coste: +0,27 ms/tick a 100 guardias.
- No está en el juego: espera a que David levante la regla de la escolta.

## Ronda F509: el paquete de #5 fuera de su contexto no daña (2026-12-15; `tools/torneo-data/t509-paq-*`; solo sim)

Mismo paquete que F508, en tres escenarios que no están en la suite; seed 66900, pareado.

| escenario | métrica | defectos | paquete |
|---|---|---|---|
| aldea del juego, 8 guardias | victoria estricta | 73 % | **100 %** (−42 s, vivos iguales) |
| caballería mixta contra 112 Pax | vivos de 8 | 4,45 | 4,28 (−0,6 EE, sin diferencia) |
| Ignis con 6 arcos | vivos de 6 | 4,64 | 4,61 (−0,1 EE, sin diferencia) |

- Borrar flechas (`arrows:game`) no quita daño al jefe ni a la caballería; en la aldea `standoff:stale` suelta los empates.
- Ignis con otra semilla (F536, seed 73900, 30 pares): igual. Unidas las dos semillas (n = 58), vivos −0,03 (−0,2 EE) y
  vida del jefe a 60 s +3,4 (+0,9 EE): sin diferencia.
- Aldea con otra semilla (F538, seed 74100, 30 pares): base 93 % estricta, paquete 100 %, vivos +0,30 (+1,0 EE). Unidas
  las dos semillas (n = 60): estricta 83 → 100 % (+3,4 EE), vivos +0,20 (+1,0 EE), −27 s.
- No está en el juego: espera a que David levante la regla de la escolta.

## Ronda F530: el paquete de #5 tampoco daña las armas en abierto ni la retirada a la casa (2026-12-16; `tools/torneo-data/t530/`; solo sim)

Mismo paquete que F509, en las filas de O1 y O3; seed 72300, n = 30 pareadas.

| escenario | métrica | defectos | paquete |
|---|---|---|---|
| 8 arcos contra 48 Pax | victoria / vivos de 8 | 97 % / 4,80 | 93 % / 4,80 (−0,6 EE, sin diferencia) |
| retirada a la casa | vivos de 8 | 5,37 | 5,53 (+0,5 EE) |
| casa − pelear | ventaja en vivos | +4,47 | +4,60 |

- En la casa casi no se dispara, así que borrar flechas no actúa allí; donde sí actúa no quita nada.
- No está en el juego: espera a que David levante la regla de la escolta.

## Ronda F510: la 2.ª orden a guardias sueltos se perdía por la versión de la directiva (2026-12-16; `tools/torneo-data/t510-cadena-fresh/`; solo sim)

Cadena AVANZAR → MANTENER_LINEA → RETIRARSE → AVANZAR → MANTENER_LINEA a un grupo suelto; `ord:fresh` borra lo aplicado
al desatar la unidad suelta. Seed 67100, n = 30 pareadas.

| fila | órdenes 2–5 cumplidas a 10 s, defectos | con `ord:fresh` |
|---|---|---|
| calma 16 / 64 | 0–3 % | **93–100 %** |
| pelea 16 / 64 | 0–41 % | 61–97 % (MANTENER_LINEA la más baja; `noPath` / `slow`) |

- Confirmado el mecanismo: la orden nueva sale con versión 1 y el guardia la descarta porque ya aplicó una más alta con
  la misma clave `adhoc#…`. Primera orden y vivos sin cambio.
- No está en el juego: es arreglo que el jugador nota (decisión de David) y falta un 2.º lote con otra semilla.
- F514 (2.º lote, seed 68100, `tools/torneo-data/t514-cadena-fresh/`): **confirmado** con otra semilla; órdenes 2–5
  en calma 93,5–99,9 % (unión n = 60: 93,4–100 %). En pelea las MANTENER_LINEA siguen en 49–75 % (`noPath` / `slow`).
  Sigue sin estar en el juego: va a la lista de David (#5) como arreglo por defecto.
- F521 (escala, seed 69900, `tools/torneo-data/t521-cadena-escala/`): **se rompe con N**. Con `ord:fresh` en calma,
  128 guardias quedan en el borde (órdenes 2–5 89,7–100 %) y 256 no llegan en las dos MANTENER_LINEA (74 / 80 %);
  RETIRARSE y AVANZAR siguen en 98–100 %. Es sobre todo cola lenta (`slow`), con `noPath` creciendo con N. A 256 el
  arreglo casi dobla la media de Rally por tick (+0,65 ms). Para 100 guardias vale; por encima, pendiente de Fable.

## Ronda F515: con escuadra la cadena de órdenes ya se cumple (2026-12-16; `tools/torneo-data/r515/`; solo sim)

Misma cadena de F510 con los 16 azules en una escuadra con nombre (`ord:squad`). Seed 68300, n = 30 pareadas.

| fila | órdenes 2–5 a 10 s, guardias sueltos | en escuadra |
|---|---|---|
| calma 16 | 0–4 % | **94–100 %** |
| pelea 16 | 0–48 % | 56–91 % (`noPath` / `slow`, ya sin `noDest`) |

- Confirmado: el fallo de la 2.ª orden es solo de la clave suelta `adhoc#…`; con escuadra la clave es la de la unidad y
  la orden llega. El arreglo de F510 cubre el único caso que falla. `ord:fresh` con escuadra no cambia nada.

## Ronda F512: el salto de la escuadra a una sola amenaza prioritaria hunde al rango 5 contra guardias (2026-12-16; `tools/torneo-data/t512-prio-2/`, `t511/`; solo sim)

Espejo 15 contra 15 netherita, rojo rango 0. Dos semillas (67300, 67700), n = 60 pareadas.

| azul | victorias | Ē |
|---|---|---|
| rango 0 | 33/60 | +0,01 |
| rango 5 (defecto) | 1/60 | −0,39 |
| rango 5 con `off:rankPriority` | **60/60** | **+0,41** |

- Confirmado: sin el salto, menos concentración sobre un blanco (`tgtTop` 0,56 → 0,36), menos daño en i-frames (34 → 15)
  y menos fuego amigo (10,8 → 6,5).
- En la prueba de David (15 diamante coordinados contra 20 netherita) quitarlo apenas cambia: Ē −0,68 → −0,63 (+2,0 EE),
  siguen muriendo los 15.
- No está en el juego: contra mobs ([[F513]]) el escenario estaba en el techo y no dice si el salto paga; y cambiar cómo
  eligen blanco los veteranos lo decide David.

## Ronda F522: quitar el salto a la amenaza prioritaria no daña a los veteranos en la suite (2026-12-16; `tools/torneo-data/t522/`; solo sim)

Las 36 filas de la regresión con el azul a rango 5, con y sin el salto (`off:rankPriority`), 8 semillas pareadas.

- Confirmado (n = 8 por fila): sin el salto ninguna fila empeora más allá de 2,5 EE (0 de 68 pares fila×métrica). El
  salto actúa en 26 de las 36 filas (esqueletos, creepers, olas, escolta, testudo, tiradores).
- Sigue sin estar en el juego: lo decide David (cambia cómo eligen blanco los veteranos).
- Aviso por confirmar: a rango 5, con o sin salto, las filas cuerpo a cuerpo caen frente al rango 1 del mismo día
  (esqueleto-mele 7/8 → 0/8, zombi-escudo 6/8 → 1–2/8); las de arco y línea no.

## Ronda F523: el rango 5 se hunde en cuerpo a cuerpo por `AdvancedCore` (2026-12-16; `tools/torneo-data/t523/`; solo sim)

Rangos 1–5 con el mismo equipo en 4 filas de la suite (n = 30 pareadas, seed 70300). Rangos 1–4 iguales salvo
esqueleto-mele, que cae poco a poco desde r3 (vivos 7,3 → 6,0 → 4,4). En r5 caen las 4 filas (vivos −2 a −6 de 8,
3–17 EE): esqueleto-mele 29/30 → 0/30, zombi-escudo 30/30 → 2/30. Solo en r5 hay decisiones de `AdvancedCore` y
retiradas `OUTNUMBERED` (47 por corrida). Causa candidata, sin probar: la retirada por inferioridad del paso 4 de
`AdvancedCore`. Hasta medirlo, no conviene llevar guardias de rango 5 contra hordas cuerpo a cuerpo.

## Ronda F524: la retirada por inferioridad de `AdvancedCore` es lo que hunde al rango 5 (2026-12-16; `tools/torneo-data/t524/`; solo sim)

Mismas 4 filas cuerpo a cuerpo, r1 / r5 / r5 con `off:outnumbered` (n = 30 pareadas, seed 70500). Apagar solo el
paso 4 de `AdvancedCore` (retirarse si hay 3 enemigos por aliado cerca) devuelve al veterano al nivel del novato o
por encima: esqueleto-mele 2/30 → 27/30, zombi-escudo 6/30 → 29/30, vivos +2,6 a +5,3 de 8 (5–11 EE) en 4/4 filas.
Hasta que se arregle esa regla en el juego, no conviene llevar guardias de rango 5 contra hordas cuerpo a cuerpo.


## Ronda F526: "herido" en la retirada por inferioridad, 2.ª semilla y filas a distancia (2026-12-16; `tools/torneo-data/t526/`; solo sim)

Rango 5, n = 30 pareadas, seed 71100. Con `outnum:hurt` el veterano vuelve a ganar en las 4 filas cuerpo a cuerpo
(vivos +2,1 a +5,9 de 8 frente a hoy, 3,5–20,9 EE), igual que con la regla apagada (≤ 1,1 EE en las 8 filas).
A distancia la regla de hoy solo estorba en esqueleto-arco (−0,5 vivos, +5,7 s) y "herido" lo arregla; zombi-arco,
línea y creeper no discriminan. **Confirmado con 2 semillas (F525 + F526)**; frente a apagarla, la regla no aporta
nada medible. No está en el juego (decide David).

## Ronda F525: exigir "herido" a la retirada por inferioridad salva al rango 5 (2026-12-16; `tools/torneo-data/t525/`; solo sim)

Mismas 4 filas cuerpo a cuerpo a rango 5 (n = 30 pareadas, seed 70700). Si el paso 4 de `AdvancedCore` solo retira al
veterano desbordado **y con menos de la mitad de vida** (`outnum:hurt`), gana como con la regla apagada (vivos +2,7 a
+5,7 de 8 frente a hoy, 5,6–14,2 EE; igual que el techo, ≤ 0,5 EE) y la regla sigue actuando a veces (25 retiradas en
120 corridas, frente a 5933). Exigir "solo" (`outnum:alone`) nunca dispara: equivale a apagarla. Primer lote; falta
2.ª semilla y filas a distancia. No está en el juego (decide David).

## Ronda 518 (F518): 475 por bando con el bucle de flechas del juego (2026-12-16; `tools/torneo-data/t518/`; solo sim)

- Sin mods y sin jugador, 475 contra 475: sin quitar flechas cumple 20 de 42 corridas (p99 51,3 ms); con el bucle de
  juego (`arrows:game`, flechas clavadas fuera a los 5 s) cumple **42 de 42** (p99 41,3, peor 49,5), igual que con
  `arrows:ttl:100`. **Confirmado (solo sim, n = 42 pareadas): el tope sube a 475 por bando**; 500 sigue sin cumplir
  (F501). En el juego el bucle existe apagado hasta que David lo encienda.

## Ronda F527: veteranos de rango 5 en la aldea y en la caballería (2026-12-16; `tools/torneo-data/t527/`; solo sim)

Rango 5, n = 30 pareadas, seed 71500. La retirada por inferioridad actúa en las dos bases (21 y 13 por corrida).
En la caballería les cuesta: apagarla da +0,97 vivos de 8 (2,7 EE) y 11 s menos; con "herido" (`outnum:hurt`) se
recupera igual. En la aldea apagarla no cambia nada medible, pero "herido" gana más (victoria estricta 70 → 97 %,
+0,77 vivos, 2,6 EE; una semilla). **Confirmado: "herido" no pierde frente a apagar en ninguna base.** No está en el
juego (decide David).

## Ronda F532: 2.ª semilla de veteranos en aldea y caballería (2026-12-16; `tools/torneo-data/t532/`; solo sim)

Rango 5, seed 72700, unida a F527 (n = 60, dos semillas). **Confirmado: con "herido" (`outnum:hurt`) la retirada por
inferioridad deja de costar en la caballería (+1,10 vivos de 8, 4,6 EE) y en la aldea (+0,65 vivos, 2,8 EE; victoria
estricta 68 → 92 %).** Que "herido" gane incluso a apagar la regla en la aldea no se repitió (1,3 EE): fue de una
semilla. No está en el juego (decide David).

## Ronda F541: la capa de grupo en mazmorra, 4.ª semilla con las reglas de hoy (2026-12-16; `tools/torneo-data/F541/`; solo sim)

- Con `quickRetarget`, `meleeSync` y lo demás ya en juego, la cifra no se movió: contra 14 vindicadores en la cabaña
  subterránea la coordinación de grupo devuelve 1,2 escudos más de 4 y unos 18 puntos más de vida (cuatro semillas,
  n = 120). **Confirmado.** Contra 16 sigue en techo: casi no vuelve ningún escudo en ningún brazo.

## Rondas F529, F534, F538, F540: segundas semillas del 16-dic (2026-12-16; `tools/torneo-data/t529-*`, `t534-*`, `t538-*`, `t540-*`; solo sim)

- **475 por bando, confirmado con dos semillas** (F518 + F529): con el bucle de flechas del juego cumple 84 de 85
  corridas (p99 ≈ 41,5 ms); sin quitar flechas, 30 de 85. 500 sigue sin cumplir (F501).
- **El paquete de #5 no daña con dos semillas** en arqueros contra 48 Pax, refugio en casa, aldea del juego y caballería
  a 112 Pax (F530 + F534, F509 + F538). En la aldea gana más claro (estricta 83 → 100 %).
- **Guardias completos contra individuales en igualdad, cuerpo a cuerpo hierro: 32 completos empatan con 36
  individuales** (F540, medido; antes interpolado en F302). La coordinación vale ≈ 1,12× (~4 guardias de 32).

## Ronda 543 (F543): Rally 8 contra GV sin sesgo de arco, a 12 / 14 / 16 (2026-12-16; `tools/torneo-data/t543-equivale-gv-sinsesgo/`; solo sim)

- Con la misma flecha que GV, 8 arqueros de Rally empatan con ≈ 14 arqueros de GV (a 12 ganan el 82 %, a 14 el 47 %,
  a 16 el 28 %): factor ≈ 1,8×.
- En mixto (mitad arcos, mitad espadas) el empate está en 12 GV (50 %); a 14 Rally pierde casi siempre (5 %): ≈ 1,5×.
- Confirma la ronda 394 con más corridas y otra semilla. Ninguna familia llega a 2× a esta escala.
- Ronda 545 (F545, seed 75500): la misma cifra con una segunda semilla en todas las filas. Uniendo las dos (60 por
  fila): arcos empatan a ≈ 14,5 GV (≈ 1,8×), mixto a 12 (≈ 1,5×), y el mixto a 14 vuelve a perder casi siempre.

## Ronda 546 (F546): MANTENER_LINEA a 128 / 256 — ancla, reparto de huecos y plan (2026-12-16; `tools/torneo-data/t546-huecos/`; solo sim)

- Confirmado (n = 30 pareadas, seed 75700): la caída de MANTENER_LINEA con N que midió F521 era sobre todo **medida de
  la sim**: anclar la línea en un guardia cualquiera en vez del centro del grupo (como hace el juego) la desplazaba
  medio ancho. Con el centro: 97,8 / 96,3 % a 128 y 95,1 % (orden 2) a 256; desaparecen las corridas bimodales.
- Queda un fallo real: la **2.ª MANTENER tras AVANZAR a 256**, solo arqueros (42 %), con el hueco a ~7 bloques y
  `noPath` alto. Es del camino al puesto, no del reparto.
- Repartir los huecos por posición lateral dentro de la fila **no** ayuda (−8 pp sin ancla centrada, 0 con ella).
- Calcular el plan una vez por directiva no cambia ningún hueco y baja Rally (ticks > 5 ms −46 %, media −33 %).
- Obedecer a 256 en calma cuesta ≈ +15 ms de p99 del servidor (el camino de quien ahora sí se mueve).
- Ronda 548 (F548, seed 76100): **confirmado con una 2.ª semilla**. Con el centro, la orden 2 a 256 da 95,4 % (base
  68,8; unión de las dos semillas 95,2 %). La 2.ª MANTENER tras AVANZAR sigue fallando en los arqueros (48 %).
- Con el ancla centrada, calcular el plan una vez por directiva (`slots:plan`) quita el 55 % de los ticks de Rally
  > 5 ms y el 31 % de su media a 256, sin cambiar ningún hueco (±1 pp). Solo sim hasta su regresión aparte.

## Ronda 550 (F550): caballería en su techo con el paquete de seis (2026-12-17; `tools/torneo-data/t550/`; solo sim)

- 4 escudos + 4 arcos montados contra 112 y 144 Pax, con y sin el paquete de #5 (seed 76700, n = 30 pareadas).
- **El paquete no daña la caballería**: a 112 igual (4,23 contra 4,17 vivos, 100 %); a 144 −0,47 vivos (−1,56 EE,
  todo en los arqueros), bajo el umbral. Los defectos de hoy siguen aguantando 112 Pax (100 % / 4,17 de 8).
- **Confirmado con 2.ª semilla (F555, seed 77900, `tools/torneo-data/F555/`)**: a 144 Pax `paq − def` = −0,13 vivos
  (−0,39 EE); unión n = 60 −0,30 ± 0,22 (−1,34 EE). La tendencia en los arqueros era ruido: el paquete no toca el techo.

## Ronda 562 (F562): RETIRARSE en plena pelea, repliegue peleando contra huida (2026-12-18; `tools/torneo-data/t562/`; solo sim)

- Cadena de 5 órdenes, 128 guardias contra ~860 zombis, n = 30 por brazo, seed 79700 pareada.
- Confirmado en sim: con `retreat:flee` la infantería cumple la RETIRARSE a +10 s en 99,8 % (contra 81,2 % del
  repliegue peleando de hoy) y en 3,4 s en lugar de 9,6 s, sin perder guardias. `retreat:deaf` encima no añade nada
  medible.
- Precio: la orden siguiente (AVANZAR) tarda más porque los guardias están 15 m más atrás (cumple a +10 s 93 % contra
  99 %), y el grupo hace 19 % menos daño en la pelea (sin cambio en enemigos vivos al final). No es valor por defecto.
- 2.º lote (F563, seed 79800; `tools/torneo-data/t563/`): se repite. RETIRARSE con huida cumple a +10 s en 99,8 %
  (repliegue peleando 85,7 %); unión n = 60, +16 pp. La orden siguiente tarda ~5 s más porque hay ~16 m más que
  andar (≈ 3,3 m/s, paso de marcha) y no aparece ningún "sin camino": obedecen, solo están más lejos.

## Ronda 564 (F564): el paquete aprobado pasa a valor por defecto del juego (2026-12-18; `tools/torneo-data/t564/`)

- Encendido por defecto, sin etiquetas: soltar el stand-off rancio (`standoffStale`), mantener firme (`holdFirm`),
  retirada sorda (`retreatDeaf`), "superados en número" solo si hay heridas (`outnumberedNeedsHurt`), flechas clavadas
  fuera a los 5 s (`arrowTtlTicks` = 100), órdenes ad hoc frescas (`freshAdhocOrders`), plan de huecos (`slotPlan`) y
  ancla ajustada al grupo cuando no se marca punto (`anchorFit`, en calma y sin avance).
- Regresión 0 rojas de 73. Cadena de 5 órdenes a 256 sin marca: todas ≥ 96 %. Aldea dura: 88 % (n = 8).
- Cada una se apaga con su clave de config; en la sim, `off:<clave>`.

## Rondas 567–574 (F567, F571, F572, F574): arma, órdenes, aldea y culata con los valores del juego (2026-12-18; `tools/torneo-data/t567-arma/`, `t571-espera/`, `t572-o2juego/`, `t574-culata/`)

- **Arma de otro mod en el guardia propio** (`[combat] weaponOnHit`, por defecto): la espada de plata mata zombis 1,4 s
  antes (de 9,5 a 8,0 s); con la espada de hielo el blanco queda congelado y el grupo recibe la mitad de daño (57 → 22)
  y vuelve con 1,2 guardias más de 8. La espada de rayo del dragonacero queda excluida (con su efecto empeoraba).
- **Las órdenes del jugador arrancan antes** (`[orders] leaderWait` = stagger 10): a 100 guardias, AVANZAR llega al
  90 % en 2,5 s en lugar de 4,2 s, sin perder vivos (suben). Precio: pico de tick ~5 ms al dar FLANQUEAR.
- **Aldea con pistoleros** con los valores del juego: soltar el stand-off rancio por la clave da lo mismo que la
  etiqueta (O2 duro 97 % / 83 % estricta, a cambio de ~1 arquero de 8 en s4a4); aldea de 16 Pax 100 % / 86 % vivos.
- **Culatazo** contra vindicadores: dos lotes (n = 60) dan +1,9 guardias vivos de 8 y +23 pp de victoria. Desde F579
  es valor por defecto (`[combat] gunButt` = true; regresión 0 rojas de 73): el pistolero propio golpea con la culata
  cuando tiene al enemigo encima, sin tocar la config.

## Rondas 580–581 (F580, F581): las cuatro órdenes a 100 y el camello (2026-12-19; `tools/torneo-data/20261218-203026-t580-ordenes/`, `20261218-203105-t581-camello/`)

- **Las cuatro órdenes responden en menos de 3 s a 100 guardias** con los valores del juego: el 90 % ha girado y va a
  los 2,3 s (AVANZAR, FLANQUEAR), 2,65 s (RETIRARSE) y 2,1 s (MANTENER LA LÍNEA). Con 16 guardias, RETIRARSE ya
  llega siempre al 90 % (antes fallaba la mitad de las veces).
- **Camello (solo sim, etiqueta `mount:camel`)**: un guardia sobre camello llega a la pelea y pelea; contra 32 Pax, 4
  escudos + 4 arcos montados vuelven con 7,8 de 8 (caballo 7,2; a pie 6,3). El camello baja y sube al jinete mucho
  más (×5). No es todavía algo del juego: la sim es la que monta el camello.
- **Camello confirmado con una 2.ª semilla (F593, `tools/torneo-data/20261219-042428-t581-camello/`)**: en 60 peleas
  por brazo vuelven 7,8 de 8 en camello, 7,2 a caballo y 6,2 a pie; el camello recibe la mitad de daño que el caballo.
  El servidor va algo más cargado con camellos (p99 ~12-14 ms frente a ~5-7 con caballos), pero no por Rally.
- **Confirmado con una 2.ª semilla (F592, `tools/torneo-data/20261219-035910-t580-ordenes/`)**: en 60 peleas por orden,
  la típica responde en 2,4 s (AVANZAR, FLANQUEAR), 2,6 s (RETIRARSE) y 2,2 s (MANTENER). RETIRARSE es la única que
  a veces pasa de 3 s (1 de cada 5 peleas, hasta ~4 s).

## Rondas 583 y 587 (F583, F587): guardias contra guardias con plan (2026-12-19; `tools/torneo-data/t583/`, `t587/`; solo sim)

- **15 guardias de diamante vencen a 20 de netherite si el rojo llega en dos tandas** (10 y, 8 s después, otros 10):
  58 de 60 victorias en dos semillas, con ~5 de 15 azules vivos. Todos a la vez, el azul pierde siempre (quedan ~14
  rojos). Hoy esa llegada por tandas la pone la sim; ninguna orden azul la provoca todavía.
- Esperar en línea y dejar que el rojo marche 40 bloques bajo las flechas mata a la mitad de los rojos, pero el azul
  pierde igual (0 de 60).

## Ronda 589 (F589): cuánta separación entre tandas basta (2026-12-19; `tools/torneo-data/t589/`; solo sim)

- Mismos 15 diamante contra 20 netherite en dos tandas de 10: con 2 s entre tandas el azul gana 17 %, con 4 s 57 %,
  con **6 s 83 %** y con 8 s 93 % (n = 30 cada una). Desde 6 s gana con claridad.
- La regla práctica: el azul gana si, cuando llega la 2.ª tanda, quedan ≲ 4-5 rojos de la 1.ª en pie.

## Ronda 591 (F591): la separación entre tandas, 2.ª semilla (2026-12-19; `tools/torneo-data/t591/`; solo sim)

- Mismo duelo (15 diamante contra 20 netherite en dos tandas de 10), otra semilla: con 4 s el azul gana 37 %, con 5 s
  77 %, con 6 s 77 % y con 7 s 83 %. Uniendo con la ronda 589, a 6 s gana el 80 % de 60 peleas.
- Regla práctica confirmada: hacen falta **6 s** entre tandas (5 s casi siempre basta), o lo que es lo mismo, que
  queden ≤ 4-5 rojos de la 1.ª tanda cuando llega la 2.ª.

## Ronda 590 (F590): O1, O3 y O6 con los valores del juego tras F564 (2026-12-19; `tools/torneo-data/F590/`; solo sim)

- Sin etiquetas, el paquete de #5 ya por defecto llega a la sim (`arrowsCulled` > 0 en todas las filas con arcos) y
  ninguna cifra empeora: pax48 93 % / 4,83 vivos de 8, Ignis a6 100 % / 0,79 y a8 100 % / 0,77 vivos/N.
- Refugiarse en casa sigue siendo lo mejor contra 80: 6,87 vivos de 8 frente a 0,83 peleando (+6,0). En casa hoy salen
  +1,5 vivos más que el 16-dic en los dos brazos; falta un 2.º lote para darlo por cifra.

## Ronda 594 (F594): la mejora en casa, 2.ª semilla (2026-12-19; `tools/torneo-data/F594/`; solo sim)

- Confirmado en dos semillas (72300 y 73300, n = 60 pareadas con F530/F534): retirarse a la casa con puerta salva hoy
  **7,18 de 8** (antes 5,37; +1,82, 8,6 EE), frente a 0,87 peleando. Entran los mismos (`refugeBlueIn` 0,67): la
  ganancia es menos daño recibido (rojo −49) y más vida. Peleando no cambia. La causa está entre ee3b9ae4 y aa7be257
  y no está identificada.

## Ronda 597 (F597): de dónde viene la mejora en casa (2026-12-19; `tools/torneo-data/t597/`; solo sim)

- Confirmado (n = 30 pareadas, seed 72300): la mejora de la retirada a la casa es de `[orders] leaderWait` ([[F571]]:
  el puesto ya no espera el retraso del líder). Quitándolo, la casa vuelve a 5,47 de 8 (hoy 6,77; +1,30, 4,6 EE) y el
  rojo hace +36 de daño; el líder muere en 77 % de las peleas frente a 20 %. `weaponOnHit` no influye (−0,23, −0,7 EE).

## Ronda 606 (F606): HUIR, la orden del jugador, salva lo mismo que la etiqueta (2026-12-19; `tools/torneo-data/t606/`; solo sim)

- Confirmado (n = 30 pareadas, seed 72300): contra 80 vindicadores, la orden **HUIR** lleva a la línea a la casa y salva
  **6,87 de 8** frente a 7,13 con RETIRARSE + `retreat:flee` (−0,27, 0,8 EE): la cifra de O3 es la del juego.
- El RETIRARSE del juego (repliegue peleando) no llega nunca a la casa y salva 1,10 de 8, lo mismo que pelear: contra
  una horda cuerpo a cuerpo que te alcanza, la orden que salva es HUIR, no RETIRARSE.

## Ronda 596 (F596): la aldea con los valores del juego, 2.ª semilla (2026-12-19; `tools/torneo-data/t596-o2juego/`; solo sim)

- Confirmado en dos semillas (81100 y 83000, n = 60): con los valores del juego (`standoffStale` por clave), 8 guardias
  limpian la aldea de 16 Pax el **100 %** con 6,93 vivos; contra 32 Pax ganan e4a4 93 % (4,27 vivos) y s4a4 82 %
  (3,77). Soltar el stand-off tras ~10 s sin ver al enemigo convierte asedios agotados en victorias (+32 a +43 pp) a
  cambio de ~1 arquero de 8 en s4a4 (−1,25, 3,9 EE): mueren cruzando la calle hacia los pistoleros.

## Ronda 601 (F601): la moral que actúa, quiebre por confianza y bajas (2026-12-19; `tools/torneo-data/t601/`; solo sim)

- Etiqueta `morale:conf:<w>`: un bando de guardias quiebra cuando `q = c − w·fN` < 0,30 dos segundos seguidos (con
  ≥ 20 % de vida perdida); los rango ≥ 3 nunca rompen. Nada a defecto (la moral es decisión de David).
- `p-linea40` (20 reclutas rojos contra 15 veteranos con plan): w = 0,75 quiebra al rojo en 16/30 con 13 de 20 vivos;
  Ē −0,34 → −0,06 (4,6 EE), pero acaba en empate (0 victorias azules): nadie persigue al roto. w = 0,5 casi no actúa.
- Rojo por partes (`g6`): la 1.ª tanda quiebra siempre y el azul gana 100 % (83 % sin moral).
- Precio (`pax48`, 8 reclutas contra 48 pistoleros): w = 0,75 rompe a los reclutas en 7/30 y **mueren todos** en las
  7 (93 → 77 % de victorias). Contra armas de fuego, huir sin destino es peor que aguantar.

## Ronda 603 (F603): el anillo que se para a disparar vale lo mismo que el `kite` (2026-12-19; `tools/torneo-data/t603/`; solo sim)

- 8 arqueros montados, n = 30 pareadas (seed 83800). El anillo a galope (`rider:ring`) pierde porque casi no dispara
  (0,63 × las flechas de `kite`; −2,7 vivos contra 80 vindicadores, −1,2 contra 32 pistoleros: réplica de F489).
- Alternar 40 ticks parado disparando y 20 ticks de giro (`rider:ringStop`) recupera las flechas (0,97 × `kite`) y los
  vivos (−0,2 y −0,3 frente a `kite`, sin significación), pero pierde algo más de caballos (+1,1 por pelea contra masas).
- Regla de campo: el jinete arquero gana disparando parado; moverse en la banda solo es gratis si no le quita disparos.
  Sigue `kite` como juego; el círculo con parada queda como opción visible si David la quiere.

## Ronda 604 (F604): el empate tras el quiebre es real (2026-12-19; `tools/torneo-data/t604/`; solo sim)

Con `morale:conf:0.75` y sin el detector `stuck` (tope 180 s), el rojo de D-0036 quiebra en 12/30 y esas 12 peleas
quedan congeladas desde los ~30 s hasta el tope: nadie muere, el azul en `hold:firm` no persigue (0 m) y el rojo roto no
vuelve. Quebrar al enemigo no basta para ganar: hace falta una orden que remate al roto. Pendiente de diseño (Fable).

## Ronda 610 (F610): RETIRARSE no se distingue de PELEAR contra vindicadores (2026-12-19; `tools/torneo-data/t610-donde/`; solo sim)

- Confirmado (n = 30 pareadas por fila, seed 73300; línea de 8 con casa a 16 bloques): con 16, 32 y 80 vindicadores,
  el repliegue peleando (RETIRARSE) salva lo mismo que pelear (5,47 / 4,17 / 1,03 frente a 5,43 / 3,57 / 1,07 de 8) y
  con 80 mata 14 rojos menos.
- HUIR salva ~7 de 8 en los tres tamaños (7,23 / 7,03 / 7,03) pero no mata a nadie (empate). Con 80, HUIR del juego
  queda en 6,95 de 8 (n = 60, dos semillas).
- Para el jugador: contra 16–32 cuerpo a cuerpo, pelear gana a costa de 2–3 guardias más que huir; contra 80, solo HUIR
  salva. RETIRARSE, tal como está, no añade nada en ninguno de los tres.

## Ronda 612 (F612): el enemigo quebrado era invisible; si sigue siendo blanco, la línea lo remata (2026-12-20; `tools/torneo-data/t612/`; solo sim)

Mismo escenario que F604 (moral m75, sin `stuck`, seed 83600, n = 30). Con `rout:target` el guardia enemigo roto sigue
siendo blanco de la postura AGRESIVA: en las corridas con quiebre el azul gana 18/20 (control 0/20, todas al tope) y
quedan 0,1 rojos vivos frente a 9,1; Ē +0,30 frente a −0,02. Rematan los arcos desde la línea (muertes rojas por flecha
18,5 frente a 9,4), sin abandonar `MANTENER_LINEA`. Con la unidad y AVANZAR@15 encima: 26/30, Ē +0,75. Solo sim: la
versión del juego (memoria de hostilidad) y el valor por defecto quedan pendientes; la moral es de David.

## Ronda 613 (F613): rematar al roto también con la regla del juego (memoria de hostilidad) (2026-12-20; `tools/torneo-data/t613/`; solo sim)

- Confirmado (n = 30 pareadas, seed 84700, mismo escenario que F612): con `[combat] routTarget` (memoria de 60 s: el
  roto cuenta como blanco solo si fue hostil contra nosotros) el azul gana 11/14 corridas con quiebre (control 0/12,
  todas al tope) y quedan 0,21 rojos vivos frente a 8,42; la etiqueta de sim da 13/18 y 0,33 (diferencia 0,7 EE).
  La memoria nunca descartó a un roto real (`routMemMiss` 0). Rematan los arcos sin salir de la línea.
- Segundo lote de F612: rematar al roto está confirmado con dos semillas. Solo paga si el enemigo se quiebra; el que no
  se quiebra gana igual. La clave sigue en `false` hasta que David la active (va con la moral).

## Ronda 620 (F620): plantarse tras un hueco estrecho es una trampa para el azul (2026-12-21; `tools/torneo-data/t620/`; solo sim)

- 8 guardias (4 escudos + 4 arcos) plantados 2 bloques dentro de un refugio con un hueco de 1 × 2 sin puerta, contra
  16 / 32 / 80 vindicadores (seed 73300, n = 30 pareadas): vivos 0,77 / 0 / 0 frente a 5,03 / 3,63 / 1,13 peleando en
  abierto y 7,07 / 7,53 / 6,60 huyendo. Matan más que huir (7,8 / 2,4 / 1,9 rojos) pero mucho menos que pelear.
- El enemigo no entra de uno en uno: llena la casa (6,9 / 21 / 39 rojos dentro al final) y todo acaba en 15–23 s. El
  fuego amigo azul casi se duplica dentro (7,7 → 14,8 golpes con 16).
- Regla de campo: contra cuerpo a cuerpo numeroso, un cuarto pequeño con una entrada no es un paso estrecho defendible;
  o se pelea en abierto, o se huye, o se cierra la puerta (F616: 8/8 vivos, 0 bajas enemigas).

## Ronda 621 (F621): un cebo no parte a una fuerza grande; la línea que espera lejos sí gana (2026-12-21; `tools/torneo-data/t621/`; solo sim)

- 15 guardias en diamante (8 espadas, 3 arcos, 4 arqueros a caballo) contra 20 en netherita con Rally individual,
  seed 85100, n = 30 pareadas. Mandar a los 4 jinetes a hostigar, en la fila o 45 bloques por delante, hunde al azul:
  1–2 victorias de 30 (Ē −0,14 a −0,34). El enemigo entero persigue al cebo y luego llega igual a la línea, que tiene
  4 arcos menos.
- Los mismos 15 quietos en la línea (MANTENER_LINEA, `holdFirm`), con el enemigo a 80 bloques: 30/30, Ē +0,58, 1.er
  contacto a los 14 s. A 36 bloques y sin caballos ([[F602]]) la misma línea ganaba 1/30. Pendiente: 2.ª semilla y
  saber si es la distancia o los caballos.
- Regla provisional: contra más enemigos mejor armados, no se dividen los arqueros; se espera lejos y se tira.

## Ronda 623 (F623): esperar lejos con jinetes gana; ni la distancia sola ni los caballos solos bastan (2026-12-21; `tools/torneo-data/t623/`; solo sim)

- Mismo duelo que la ronda 621 (15 en diamante contra 20 en netherita con Rally individual), seed 85900, n = 30
  pareadas, 2×2 distancia × caballo. Línea quieta (MANTENER_LINEA, `holdFirm`) con 4 arqueros a caballo y el enemigo a
  80 bloques: 29/30, Ē +0,62, 12,5 vivos de 15. Con la ronda 621: **56 de 60 en dos semillas, Ē +0,60**.
- A 80 bloques pero a pie: 10/30, Ē +0,05 (un empate largo, 27 % atascos). A 40 bloques, con o sin caballos: 0/30,
  Ē −0,33; el contacto llega a los 5 s en vez de a los 14–15 s.
- La distancia es la condición (+0,66 de Ē); los jinetes solo suman cuando hay tiempo de tirar antes del choque
  (+0,57 a 80, 0 a 40).
- Regla: contra más enemigos mejor armados, ponte lejos (≥ 80 bloques) con los arqueros montados en la línea y
  espera. A corta distancia, montar a los arqueros no salva la pelea. (Reserva: en la sim el rojo elige blanco con
  `drive()`; no hay regresión de esta cifra.)
