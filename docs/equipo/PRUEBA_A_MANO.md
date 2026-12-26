# Prueba a mano en 10 minutos (F653, 2026-12-23)

Para David, con el jar del último build verde de `claude/dreamy-ride-iy0g3q`. Sale de la línea "Cómo se prueba a mano"
de cada ficha de producto HECHA sin prueba suya. Marca ✓/✗ y sigue: no hace falta arreglar nada en el momento.

**Preparación (una vez, ~2 min).** Mundo plano creativo, de día. 8 guardias tuyos (contratados), en dos escuadras de 4
("A" y "B") desde la pestaña de escuadras del Ledger; un estandarte (cuartel) para la escuadra A a ~30 bloques. Las dos
escuadras te siguen. Un huevo de zombi a mano y `/time set night` listo. Para el punto 15, un amigo o `/rally sim`.

| # | Qué hacer (1 línea) | Qué debe pasar | Ficha | ✓/✗ |
|---|---|---|---|---|
| **Retirada** | | | | |
| 1 | Escuadra A seleccionada, 2 zombis cerca; Ledger → botón **Retirarse** | Suena el cuerno una vez; van al estandarte sin pararse a pelear; solo responden si les pegan | F651 | |
| 2 | Mira la barra de órdenes y el ciclo de instrucción de la tarjeta | No hay botón HUIR aparte (sí "Retirada", la vieja en formación) | F651 | |
| 3 | Con A siguiéndote, Mayús + H tres veces en un segundo | Un solo cuerno; vuelven al refugio | F575 | |
| 4 | Pulsa Y (modo general): sale la hoja; pulsa 2, luego KP_1, luego KP_4; Y otra vez | Elige la fuerza 2 sin cambiar la ranura; KP_1 mantienen; KP_4 se retiran con cuerno; la hoja se va | F615 | |
| **Crónica e informe** | | | | |
| 5 | A (4) contra 3–4 zombis; espera 10 s tras el último golpe | Una sola línea `[Crónica] …` con "vuelven N/4" y el destacado | F576 | |
| 6 | Otra pelea >10 s después; Ledger, ratón sobre el capitán de A | Dos líneas de crónica, la última arriba | F584 | |
| 7 | A y B (3 y 3) contra ~6 zombis; espera 15 s tras la última `[Crónica]` | Un solo `[Informe de batalla]` con las 2 escuadras, caídos y destacado | F630 | |
| **Mesa (Battle Planner)** | | | | |
| 8 | Abre la mesa; arrastra con la rueda pulsada al norte, pon el punto A, vuelve con "⌖"; pulsa "▢" | El mapa se mueve y vuelve; "▢" llena la pantalla y los tokens se sueltan donde caen | F586 | |
| 9 | Fuerza A+B; Mayús + arrastrar una línea de 20 bloques por escuadrón; ejecuta, guarda, cierra, carga | Cada escuadrón forma en su trazo mirando hacia donde marcó; los trazos siguen al cargar | F614 | |
| 10 | En la mesa, una fase "Instrucción: Retirarse"; ejecútala | Suena el cuerno una vez y van al refugio (HUIR ya no sale en la lista) | F651 (antes F607) | |
| 11 | Plan HOLD con "retirarse al 50 %" para 6 guardias, de noche contra 12 zombis | Al caer la mitad, ~3 s después: "…el plan cayó (bajas 50 %), nos retiramos al HQ", una vez; al reagruparse, "volvemos al plan" | F619 | |
| **Lejos (vuela en creativo)** | | | | |
| 12 | Deja B en un puesto, vuela ~300 bloques, ordénale moverse por el Ledger, abre la mesa | Token gris en el sitio viejo con "hace N s"; a los ~40 s salta; a <96 bloques, en vivo | F618 | |
| 13 | Con B a ~150 bloques, invoca 4 zombis a su lado (bloque de comando) | A los ~4 s: `[Alarma] Escuadra …: contacto, ~4 enemigos, a 150 bloques al …`; a 20 bloques no sale | F649 | |
| 14 | Saqueadores entre B (a ~300) y tú, que B los haya visto; abre la mesa | "hace N s · parte perdido"; al quitarlos, el siguiente parte llega | F650 | |
| **Moral** | | | | |
| 15 | Guardias de otro dueño (amigo o `/rally sim`) atacan a los tuyos y uno huye roto | Tus arqueros lo siguen tirando sin salir de la línea; un guardia ajeno que nunca te atacó no recibe flechas | F652 | |
| **Barra y capitán** | | | | |
| 16 | Abre el Ledger con una escuadra seleccionada; luego Mayús+H | La barra ya no tiene "Retirada" (queda "Retirarse"); Mayús+H sigue retirando en formación | F654 | |
| 17 | A una escuadra de 4: LINE, Mantener línea, Retirarse; luego repite LINE rápido dos veces | Tres frases en la barra de acción (`«capitán»: ¡En formación!` / `¡Aguantad!` / `¡Atrás, al refugio!`); la repetición dentro de 3 s no habla | F655 | |
| 18 | Selecciona 8 guardias, pulsa LINE, gira dos pasos con la rueda, clic izquierdo; repite con clic derecho | Puntos verdes en el suelo donde miras (llamas = el frente); forman en esos puntos mirando hacia donde giraste; con clic derecho no se mueven. Con `[ui] orderGhost = false` la orden sale enseguida, como antes | F659 | |
| 19 | Y, numpad 5; rueda arriba/abajo; WASD; deja que un zombi te pegue; numpad 5 (o Y) | Ves a tu escuadra desde arriba; la rueda cambia la altura (12-64); WASD mueve la vista y tu cuerpo sigue en su sitio; al golpe sale «¡Te atacan!» en rojo 2 s; numpad 5 o Y vuelve a tus ojos. Con un LINE pendiente (F659) la rueda gira la formación. Con `[ui] eagleView = false` numpad 5 no hace nada | F661 | |

Notas: F607 (HUIR en la tarjeta y en la mesa) quedó sustituida por F651: su prueba es ahora el punto 10. Los
apagados (`retreatHorn`, `chatLine`, `battleReport` = false en `config/rallyguard-common.toml`) no entran en los 10
minutos; pruébalos solo si algo molesta.

Si algo falla, anota el número y qué viste en el issue #6.
