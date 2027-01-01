# Objetivos del equipo (los cambia David)

2026-11-13 · Borrador de Claude, aprobado por David al encender el equipo (`EQUIPO_ON`).

## KPI abiertos

Cada objetivo se mide con n ≥ 30 por brazo, semillas pareadas, y su cifra es la del mejor brazo confirmado.
"Avance" = mejora mayor que 2,5 errores estándar sobre la mejor cifra anterior, confirmada en un segundo lote.

| Id | Objetivo | Medida | Hoy | Meta |
|---|---|---|---|---|
| O1 | Armas de fuego en abierto (versión dura desde 2026-11-17) | 8 arqueros contra 48 Pax, arena 160, % victorias y % vivos | **cumplido por defecto** (`spreadFire`, F48): 90 / 55 frente a 80 / 40 con SYNC (n = 30; con etiqueta 95 / 61, n = 60); confirmado con 2.ª semilla en F51 (n = 60, regresión en verde). **Cerrado** | ≥ 85 / ≥ 50 |
| O2 | Armas de fuego entre casas (victoria estricta desde 2026-11-19: ningún Pax vivo, el tope de tiempo no cuenta) | línea de 8 contra 16 Pax en la aldea, % victorias estrictas y % vivos | **cumplido por defecto** (`breachDoors` con cierre a 24 bloques, F53 + F57, n = 60, dos semillas): **97 / 70**; sin la regla 77 / 80. La brecha cuesta 1 guardia de 8 con arqueros (2,7 EE) a cambio de +20 a +40 puntos de victoria y la mitad de tiempo; regresión en verde. F64 (n = 30): que el escudo cruce primero no cambia nada (−0,10 vivos, z −0,3); en ese lote el valor por defecto da 100 / 76 y caen 1,50 arqueros de 4 frente a 0,43 escudos. Siguiente: dónde muere el arquero (F66). F82 (22-nov, n = 60, regresión 0 rojas): `standOffCover` se queda en `false`; cifra en la aldea del juego **93 / 86**. **O2 duro estancado** (5-dic, 3 intentos sin avance: F318, F299, F383; cifra hoy e4a4 57 % / 4,93, s4a4 70 % / 5,10): siguiente es lectura de código de Fable (limpiar casas, regla 8), no otra ficha de telemetría · **David (2026-12-14, issue #5, opción a): `standoff:stale` va al juego con su clave de config (O2 duro 47/40 → 87/83 %, F404 + F408), cuando la fila de la escolta vuelva a verde.** Deja de contar como estancado: espera solo a la regresión | ≥ 85 / ≥ 70 |
| O3 | Retirada que salva | la **línea cuerpo a cuerpo** de 8 (la que pierde peleando) contra 80 vindicadores, % vivos al final y % dentro del refugio (`refugeBlueIn`). Los 8 devastadores salen de la medida (la línea les gana peleando, F54) | **cumplido y confirmado** (F54 + F59, n = 30 cada uno, dos semillas): casa con puerta a 16 bloques 5,00 y 4,93 de 8 vivos frente a 0,97 y 1,13 peleando (+4,03 y +3,80; 12 y 9,9 EE), 56 % y 52 % dentro. La orden dada 15 s tarde no salva (1,60 ≈ pelear). **Cerrado**; siguiente: hasta qué segundo sirve la orden (F63) · **F594 (19-dic, n = 60, seeds 72300 + 73300): con los valores del juego de hoy la casa salva 7,18 de 8 (antes 5,37; +1,82, 8,6 EE) frente a 0,87 peleando; `refugeBlueIn` 0,67.** Causa: `leaderWait` (F597). **Con las órdenes del juego (F606 + F610, 19-dic, n = 60): HUIR salva 6,95 de 8; RETIRARSE (repliegue peleando) 1,10, igual que pelear, con rojo 16, 32 y 80.** Abierto: que RETIRARSE salve más que pelear en algún contexto, o rediseñarla (lectura de código de Fable) | más vivos que pelear y ≥ 50 % en el refugio |
| O4 | Caballería mixta (arena 160) | 4 cuerpo a cuerpo + 4 arcos montados contra 32 Pax, % victorias y % vivos | **cumplido por composición** (4 escudos + 4 arcos): 100 / 87 (n = 60); contra 48: 100 / 81 · **con los defectos de hoy (F298, 1-dic, n = 30): 100 / 88 (7,03 de 8) contra 32 y 100 / 84 contra 48; `meleeSync` neutro en mixta**. F301 (1-dic, n = 30): **aguanta al menos 80 Pax** montada (100 / 85 a 64, 100 / 80 a 80; a pie 3,93 y 2,77 de 8: montar +2,9 / +3,6 vivos, 8–10 EE). F304 (2-dic, n = 30): **techo en 144** — montada 100 % / 4,70 de 8 a 112 Pax y 97 % / 3,17 a 144 (menos de la mitad vivos); montar sigue pagando +3,6 / +2,9 vivos (11–12 EE). Cifra: **aguanta 112 Pax** | ≥ 85 / ≥ 70 |
| O5 | Jefes con calidad | 16 guardias en netherita+ contra Tremorzilla, % victorias | **CERRADO por David (2026-11-21, aceptar el techo)**: ~78–80 (n ≈ 190, 16 escudos). Estancado antes: el tope de 8 en el cuerpo a cuerpo es el óptimo (curva 4-6-8-12-16 = 8-28-69-57-32 %, F43 + F47). Opción para David: aceptar el techo | ≥ 80 |
| O6 | Ignis sin bajas | 8 guardias en netherita+ contra Ignis, % vivos | **cumplido por defecto** (`kiteBig`, F48): 83 (6,65 de 8) frente a 50 sin la regla (n = 30; con etiqueta 80, n = 60); confirmado con 2.ª semilla en F51 (n = 60: 84 frente a 54). **Cerrado**; con los defectos del 29-nov sigue igual (F243: 6,77 de 8, n = 30; mixto 4 escudos + 4 arcos peor, 4,07) | ≥ 70 |
| O7 | Laboratorio de estrategias reales; pregunta de fondo (David, 2026-11-21): **pocos bien coordinados vencen a muchos mal coordinados** | estrategias del catálogo con veredicto, y **multiplicador de fuerza** = cuántos guardias de Guard Villagers sin Rally (mismo equipo y cuerpos) empatan con 8 con Rally, en 3–4 escenarios (horda, pistoleros, guardias contra guardias) | **REABIERTO 2026-11-21** (un NO medido con causa cuenta como avance mientras la causa no sea un límite físico). 2 de 7 con veredicto; siguiente F14 (ciclo mongol) y F75 (línea base del multiplicador) · **Cifra de coordinación (D-0017, 30-nov t13):** Rally completo − solo individual, cuerpo a cuerpo +24,5 / +24,4 pp a 32 / 64 (F213), arcos +17,7 / +15,7 (F223), mixto +13,9 / +2,6 (F221, F230); **a 8 contra 12 vindicadores +0,62 vivos de 8 (z 5,1, n = 90, 2 semillas: F283 + F285) — primera fila a 8 que paga en vivos (meta "buena": paga desde 8)**; a 8 contra 16 no discrimina; aldea con pistoleros (O2 duro, 32 Pax): **NO CONFIRMADA** (F299: unión n = 90 e4a4 +11 pp estricta, z 1,56; s4a4 +4 pp; solo deja −1,5 Pax vivos, z −2,7). · **Margen en guardias (2-dic, F308 + F309, n = 30):** contra Guard Villagers nativo 32 de Rally ≈ 36,7 GV (**≈ 1,15×**, con la fila 32 de F231); capa completa en mixto ≈ 1,12× (igual que cuerpo a cuerpo 1,13× dentro del ruido). Lejos del 2× de la meta muy ambiciosa · **Mixto a 64 con `fire:quickRetarget` (5-dic, F379 + F381, n = 60, 2 semillas, regresión 0 rojas):** completo − solo ΔĒ(66) +31 pp; factor ≈ 1,16–1,19× (antes ≈ 1,03×); a valor por defecto en F382 · **con despliegue fijo ajedrezado en los dos bandos (6-dic, F409, n = 30): MONÓTONO, M\* ≈ 75,9 (≈ 1,19×), Ē(64) a igualdad +20,6 pp** (F407: la escalera vieja medía el despliegue); a 32 con `aj` (F411, n = 30): **MONÓTONO, M\* ≈ 35,7 (≈ 1,12×)**, Ē(32) +12,0 pp (la 1,25× de F387 estaba inflada por el despliegue); contra GV a 64 con `aj` (F410): **M\* ≈ 110,8 (≈ 1,73×)**, igual que en columnas. **2.º lote (F412, seed 47800): CONFIRMA, unión n = 60 M\* ≈ 75,8 (≈ 1,18×), confirmada con 2 semillas**; Rally 32 mixto contra GV con `aj` (F413, n = 30): **MONÓTONO, M\* ≈ 47,7 (≈ 1,49×)**, Ē(32) +48,3 pp (la ventaja contra GV es sobre todo el fuego y crece algo con el tamaño). **2.º lotes (6-dic): F414 CONFIRMA mixto 32 `aj`, unión n = 60 M\* ≈ 35,8 (≈ 1,12×); F415 CONFIRMA Rally 32 mixto contra GV `aj`, unión n = 60 M\* ≈ 47,6 (≈ 1,49×), las dos con 2 semillas.** **F417 (6-dic, seed 49100, defectos de hoy): CONFIRMA cuerpo a cuerpo a 32, MONÓTONO, M\* ≈ 36,2 (≈ 1,13×), Ē(32) +23,9 pp.** **F418 (6-dic, seed 49300): CONFIRMA Rally cuerpo a cuerpo 32 contra GV, MONÓTONO, M\* ≈ 36,7 (≈ 1,15×), Ē(32) +24,2 pp, 2 semillas.** | 7 de 7 y multiplicador medido en ≥ 3 escenarios |
| O8 | Coste a escala (**David, 2026-11-21: criterio por media + p99 aceptado; banderas `simOnePassUnitXp` y `simUnitIndex` a valor por defecto con regresión verde: F74**) (2026-11-19; medida corregida en el turno 6) | ms por tick con 100–800 guardias (`t96-*`): Rally **propio** (sin anidados) media, p99 y peor tick en régimen sin recolección; y tick del servidor (media, p99, % de ticks > 50 ms) | **F183 (25-nov, pelea viva, valores por defecto de hoy):** a 400 media 0,46 mixto / 0,67 arcos, p99 2,77 / **3,42** (arcos no por poco), peor 4,24 / 4,75; servidor p99 21 / 36. **A 600 (F215, 28-nov, n = 15): servidor p99 28,5, 0,035 % ticks > 50 — cumple; Rally media 0,74, p99 4,10, peor 5,9; `melee:sync` sin coste.** **A 700 y 800 (F220, 28-nov, n = 15, pelea viva): servidor p99 29,1 / 33,3, 0,017 / 0,021 % ticks > 50 — cumplen las dos; Rally media 0,85 / 0,98, p99 4,52 / 5,15, peor 6,5 / 7,0 (meta de 800 cumplida). Siguiente: 1000.** **A 900 / 1000 (F236, 29-nov, n = 15, 800 en el mismo lote): servidor p99 43,7 / 49,6 (800: 36,3), 0,32 / 0,92 % ticks > 50, cumplen 14/15 y 9/15 corridas — BORDE 900-1000 (900 cumple); Rally p99 6,55 / 7,47; cubo que más crece STANCE_LOOP (+0,24 ms), luego MORALE.** **2.º lote (F255, 29-nov, n = 30, seed 27500): 900 CONFIRMA (28/30, p99 43,6; unido con F236 42/45) · 1000 BORDE (18/30, p99 48,8; 27/45). Cifra de O8: cumple a 900. Siguiente: freno de IA a 1000/1200 (F262).** Antes, a 800 (F183, código viejo, n = 10): Rally media 1,41, p99 **7,35**, peor 11,8; servidor p99 **54,9**, 2,7 % ticks > 50. Cubo del p99: STANCE_LOOP + RANGED_GOAL → [[F188]]. (Antes F58, pelea parada: 400 arcos p99 5,1; 800 p99 11,25, peor 27,2) · **CERRADO por David (2026-12-14, issue #5, opción a): 900 es el tope vigente.** Se sigue subiendo por las flechas clavadas (`arrows:ttl`, O9) | a 400: Rally propio ≤ 1,0 de media, p99 ≤ 3 y peor tick ≤ 10 ms; servidor p99 ≤ 50. A 800: Rally p99 ≤ 6 y peor tick ≤ 15 ms; servidor p99 ≤ 50 y ≤ 1 % de ticks > 50 |
| O9 | Batalla grande a la vista (David, 2026-11-21) | 400 contra 400 cerca de un jugador: servidor p99 y % de ticks > 50 ms. Palancas: IA por distancia al jugador y movimiento por formación (el líder busca camino, los demás siguen su puesto) | abierto, sin medida base (primero medir 400 v 400 con jugador). Con Alex's Caves a 300 v 300 sin jugador ([[F227]], n = 8): base p99 92,4 ms / 98 % ticks > 50; con suelo vacío (`nodrop`) p99 42,5 / 0,14 % (cumple; palanca = botín del suelo, decisión de David) · **F406 (6-dic, 28 pares, sin mods): ES EL SUELO** — las flechas fallidas quedan clavadas (≈ 1970 de media a 400); `arrows:ttl:20` baja el srv p99 53,0 → 42,9 (−10,1 ms, 8,2 EE) y 400 v 400 cumple 28/28 frente a 6/28, pelea igual; ≈ 5 ms de p99 por 1000 clavadas. Solo sim; llevarlo al juego = David. 2.º lote y tope 450/500: F416 | servidor p99 ≤ 50 ms y ≤ 1 % de ticks > 50 |
| O10 | Batallas fuera de vista (David, 2026-11-21) | modelo que resuelve una pelea sin entidades con las tablas del laboratorio; error contra la sim real en ganador y vivos | F111 (23-nov, v1 en `tools/fuera_de_vista.py`): Brier fuera de muestra 0,121 (clase mayoritaria 0,148), dejando fuera un tamaño 0,176, peor tramo de calibración 0,086, error de vivos 0,153; sesgo a favor de azul en todos los tramos. Siguiente: v2 sin sesgo ([[F113]]) · **David (2026-12-14, issue #5, opción a): la meta vale fuera de la aldea y está cumplida (0,091).** Las peleas de aldea fuera de vista usan una tabla aparte, más prudente: [[F487]] | Brier fuera de muestra ≤ 0,11 (meta fijada por el orquestador el 23-nov con F111), ≤ 0,176 dejando fuera un tamaño, ningún tramo con n ≥ 50 a más de 0,08 y error de vivos ≤ 0,12 **(fuera de la aldea, David 2026-12-14)**; en la aldea: tabla aparte que no prometa de más |
| O11 | La organización vence al equipo (D-0036; abierto en la revisión del 2026-12-20, antes dentro de O7) | 15 veteranos en diamante con Rally completo y un plan contra 20 en netherita con Rally solo individual: % victorias y margen Ē, n ≥ 30 pareadas | base **0/60, Ē −0,688** (F570 + F577). Si el rojo llega en dos tandas separadas ≥ 6 s: 80 % / Ē +0,166 (F589 + F591); a 8 s, 58/60 (F583 + F587). La separación es hoy una etiqueta del rojo: ninguna orden azul la consigue (F602) y nadie remata al rojo que rompe (F604, F609). **Con plan del juego (21-dic): esperar a 80 con 4 arqueros montados en la fila, MANTENER_LINEA + `holdFirm`: 56/60, Ē +0,60 (F621 `m0` + F623, dos semillas); a pie 10/30, a 40 0/30.** **CUMPLIDO (21-dic): regresión en verde sobre db5a9afa (F624, 0 rojas de 73).** Reserva: el rojo lo mueve `drive()` de la sim, no órdenes del juego · **CERRADO (revisión 2026-12-27): meta cumplida; la reserva pasa a `pendiente_fable`** | ≥ 60 % y Ē > 0 con un plan que ejecuta el azul con órdenes del juego; regresión en verde |

## KPI duros (si fallan, se para todo)

- R1 La regresión pasa (`tools/regresion.py check`: ninguna fila empeora más que el ruido).
- R2 El build compila.

## Presupuesto (por día, hora UTC)

| Rol | Turnos por día | Modelo |
|---|---|---|
| orquestador | 4 | Fable (variable `MODELO_ORQUESTADOR`) |
| ejecutor | 4 | Sonnet u Opus (variable `MODELO_EJECUTOR`) |
| analista | 5 | Sonnet (variable `MODELO_ANALISTA`) |
| simulaciones | 3000 corridas | GitHub (gratis, repo público) |

2026-12-10 (David, issue #4 punto 6: "aprobado, analista 60 turnos diarios"): analista 24 → 60.

Fable comparte el tope semanal del plan y lo gasta más rápido: el orquestador decide en un turno corto y nunca espera.
2026-11-17 (David: "ahora tenemos el plan Max, hay libertad de más turnos de Fable y tokens"): presupuesto 16 / 20 / 24
por día, espera 45 min para el orquestador y 10 para el ejecutor.

**Las metas de los objetivos las gobierna el orquestador** (David, 2026-11-17): "su objetivo es llevar la coordinación
de Rally a su máxima optimización, de modo que el resto de la arquitectura del mod pueda realizarse". El orquestador
puede subir, bajar, cerrar o abrir metas y objetivos en este archivo, siempre anotando en la bitácora del día (`docs/equipo/turnos/`) el porqué y la
cifra que lo justifica. Lo que sigue siendo de David: el presupuesto de esta tabla, las reglas de parada y las
decisiones reservadas (LEEME regla 4).

2026-11-16 (David: "hasta mañana tengo que usar Fable tanto como sea posible"): hasta el 17 a las 12:00 UTC el
presupuesto es mucho mayor, sin espera, y los tres roles corren con Fable (variables del repo). Después vuelve solo
a lo de abajo.
- Temporal hasta 2026-11-21T00:00Z: orquestador 32, ejecutor 40, analista 48, espera 15
- Temporal hasta 2026-11-30T00:00Z: orquestador 32, ejecutor 48, analista 60, espera 10
- Parada hasta 2027-01-01T22:00Z: David, 2026-12-29 ("detén los turnos hasta el viernes a las 5 pm", hora de Bogotá)
(2027-01-01: el equipo sigue en `pausa: true` mientras el mod se trabaja a mano con David; se reanuda con `pausa: false` cuando él lo diga.)
(2026-12-27, David: "sé un poco más medido con el uso". Se retira el presupuesto temporal que iba hasta el 31-dic; vale la tabla: 4 / 4 / 5.)
(2026-11-17, David: "tenemos un montón de tokens hasta el viernes, dale todo lo que necesites". Caduca solo el viernes
a medianoche UTC. Más turnos no es la meta: cada turno de Fable debe decidir algo que la cola no tenía.)

2026-11-15 (David): Fable vuelve a ser el orquestador (`MODELO_ORQUESTADOR = claude-fable-5-2`) y los turnos se reparten
en el día (la noche del 14 al 15 se gastaron los 6 del orquestador en 3 horas):
- Espera mínima orquestador: 20 min (2026-11-22: con 45 el analista no podía despertarlo y el equipo quedaba parado horas)
- Espera mínima ejecutor: 10 min
- Espera mínima analista: 0 min
Si el orquestador no puede correr por la espera, el analista no lo vuelve a llamar en bucle: lo deja para el latido.

2026-11-14 (David: "todavía tengo tokens, quiero progreso"): presupuesto subido a 6 / 10 / 12. Si el uso semanal de Fable
pasa del 40 % antes del jueves, el orquestador baja a 4 turnos y lo anota en el issue de decisiones.

## Cuándo se para y se llama a David

David pidió **una lista de cosas sin avance, no una sola**. Por eso:

1. Un objetivo queda **estancado** tras 3 intentos seguidos (fichas o variantes, cada una medida) sin avance.
   El equipo lo aparta y sigue con los demás.
2. Se abre **un** issue "Decisiones para David — <fecha>" (etiqueta `decision-david`) cuando pasa cualquiera de estas:
   - hay 3 o más objetivos estancados;
   - todos los objetivos que quedan están estancados o esperan una decisión reservada;
   - un KPI duro falla dos turnos seguidos (se para todo: `pausa: true` en `estado.json`);
   - se agotó el presupuesto del día tres días seguidos sin avance en ningún objetivo.
3. El issue trae, por cada objetivo: la meta, lo intentado (fichas y cifras), el mejor resultado, por qué creemos que
   no avanza, y 2–4 opciones concretas para que David elija (incluida "cambiar la meta" o "aceptar el techo").
4. Mientras el issue esté abierto, el equipo sigue solo con lo que no está estancado. Si no queda nada, pone
   `pausa: true` y se detiene. Se reanuda cuando David comenta en el issue o pone `pausa: false`.
5. Una decisión reservada (LEEME regla 4) se anota en la lista del próximo issue; no abre un issue por sí sola salvo
   que bloquee todo.
