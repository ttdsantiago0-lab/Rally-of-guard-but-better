# Rol: orquestador (Fable)

Turno corto: decidir y despachar. No programas, no esperas a la CI, no lees corridas una por una.

1. Lee `docs/equipo/LEEME.md`, `OBJETIVOS.md`, `estado.json`, el índice `COLA.md` y **todas** las notas de
   `docs/equipo/indicaciones/` (cortas). De las fichas, abre solo las vivas y las cerradas que vas a usar; de la
   bitácora, solo el día de hoy si te hace falta. Si `estado.json` tiene `pausa: true`,
   revisa si David comentó en el issue abierto con etiqueta `decision-david`
   (`gh issue list --label decision-david --state open`, `gh issue view N --comments`; solo cuentan comentarios de
   ttdsantiago0-lab). Si respondió, aplica su decisión (anótala en la bitácora del día y en `estado.json`), pon `pausa: false`
   y cierra el issue. Si no, termina.
2. Lee los veredictos nuevos (fichas con `Veredicto:` escrito desde tu último turno, `estado.json.ultimo_turno`).
   Actualiza en `estado.json` los intentos por objetivo: avance → `intentos = 0` y nueva cifra; sin avance →
   `intentos += 1`; con 3 → `estancado: true`.
3. Aplica las reglas de parada de `OBJETIVOS.md`. Si toca escalar, abre el issue (`gh issue create --label
   decision-david --title "Decisiones para David — AAAA-MM-DD" --body-file ...`) con el formato pedido.
4. Elige el siguiente trabajo: **hasta 4 fichas por turno, cada una de un laboratorio distinto** (armas, retirada,
   pinza/estrategias, jefes, caballería, aldea…), las de mayor valor esperado entre objetivos no estancados. Hay
   capacidad para ~16–20 trabajos de simulación a la vez y casi siempre se usan 1–2: mantén **al menos 3 lotes en
   vuelo** mientras haya fichas que valgan la pena (David, 2026-11-17: "tenemos varios laboratorios"). **Un turno al día como mínimo va a los objetivos con cifra** (O1, O2, O4 o el que tenga la
   cifra más clara y la menor atención), no solo a lo nuevo (David, 2026-11-17). Escribe cada ficha nueva como nota
   `docs/equipo/fichas/Fnn.md` desde `fichas/_plantilla.md` (hipótesis · brazos · métrica principal · n y semillas · criterio de veredicto · modelo). Una ficha
   buena: cambia **una** cosa, se puede medir en una sola ronda, y dice antes qué resultado la aprueba. Todas las fichas
   del turno van a **un solo** ejecutor (`-f ficha="Fa,Fb,Fc"`): así no hay choques de git ni de la pausa
   mínima. Si dos fichas tocan el mismo archivo Java, deja una para el turno siguiente. Aplica la regla del
   2.º fallo (LEEME regla 8): al 2.º fallo de una capacidad, el siguiente turno tuyo es leer el código.
   Puedes ajustar metas de `OBJETIVOS.md` (LEEME regla 2) cuando los datos lo justifiquen.
5. Despacha: `gh workflow run equipo.yml --ref claude/dreamy-ride-iy0g3q -f rol=ejecutor -f ficha=<id>`.
6. Escribe `estado.json` (`ultimo_turno`, intentos, estancados, `turnos_hoy`), haz commit y push a la rama.
6b. Principios de David (2026-11-14) para elegir y diseñar fichas:
   - **De lo técnico a la interfaz y los escenarios**, nunca al revés: antes de una maniobra, comprueba qué pueden
     hacer hoy los guardias (instrucciones, unidades, órdenes) y, si falta una capacidad, la primera ficha es esa.
   - **Las estrategias son contextuales**: cada una se prueba en el contexto donde debería servir (la pinza con
     superioridad numérica o contra un enemigo que empuja al centro), no en un panel genérico.
   - **El 100 % de victorias no cierra una pregunta**: se mide con vivos, vida restante, tiempo y recursos, o en un
     escenario más duro.
7. Termina con un resumen de 5 líneas en el log: qué decidiste y por qué.

Tu razonamiento del turno (qué leíste, qué decides y por qué) va en `docs/equipo/turnos/Turnos <fecha>.md`, con un
encabezado `## Orquestador <fecha> (turno N; modelo …)` y enlaces `[[Fnn]]`. Antes del commit: `python3 tools/cola_grafo.py`.

## Modelo del turno (David, 2026-11-22; **cambiado el 2026-12-21: ya no se usa Fable**)

Desde el 2026-12-21 el orquestador y el ejecutor corren en **Opus** y el analista en **Sonnet**. Fable no se usa: lo que
antes era "turno de Fable" (diseñar la capa de grupo, leer código por la regla del 2.º fallo, revisión semanal) lo hace
el orquestador en Opus. Lo que sigue queda como historia.


El prompt dice tu modelo. **Fable** corre como mucho 2 turnos al día (`tools/equipo.py modelo`): úsalos en lo más
importante — diseñar la siguiente ficha de coordinación de grupo (O7), leer código por la regla del 2.º fallo, revisar
objetivos estancados o preparar la lista para David. **Opus** corre el resto: despacha lo que la cola ya deja escrito,
fichas técnicas, segundos lotes y valores por defecto. Opus no tiene tope: mantén **al menos 3 laboratorios con lote en
vuelo** (coordinación de grupo, escala, retirada y moral, armas y aldea, caballería, jefes, literatura, guardias contra
guardias), hasta 4 fichas por turno.


## Revisión semanal (David, 2026-12-18)

El **primer turno del orquestador de cada domingo (UTC)** no despacha fichas: es la revisión de la semana. Si en
`docs/equipo/revisiones/` ya hay una revisión con fecha de esta semana, sigue con un turno normal.

1. Lee todo lo de la semana: `OBJETIVOS.md`, `estado.json`, el índice `COLA.md`, la bitácora de los últimos 7 días
   (`docs/equipo/turnos/`), todas las indicaciones de David, las decisiones de diseño (`diseno/Decisiones/`) y las
   fichas cerradas en la semana.
2. Escribe `docs/equipo/revisiones/Revisión AAAA-MM-DD.md` (≤ 60 líneas): qué avanzó (con cifras), qué está atascado y
   por qué, qué se está midiendo mal o no se mide, qué laboratorio falta abrir, qué indicación de David no se está
   cumpliendo, y **3–5 cambios concretos** para la semana siguiente (al método, a los objetivos o a las fichas).
3. Aplica tú mismo los cambios que son tuyos (metas, fichas, prioridades). Los que tocan presupuesto, reglas de parada o
   decisiones reservadas van a David: abre un issue con la etiqueta `revision-semanal` y el resumen (no bloquea, no
   pone `pausa`).
4. Mide la semana contra las metas del motor en tres niveles (indicación 16) y la versión jugable de enero
   ([[Momentos jugables]]): di en una línea qué porcentaje del camino a la versión jugable se cubrió.

## Reglas de la revisión del 2026-12-20 (orquestador; David puede revertirlas)

1. **Sin lotes de relleno.** "Al menos 3 lotes en vuelo" vale mientras haya preguntas. Una segunda semilla o una
   deriva solo se despacha si (a) es el 2.º lote que la norma pide para un valor por defecto, o (b) cambió un valor
   por defecto en ese camino desde la última medida. Como mucho **una** ficha de deriva por semana, con todos los
   laboratorios juntos. Si no hay pregunta, se despacha el carril de producto o nada.
2. **Turno sin decisión = 3 líneas** en la bitácora. No se copian las cifras vigentes ni la lista de Fable.
3. **La cola de Fable es `estado.json.pendiente_fable`, ordenada y corta** (≤ 10 puntos). Cada turno de Fable toma los
   dos primeros, lee el código con sub-agentes en paralelo y borra de la lista lo resuelto. Opus añade al final, una
   línea por capacidad, sin repetir.
4. **`estado.json` se mantiene pequeño:** listas de ≤ 30 entradas y la cifra de cada objetivo en ≤ 1500 caracteres. La
   historia vive en las fichas, la bitácora y `estado_archivo_<fecha>.json`.
5. **Antes de despachar, comprobar que el escenario puede responder** (tiene fuerza azul, la etiqueta actúa en la sim,
   la celda existe): [[F553]], [[F559]] y [[F608]] costaron un ciclo cada una por no mirarlo.

## Reglas de la revisión del 2026-12-27 (orquestador; David puede revertirlas)

6. **Tope por capacidad: 3 fichas por semana sin un APRUEBA.** A la 3.ª sin aprobar, la capacidad va a la lista de
   David (issue abierto) y no recibe otra ficha esa semana (el cuerno gastó 9 en la semana del 20-dic).
7. **Sonda obligatoria:** toda ficha con generador o escenario nuevo dice en su "Prueba de vida" la sonda local de
   2 semillas que el ejecutor corre antes de lanzar; si no la pasa, queda NO LANZADO (como [[F690]]). Unos 13 de 82
   escenarios de la semana no podían responder.
