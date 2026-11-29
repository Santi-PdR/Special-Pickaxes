# Reforma 7 — identidad y rendimiento (en implementación, no publicada)

## Nuevo criterio del jugador

Las formas están permitidas; cada pico necesita una habilidad útil, OP y diferente. Curios sólo efectos/bonificaciones/partículas: ninguna minería ni modificación automática del mundo. Modelos/texturas intactos. El ejemplo 6×6 no es una petición de habilidad. No publicar alpha.60 como esta reforma.

## Dirección por pico (propuesta técnica, pendiente implementación y balance)

| Pico | Identidad sostenida | Curios, sin modificar bloques |
|---|---|---|
| Palimpsest | Corte de superficie seleccionada, ancho y poco profundo | Prisa breve al minar manualmente |
| Fault Choir | Fractura en pulsos sobre la veta conectada del objetivo | Resistencia temporal tras recibir daño |
| Eventide | Abanico corto y ancho sobre la cara apuntada | Visión nocturna y motas oscuras espaciadas |
| Paradox Crucible | Guardar y repetir una selección pequeña, sin bloqueo de velocidad | Velocidad de minería temporal tras cadena manual |
| Interregnum | Ráfaga precisa de roturas en una selección acotada, sin campo invisible | Renovación de un efecto defensivo breve |
| Worldloom | Desmonte por capas, cancelable y con volumen máximo explícito | Bonificación de saturación moderada |
| Icarus | Ascenso físico que abre sólo el espacio corporal | Gracia de caída, sin abrir camino |
| Hollow Axiom | Núcleo profundo compacto sobre el objetivo, no túnel genérico | Resistencia al retroceso |
| Exodium | Desprendimiento de techo local desde arriba hacia abajo | Partículas de estrella y protección breve |
| Hellspec | Extracción de materiales duros en un volumen compacto | Resistencia al fuego |
| Worldbreaker | Copia explícita de las identidades y habilidad propia acotada | Selección de bonificación, nunca copia de minería automática |
| Iridium / Strata | Originales congelados | Auditar compatibilidad con el nuevo criterio antes de tocar originales |

Esta tabla NO afirma mecánicas terminadas. Evitar compartir un mismo excavador salvo infraestructura del scheduler/seguridad; mantener presupuesto total global, no uno adicional por habilidad.

## Bolsa: primera base implementada

`PickaxePouch` es almacenamiento acotado, todavía desconectado de drops y GUI. 64 tipos × 4096 unidades; prototipo de una unidad y contador entero, extracción máxima de un stack por llamada. No guardar stacks de tamaño ilegal como representación del total.

Primera etapa admite materiales apilables sin tag ni capacidades serializadas. Rechaza objetos con NBT, capacidades, artefactos anidados o datos desconocidos: devuelve copia íntegra del excedente. Es una restricción de seguridad inicial, no compatibilidad universal. No mezclar datos diferentes ni borrar el excedente. Pruebas de conservación, persistencia, exceso y rechazo.

Antes de activarla:
1. Menú servidor-autoritativo de retirada, validando identidad/ubicación del pico y cantidades, sin confiar en el cliente.
2. Captura durante la rotura nativa, preservando Fortuna/Seda/loot tables y respetando cancelaciones. Nunca aspirar objetos ajenos del suelo.
3. Captura sólo tras compatibilidad con los listeners de drops y pruebas de cancelación, sin duplicación ni pérdida. Registrar coste de serialización/sincronización.
4. Extracción a inventario/cofre con presupuesto y devolución segura del remanente. Sin extracción masiva a entidades.
5. Capacidad llena: notificar y preferir inventario; excedentes con salida segura explícita. No borrar ni detener por densidad de loot.
6. Evaluar datos de bolsa fuera del ItemStack si las mediciones de sincronización lo requieren; límites no negociables, sin NBT infinito.

## Rendimiento y aceptación

Medir servidor (tiempo de tick, intentos/roturas por tick), cliente (partículas/render), entidades y tamaño/sincronización del inventario, con y sin bolsa en el mismo escenario. No confundir 584 tests aprobados con ausencia de lag. Reducir volúmenes y actualizaciones por tick antes de compensar con almacenamiento. Nunca prometer rendimiento de todos los modpacks.

Pendiente: retirar minería activa y reactiva de Curios y sus descripciones, reemplazar mecánicas sostenidas, menú de bolsa y captura transaccional. No es una reforma completa ni lista para jugar.

## Segundo paso implementado: entradas runtime Curios

La tecla H ya despacha `CuriosEffectActive`: efecto de 200 ticks y cooldown de 200 ticks, sin coste, plan de bloques, escaneo de loot ni impulso. La entrada Forge de rotura manual dejó de registrar observaciones de minería añadida equipada para los picos rediseñados y Worldbreaker. Se mantienen expresamente los hooks originales de Strata/Iridium. Las bonificaciones actuales son una primera distribución, no identidades finales únicas.

Código legado de minería equipada y sus pruebas todavía existen pero no se despachan desde estas entradas runtime. Pendiente retirarlos y sustituir las expectativas de las pruebas de cliente equipado, textos y manual antes de release. No declarar que toda la suite de cliente sigue aprobada: la antigua fixture esperaba minería equipada y debe migrarse al nuevo contrato. Nuevo GameTest verifica todos los tipos: efecto presente, cero trabajos/ascenso, objetivo intacto, sin desgaste/cambio de mano/impulso y cooldown.

Validación local tras cambio: 178 Python (una omisión). Nuevos GameTests de efectos y bolsa pendientes de Forge; no se publica este estado intermedio.

## Tercer paso: bolsa y firmas sostenidas (pendiente Forge)

- Menú vanilla de retirada, 26 entradas/página y flecha de página. Agacharse + clic derecho en aire abre y habilita la bolsa. Clic retira hasta un stack; derecho una unidad. No acepta depósitos ni transacciones vanilla de cursor: sólo retirada servidor-autoritativa, con misma instancia de pico en mano. Inventario lleno devuelve remanente a la bolsa.
- Captura opt-in del loot de roturas nativas de habilidades antes de añadir entidades al mundo (el objeto Java ya fue creado). Hook LOWEST ignora eventos ya cancelados. Tags/capacidades/exceso siguen su ruta de drops; no aspira loot ajeno. Iridium/Strata excluidos para conservar originales. Pendiente pruebas de interacciones con otros listeners LOWEST y medición de sincronización; no se promete compatibilidad universal ni captura manual todavía.
- Once picos rediseñados entran en SignatureExcavation con huellas diferentes (incluidos cuña Paradox, línea precisa Interregnum, alas Ícaro). Secundaria Ícaro conserva ascenso. Se elimina selección regional primaria de Paradox para no dejar bloqueo manual; Worldbreaker copia la nueva firma.
- Límites 256/384 celdas e inspecciones 16/tick por trabajo dentro del scheduler global. Eso NO prueba ausencia de lag. Pendiente seguimiento de caída en nuevas huellas y ajuste de potencia.
- Migrada fixture real de tecla Curios a terreno intacto/efecto/cero desgaste. Nuevas pruebas de geometrías y captura de bolsa. Las pruebas antiguas que exigían megavolúmenes y huellas conectadas deben migrarse, no ocultarse. No hay release.

## Correcciones y migración de contrato

CI `44988825841` falló compilación por inferencia de tipos en Comparator.comparingInt; corregido con lambda BlockPos explícita en 8568557. No se atribuye a infraestructura. Revalidación postpermiso de elegibilidad/procedencia añadida.

Las nuevas firmas revisitan sólo celdas minadas durante 40 ticks, con límite de 64 roturas adicionales y deadline total de 160 ticks; cada inspección consume el presupuesto de 16/tick existente. No expande su huella durante seguimiento. Pendientes GameTests de caída en estas rutas.

Textos en tres idiomas migrados de megavolúmenes/aftershocks Curios a firmas acotadas y efectos. Contratos documentales actualizados para rechazar las cifras retiradas y describir la nueva mecánica; no se mantienen promesas antiguas sólo para aprobar tests. Cliente Worldloom ahora exige loot nativo presente (no 256+ objetos como requisito de usabilidad) y Stasis rechaza el dominio retirado. Esto NO acredita aún el rendimiento ni termina migración de todos los GameTests anteriores.

Pruebas añadidas de menú: inventario lleno devuelve todos los materiales; extracción repetida y flecha de página no duplican stacks visuales ni ocupan cursor. Regresión de seguimiento de grava ya asentada en celda minada; todavía falta física real de caída para nuevas huellas. Versión separada `7.0.0-dev.1`: no es alpha.60 ni reemplazo publicado de alpha.59.

Entrada semántica corregida: RelicControl.ACTIVATE evita el selector regional para firmas nuevas; SELECT no rearma regiones retiradas. Manual/fixture dejan de ofrecer/preparar esquinas para esas firmas. Los subsistemas regionales conservan pruebas aisladas de seguridad mientras se retira código legado, pero no deben exponerse como habilidades nuevas.

Las regresiones del componente legado ConnectedExcavation ahora lo invocan directamente (en vez de exigir que los picos nuevos lo usen). Se añade una regresión separada de entrada primaria real para las once firmas: excava toda su huella, conserva mena fuera de ella. La nueva planificación respeta además JOB_LIMIT del servidor. No se elimina cobertura de seguridad del motor legado para conseguir un verde artificial.

CI `44989689469` (fc4a7aa) compiló y ejecutó GameTests, pero FALLÓ con 16 regresiones. Varias exigían las habilidades retiradas (dominio/selección/megafrente). Se migran las de recuperación de cooldown y control semántico a trabajos nuevos sin dominio; las de seguridad del motor DomainFields/selecciones ahora lo invocan directamente. No se borran sus comprobaciones de permisos, conservación o liberación. La prueba de copia sísmica reveló además que el helper síncrono sólo avanzaba el reloj de ConnectedExcavation: ampliado a SignatureExcavation para poder terminar su asentamiento temporal. Se espera nueva validación; no declarar verde completo.

Perfilado opt-in `-Dspecialpickaxes.profileMining=true`: cada firma completada registra candidatos, inspecciones, roturas y tiempo acumulado/máximo de las transacciones nativas (incluye callbacks síncronos, no mide frame time ni tick total). Desactivado por defecto. Esta instrumentación todavía no es un resultado de rendimiento. Captura de bolsa revalida además mundo, posición y vida del actor después de listeners de spawn.

Perfil transaccional activado únicamente en el JVM de GameTests para recoger muestras reales en CI; no se activa en el mod del jugador. Registro identifica bolsa habilitada/deshabilitada. No extrapolar estas muestras sintéticas a FPS, TPS sostenido o hardware del usuario; el siguiente cierre debe incluir evidencia y limitaciones, no sólo límites teóricos.

CI `44990904730` (36118b2) FALLÓ con cinco pruebas de selección antigua; no es un SUCCESS parcial. Migradas a la API del componente regional preservando comprobaciones de propiedad, duplicados, pausa, análisis, drops y barreras. Añadido GameTest del contrato real nuevo de Paradox: SELECT rechaza región retirada, ACTIVATE abre cuña y rompe el objetivo sin bloqueo de velocidad, CANCEL inmediato termina trabajo. Revalidación completa pendiente.

CI integrado `44991966806` (e9408c5): diagnóstico Checks confirma **596 GameTests requeridos aprobados**, pero cliente FALLÓ tras 32 escenas activadas y la exportación completa también falló. No hay SUCCESS global. Descargas de logs/artefactos devuelven EOF en esta red; se obtuvo diagnóstico por Checks. La fixture final aún exigía 4096+ roturas y un punto fuera de la nueva brecha: contrato imposible con la reforma acotada. Migrada a huella exacta de Worldbreaker, volumen <=256 y pruebas de terreno externo/barreras intactas; escenario de relleno reducido de 51450 a 2028 bloques (no fabricar lag desde la propia fixture). La causa exacta del fallo de cliente todavía requiere revalidación: no atribuirla sólo a esa aserción sin log. Diagnósticos ampliados con primer error y log runtime para evitar que la cola de Gradle oculte el motivo.

Nueva fase de cliente para bolsa: interacción física Robot agacharse+clic derecho mirando al aire, comprobación servidor de menú y contenido, captura `pouch-menu.jpg`, cierre físico con Escape y marcador obligatorio POUCH_MENU_OK. No se simula openMenu desde la fixture; el almacenamiento de 17 diamantes es sólo preparación del escenario. Pendiente ejecución y revisión.

Bolsa: la vista muestra el total agregado en el nombre de cada material, no sólo el stack parcial visible. Clic derecho sobre la flecha alterna captura; la preferencia se conserva al reabrir. Primera apertura habilita captura sólo si aún no existe elección. Prueba de menú ampliada para preferencia persistente.

Añadida regresión física nueva de firma: recinto de bedrock sella agua/grava externas, la habilidad abre la celda, y sólo después se crea FallingBlockEntity de grava cuatro bloques encima. Comprueba aterrizaje/cosecha, drop nativo grava o pedernal y ausencia de entidad aún cayendo. Pendiente Forge; no se confunde con la prueba anterior de estado ya asentado.

Diagnóstico ampliado de `44993466586` (3c63fcd) confirma causa concreta del fallo de render: `ClientTooltipValidation` detectó que el texto de alternativa usaba la tecla primaria (O) en vez de alternativa reasignada (P), y la excepción se repetía en overlay. Corregidos textos `%3$s` para alternativa y `%1$s` para pausa/cancelación en los tres idiomas; test exige prefijo alternativo y ambas teclas resueltas. Checks también confirma 596 GameTests aprobados y muestras de perfil transaccional, pero el run NO tiene aprobación de cliente. No llamar fallo infra ni dar por terminado el mod.

Manual/tooltip ya no anuncian los modos materiales ni el control MODE para las firmas rediseñadas; la copia de Worldbreaker muestra el pico fuente sin un modo material retirado. Catálogo interno de modos se conserva por compatibilidad de datos y pruebas de motores legados, no como repertorio de habilidades nuevas. Etiqueta de cabecera cambia de minería frontal común a habilidad propia.

## Validación integrada confirmada

696e19c / CI 44995369324 SUCCESS: 216 JUnit, 597 GameTests y cliente real completo, incluidos controles Curios sin minería, apertura/cierre físico de bolsa, techos Ícaro, 96 bloques exactos Worldbreaker y loot Worldloom sin recoger. Evidencia revisada; no es aprobación universal de modpacks ni ausencia de lag. Ver STATUS para hash/tamaño y perfil sintético.

Seguimiento sólo de tests: mismo volumen Worldbreaker con bolsa desactivada y activada, conservación exacta world+stored y recuento de entidades. Prioridad explícita para captura de menú de bolsa en Checks. Pendiente CI; no sustituir JAR probado por recompilado de este seguimiento aunque producción sea idéntica.

Optimización de lectura de bolsa: las consultas internas ya no clonan toda la lista NBT por cada slot/contador del menú. El acceso es privado y sólo de lectura; inserción/extracción siguen copiando antes de escribir y los ItemStack retornados se deserializan por separado. Regresión nueva comprueba que mutar preview/retirada no modifica prototipo almacenado y que consultar no cambia NBT. Reduce asignaciones evitables, no acredita una cifra de TPS/FPS; requiere CI nuevo porque cambia producción.

Comparación confirmada en a3ef516 / CI 44997012546 SUCCESS, 598 GameTests: misma huella nativa de 96 bloques de piedra, sin bolsa 96 cobblestone / 96 entidades; con bolsa 96 cobblestone almacenadas / 0 entidades. Conservación exacta, sin usar aspiración posterior. Esto mide entidades añadidas al mundo, no elimina la construcción previa de ItemEntity ni demuestra FPS/TPS. Captura pouch-menu.jpg revisada: contenido correcto, título demasiado largo. Se acorta a «Bolsa de materiales» / «Material pouch» sin tocar modelos ni texturas. Cambio NBT de ed12cfe sigue pendiente validación por separado.

Cobertura adicional pendiente: rotura nativa de mena de diamante con bolsa y Seda I / Fortuna III; exige mena exacta con Seda, diamantes en rango nativo con Fortuna, agotamiento tras retirada y cero drops duplicados en el mundo. No compara tiradas aleatorias independientes como si fueran equivalentes.

Cierre de esta comprobación: 4897ed9 / CI 44999329270 SUCCESS, **216 JUnit y 600 GameTests**, servidor y cliente real completos. Seda/Fortuna y aislamiento de lecturas NBT aprobados; comparación 96 unidades conservadas / 96→0 entidades repetida. Título corto revisado en captura real de d1947fd. STATUS actualizado con hash/tamaño probados y límites; no publicación ni declaración de reforma global completa (identidad Curios/rendimiento representativo siguen abiertos).

## Diferenciación de activaciones Curios (pendiente CI)

Sólo once perfiles rediseñados; Iridium/Strata quedan exactamente con su activación Prisa I anterior, sin tocar sus hooks originales. Cada perfil dura 10 s con cooldown existente de 10 s, sin partículas de poción, sin trabajo minero ni movimiento forzado:
- Palimpsest: Prisa II; Choir: Resistencia III.
- Eventide: visión nocturna y respiración acuática; Paradox: Prisa IV y velocidad II.
- Interregnum: Absorción IV; Worldloom: Regeneración III.
- Ícaro: salto III y caída lenta (saltar sigue siendo una acción del jugador, no ascenso automático).
- Axiom: invisibilidad vanilla, no oculta equipo ni crea dominio.
- Exodium: velocidad III; Hellspec: resistencia al fuego y resistencia I.
- Worldbreaker: absorción II y resistencia II, o perfil de la fuente copiada.

La diferencia se basa en bonificaciones reales y niveles, no en contar textos/pruebas como habilidades. Textos breves sincronizados en tres idiomas. Regresiones exigen perfil exacto y no repetido entre los once, duración/límites/partículas, ausencia de cambios de terreno/desgaste/movimiento, copia de cada fuente y conservación de efecto externo más fuerte. Cada bonus revalida equipo tras callbacks Forge. No se afirma aún balance o rendimiento global.

Validación de perfiles confirmada: b479316 / CI 45032768317 **SUCCESS**. Evidencia descargada: 216 JUnit sin fallos/omisiones, **602 GameTests**, cliente real completo con CURIO_KEY_OK y POUCH_MENU_OK. Los once perfiles y copia aprueban; originales quedan Prisa I como antes de esta tanda. SHA/tamaño actualizados en STATUS. No publicación; los verdes no acreditan balance ni rendimiento global con modpacks.

## Ensayo de carga del planificador (pendiente CI)

Nuevo GameTest de ocho firmas Worldbreaker simultáneas en posiciones disjuntas. Cuatro rondas alternan captura apagada/encendida. Mide wall-clock alrededor de WorkQueue.tick completo (validación, permisos/roturas nativas, almacenamiento y feedback síncrono), reporta total/p50/p95/máximo y máximo de intentos; exige presupuesto global, fin completo sin pausas por drops y conservación exacta del botín. Limpia jobs/drops y restaura reloj entre rondas. Sin umbral temporal dependiente del hardware; no transforma una ejecución rápida en prueba automática de FPS.

Alcance limitado explícito: microbenchmark síncrono con FakePlayer, no tick entero del servidor ni física/ticking de entidades, envío real de paquetes, cliente/FPS, GC sostenido o modpack. Alternar rondas hace visibles diferencias de orden/JIT, no las elimina. No inferir causalidad de tiempos únicos ni prometer rendimiento universal.

Ensayo confirmado 4704717 / CI 45039589537 SUCCESS: 216 JUnit, **603 GameTests** y cliente real. Cuatro rondas de ocho firmas/768 bloques completan en 47 ticks sin pausas ni pérdida/duplicación; 128 intentos/tick como máximo, captura reduce 768→0 entidades. La bolsa tuvo algo más de coste inmediato acumulado que sin captura; no afirmar mejora de TPS/FPS ni ignorar ese coste. Tabla/método/limitaciones en PERFORMANCE-7.md. No cambia producción en esta tanda ni se publica JAR.

## Saturación de bolsa (pendiente Forge)

Inserción ahora retrasa la copia completa de la lista NBT hasta aceptar material; rechazar por entrada/tipos llenos no clona datos que luego descarta. Se conserva copy-on-write en operaciones aceptadas. Nueva regresión llena 64 tipos × 4096, rechaza 256 stacks alternando tipo existente lleno/nuevo, y ejecuta firma nativa con bolsa saturada: exige terminar, todo overflow al mundo y todas las entradas intactas. No cambia capacidad, drops, modelos ni texturas; no hay estimación de FPS por esta optimización de asignaciones.

CI 45047874969 / 9225de6 falló antes de compilar: Maven Central devolvió HTTP 429 al resolver slf4j-simple 1.7.30. No es un resultado de las nuevas pruebas. El diagnóstico Checks conserva el error. Reintento por API no autorizado para la integración (403 actions rerun); este seguimiento documental dispara una verificación nueva sin cambiar dependencias ni producción. Último verde completo sigue siendo 4704717 / 45039589537 (603 GameTests).

Saturación confirmada: 047fd43 / CI 45048228736 SUCCESS. **216 JUnit, 604 GameTests**, cliente real completo. Marcador POUCH_SATURATED confirma 64 tipos/262144 unidades intactas, 256 rechazos y 96 drops nativos de overflow al mundo tras terminar firma. El fallo Maven 429 anterior no se ocultó ni se contó como test aprobado; el nuevo run valida el cambio. STATUS actualizado con JAR probado no publicado. Pendientes generales de rendimiento real/red y balance siguen abiertos.

## Ticks posteriores de loot (pendiente CI)

Nuevo ensayo `PersistentLootLoadGameTests`: cuatro rondas ABBA (sin/con/con/sin captura) con la misma firma de 96 bloques. Tras completar excavación, deja avanzar 70 ticks naturales de nivel, descarta primeros 20 y mide START→END de LevelTickEvent. Cuenta ítems y unidades tras caída/fusión natural; exige al menos 40 muestras y tickCount>=20 de entidades sobrevivientes sin bolsa, para no medir entidades en chunks inactivos. Fuerza temporalmente 3×3 chunks de ambos escenarios y restaura sólo los que el ensayo forzó. Piso bedrock contiene física; no teletransporta/congela/tickea manualmente los drops. Limpieza de listener/chunks/jobs/entidades en éxito y fallo.

Es tiempo de nivel real tras excavación, no del tick completo de servidor ni de red/clientes reales, y GameTestServer puede avanzar sin esperar 50 ms por tick. No afirmar FPS/TPS ni causalidad estadística de cuatro rondas; publicar también entidades remanentes porque se fusionan naturalmente. Producción/modelos/texturas sin cambios en esta tanda.

Corrección de texto detectada durante auditoría: restablecer copia todavía anunciaba «seis modos» retirados de Worldbreaker. Las dos frases de ayuda/confirmación ahora dicen habilidades propias en los tres idiomas. Regresión local rechaza esa promesa obsoleta. Sin cambio de mecánica/modelos/texturas.

CI 45051599686 (a3d6436) FALLÓ en nueva prueba: conservación tras ticks naturales, no compilación/infra. La fixture sólo tenía piso y no aislaba fluidos del mundo de pruebas; no se atribuye aún toda la diferencia a ello sin conteos. Se sustituye por cámara seca cerrada de bedrock/aire fuera de huella, manteniendo caída/fusión nativas. Diagnóstico registra cantidades iniciales/finales antes de aserción. Ningún resultado temporal de ese run se considera validado. Pendiente revalidación, sin tocar captura productiva para esconder la pérdida observada.

69d49e2 / CI 45052885056 FALLÓ: conteos nuevos muestran 96 entidades al inicio y 198 unidades/130 entidades al final sin bolsa. No es «loot perdido» ni prueba de duplicación de captura (está apagada). La consulta incluía exterior/techo del recinto donde pueden caer materiales de fixtures previas al nivel de trabajo +100. Se acota al interior seco y se eleva la escena +128, dentro de límites de construcción; no se cambia cantidad esperada (96), no se filtran drops por UUID para esconder duplicación. Diagnóstico conserva ambas cantidades; pendiente revalidación antes de interpretar tiempos.

Recinto aislado validado: 8b2b193 / CI 45054553819 SUCCESS, **216 JUnit, 605 GameTests y cliente real**. Las cuatro rondas conservan 96 unidades: sin bolsa 96→24/25 entidades tras física/fusión, con bolsa 0. Tabla íntegra en PERFORMANCE-7.md. Los tiempos muestran deriva fuerte y última ronda sin bolsa más rápida que ambas con bolsa: no atribuir mejora TPS/FPS. Se documentan límites y fallos anteriores, no se maquillan. 179 pruebas Python locales (1 omitida), 25 recursos. Sin publicación ni cambio de modelos/texturas.

## Búsqueda de material sin reconstrucciones ajenas (pendiente CI)

Inserción consulta primero el ID guardado mediante ResourceLocation/registro de ítems, igual que ItemStack.of; sólo deserializa el prototipo cuando coincide el tipo. Conserva comprobación completa ItemStack.isSameItemSameTags, límites y copy-on-write. No es comparación textual de IDs: se preservan IDs sin namespace de datos antiguos. Evita reconstruir hasta 63 stacks/capacidades ajenas por inserción en tabla diversa, sin caché persistente ni invalidación adicional. Nueva regresión llena 64 tipos, hace coincidir último con ID legacy, conserva otras 63 entradas y retira cantidad exacta una vez. No hay porcentaje de TPS/FPS atribuido a este cambio; requiere verde nuevo.

Búsqueda optimizada confirmada: 75b9189 / CI 45058964029 SUCCESS. **216 JUnit, 606 GameTests y cliente real**, incluidos conservación posterior a física, saturación/overflow, Seda/Fortuna, aislamiento NBT y nueva coincidencia final/ID legacy. Evidencia descargada y STATUS actualizado con hash/tamaño probados. 179 Python locales (1 omitida), 25 recursos; sin publicación ni cambios de modelos/texturas/originales.

## Menú vivo y retirada de vista obsoleta (pendiente CI)

La vista de bolsa abierta ahora detecta cambios del contenido/preferencia al hacer broadcast vanilla y refresca sin exigir clic. Usa identidad opaca de la lista NBT reemplazada por las escrituras copy-on-write existentes; sin revisión persistida, caché de materiales global ni hash/copia de 64 tipos cada tick. Si no cambia contenido, no reconstruye stacks de exposición; cambios de NBT ajenos no invalidan la vista. Una escritura cruda in-place de terceros a materialPouchV1 no está cubierta por ese token: no se promete compatibilidad universal fuera de la API de almacenamiento.

Clic que detecta almacenamiento cambiado desde la vista servidor sólo refresca, no retira otro material que ocupó el índice. Esto no sustituye el protocolo vanilla de stateId ni pretende resolver toda carrera de latencia cliente. Regresiones nuevas: 20 broadcasts sin reconstrucción, material/cantidad añadidos visibles sin clic, preferencia actualizada y slot desplazado no retira el nuevo tipo hasta segundo clic explícito. Menú sigue de sólo retirada, cursor vacío. Sin cambios a modelos/texturas/originales.

Menú vivo confirmado: 01055ce / CI 45061754599 SUCCESS. Evidencia descargada: **216 JUnit, 608 GameTests, servidor y cliente real** con POUCH_MENU_OK. Dos regresiones nuevas aprobadas de actualización sin clic/idle estable y rechazo de retirada con lista desplazada; conserva pruebas anteriores de saturación, física, Seda/Fortuna, deserialización y overflow. STATUS actualizado con fuente/hash/tamaño probados, sin publicación ni cambios de modelos/texturas/originales. No atribuir TPS/FPS a esta corrección de interfaz.

## Saltar feedback retirado en firmas (pendiente CI)

WorkQueue conserva impactos/finales visibles de AbilityVfx y evita sólo para SignatureExcavation la rama antigua cada cuatro ticks: burst/starfall/rephase antiguos llaman AbilityVfx.retired, que no emite, pero reservaban presupuesto y hacían trabajo de preparación. No se cambia esa ruta en Iridium/Strata ni otros programas legados. Nueva regresión ejecuta las once firmas con tickCount múltiplo de cuatro y comprueba objetivo roto, job terminado y 4095 unidades restantes del presupuesto legacy tras cebarlo con 1/4096. Contrato estático preserva impactos visibles anteriores y ramas originales. No se eliminan partículas visibles ni se atribuye un porcentaje de TPS/FPS.

Feedback retirado validado: 1581305 / CI 45069864077 SUCCESS. Evidencia descargada confirma **216 JUnit, 609 GameTests y cliente real**. Las once firmas completan sin consumir el allowance de aura legacy; contratos de impactos visibles y ramas originales conservados. 180 Python locales (1 omitida), 25 recursos. STATUS actualizado con fuente/hash/tamaño probados. No afirmar ahorro de paquetes de una rama que ya emitía cero, ni porcentaje de FPS/TPS. Sin publicación ni cambios de modelos/texturas/originales.

## Activación parcial de Curios y cooldown (pendiente CI)

Los once perfiles rediseñados reservan cooldown antes de aplicar el primer efecto, porque MobEffectEvent.Added puede revocar equipo o retaggear una copia después de otorgar el primer bonus. Antes retornaba false sin cooldown, permitiendo repetir ese beneficio parcial al reequipar. Se siguen revalidando fuente/vida entre efectos; no se borra indiscriminadamente el primer efecto (podría fusionarse con uno ajeno). Iridium/Strata conservan orden previo por protección explícita. Regresiones simulan revocación Hellspec y retag de copia Ícaro: sin segundo bonus, cooldown de fuente original registrado, sin retry gratis y retry normal tras expirar. No cambia perfiles/niveles/duración ni añade minería Curios.

Cooldown parcial confirmado: 3e42870 / CI 45399274218 SUCCESS. Evidencia descargada: **216 JUnit, 611 GameTests y cliente real**, con CURIO_KEY_OK/POUCH_MENU_OK. Revocación y retag durante primer bonus conservan cooldown fuente, impiden segundo efecto/retry gratis y permiten retry tras expirar. 180 Python locales (1 omitida), 25 recursos. STATUS actualizado con fuente/hash/tamaño exactos probados. No se publica JAR ni se cambian originales, modelos o texturas. Esta es una corrección de activación/abuso, no una mejora de FPS/TPS ni una nueva habilidad.

## Escritura estructural de bolsa (pendiente CI)

Las escrituras aceptadas reemplazan la lista como antes (mantiene token de menú), pero reutilizan referencias a entradas no modificadas y clonan sólo la entrada cuya cantidad cambia. Añadir/quitar tipos no clona entradas ajenas. Invariante privado: ninguna entrada compartida se modifica in-place; toda modificación reemplaza entrada/lista. Deserialización de prototipos recibe copia del NBT del ítem para evitar que normalización/capacidades de ItemStack.of muten el prototipo guardado. No se comparte almacenamiento con stacks retornados o guardados/cargados.

Regresiones nuevas: identidad de entradas ajenas reutilizada, snapshots previos intactos tras inserción/reinserción/extracción parcial/remoción, checkpoint guardado/cargado independiente y 400 operaciones deterministas comparadas con modelo de referencia completo (cantidades, orden, capacidad, overflow, cursor no implicado). Se conserva cobertura de menú vivo. Es reducción estructural de copias profundas, no medición de TPS/FPS ni nueva habilidad; no cambia capacidad/formato NBT/modelos/texturas/originales.

Cobertura de aceptación adicional del cambio estructural: menú real servidor con 64 tipos/3 páginas, mapeo de los 64 índices, slots vacíos finales, retirada de los 12 tipos de última página, compactación 3→2 páginas con clamp y wrap, entrega exacta una vez y otras 52 entradas intactas. Pendiente mismo seguimiento Forge; no es una habilidad adicional ni una afirmación de rendimiento.

Escritura estructural y paginación confirmadas: 77a4670 / CI 45407719792 SUCCESS. Evidencia descargada: **216 JUnit, 614 GameTests y cliente real**, CURIO_KEY_OK/POUCH_MENU_OK/ICARUS_CEILINGS_OK. Tres regresiones nuevas aprueban snapshots, modelo de 400 operaciones y 64 tipos/tres páginas/compactación. STATUS actualizado con hash/tamaño exactos probados. Cotejo global en ACCEPTANCE-7.md distingue requisitos implementados de evidencia aún faltante (rendimiento end-to-end, balance y compatibilidad universal). No se publica JAR ni se cambia arte/originales.

## Menú vivo en cliente real (pendiente CI)

La fase física de bolsa mantiene abierta la GUI tras capturar sus 17 diamantes. Sólo entonces el servidor inserta 3 diamantes/5 lingotes mediante PickaxePouch, sin escribir slots visuales. Un probe CLIENT-only lee slots reales en ScreenEvent.Render.Post, exige 20/5 y nombres agregados durante 10 frames estables, y confirma atómicamente por archivo efímero. Servidor espera esa confirmación antes de pedir nueva captura y Escape físicos; verifica cantidades/cursor al cerrar. El cliente no altera slots ni simula paquetes de actualización. Marcadores y captura live son obligatorios para aprobar client_smoke.

Cubre sincronización nativa del servidor integrado y renderizado del menú abierto, no sólo estado servidor. La conexión integrada puede ser local/in-memory: NO es benchmark TCP, conteo de bytes, latencia externa ni FPS/TPS. Código de fixture excluido del JAR. Cuatro contratos Python complementan, no sustituyen, el cliente real. No se cuenta como nueva habilidad ni como optimización productiva.

Sincronización/render integrado confirmados en 577582c / CI 45415875250 SUCCESS: 216 JUnit/614 GameTests y cliente real con POUCH_LIVE_RENDER_OK (10 renders estables, 20 diamantes/5 lingotes), POUCH_MENU_UPDATED y cierre POUCH_MENU_OK. Capturas reales inicial/live revisadas: 17→20 diamantes y nuevo slot con 5 lingotes. 184 Python locales (1 omitida), 25 recursos.

Seguimiento adicional pendiente: codec real de ClientboundContainerSetSlotPacket con bolsa de 64 tipos/262144 unidades. Exige framing y NBT exactos tras write/read, snapshot de paquete encolado independiente de cambios posteriores, modificación de un contador de ancho fijo e independencia de copia decodificada. Registra bytes vacíos/llenos/cambio, sin llamarlo prueba TCP/latencia/ancho de banda ni atribuir FPS/TPS. Fixture excluida del JAR.

Resultado codec aa825b5 confirmado en b3737d8 / CI45420018800 SUCCESS: 216JUnit/615GameTests/cliente real. Payload25→3912bytes lleno;3912bytes al cambiar cantidad. Snapshots y aislamiento aprobados. Primer run45419913390 falló dependenciaMaven429, no aserción.

Siguiente optimización implementada, pendiente CI: menú lee una SlotView validada/detached por slot en lugar de deserializar preview y volver a hacerlo en amount. Mantiene rechazo de datos inválidos, copia del prototipo y total completo independiente de stack visible. Nueva regresión menú4096→stack64/nombre4096, seis corrupciones rechazadas sin reescribir datos, recuperación y cursor vacío. No cache global ni cambio de red/capacidad; no se atribuye FPS/TPS.

Lectura única por slot (3ba3f77) aprobada en CI45438613414 SUCCESS:216JUnit/616GameTests/cliente real con bolsa viva10frames20/5. Evita segunda reconstrucción del prototipo al refrescar cada slot visible; total4096/icono64 y seis corrupciones sin reescritura aprobados. Sin benchmark causal ni ahorro de tráfico atribuido. 184Python(1omitida),25recursos,secret-scan528 locales aprobados.

Refresco incremental implementado, pendiente CI: token opaco por entrada bajo contrato copy-on-write. El menú conserva displays detached de entradas idénticas en el mismo slot; sólo deserializa entradas cambiadas/desplazadas y limpia los slots eliminados. Cambiar captura reconstruye el control, no los materiales. Conserva token global para rechazo de clic obsoleto, paginación y validaciones del lector. No soporta NBT cruda mutada in-place por terceros (mismo límite previo). Nueva regresión con actualización, toggle, append y compactación; las pruebas existentes de tres páginas→dos y clic obsoleto siguen obligatorias. No se atribuye reducción de paquetes, FPS/TPS ni tráfico delta a reutilizar displays servidor.

Refresco incremental c0bf7e5 validado: CI45444309796 SUCCESS,216JUnit/617GameTests/cliente32escenas64tooltips,bolsa viva10renders20/5 y cierre físico. Se conserva identidad de displays no afectados, se reconstruyen desplazados/cambiados, y se vacían eliminados; paginación y protección de clic obsoleto aprobadas. Coste evitado de reconstrucción servidor, no benchmark causal de FPS/TPS ni ahorro de red. Local184Python(1omitida),25recursos,secret-scan528 PASS.

Optimización de VFX implementada, pendiente CI: cast/excavation calculan una base yaw inmutable por ráfaga, no una normalización/vector forward/right por partícula. La fórmula y orden de operaciones de cada punto permanecen iguales; no se cambia cantidad, presupuesto, destinatario, partícula, forma ni alcance. Regresión JUnit compara bits de cada coordenada con fórmula anterior, 13 siluetas primarias/secundarias ×16puntos ×107direcciones (verticales/cero/umbral y100aleatorias semilla749123). No se modifica comportamiento de habilidades originales/modelos/texturas. El ahorro local de preparación no acredita FPS/TPS o reducción de paquetes.

Base yaw por ráfaga aprobada en488215b/CI45453539106SUCCESS:217JUnit/617GameTests/cliente32escenas64tooltips y bolsa viva. Equivalencia bit a bit de44512transformaciones, sin modificar cantidad/tráfico de partículas ni habilidades originales.184Python(1omitida),25recursos,secret-scan528PASS locales. Ahorro de preparación geométrica, no benchmarkFPS/TPS; rendimiento causal global y balance siguen pendientes.

Cache de coordenadas locales de impactos/finales implementada, pendiente CI: RelicWorkShape construye tablas privadas de312Vec3 inmutables (13formas×[8impacto+16final]) una vez. Emisiones posteriores sólo indexan la tabla; orientación/traslación permanecen por evento y no se cachean jugadores/mundos/posiciones. No devuelve arrays ni cambia partículas, cantidad, presupuesto o habilidades. JUnit compara cada coordenada bit a bit con copia independiente de la fórmula anterior, comprueba reutilización de identidad e inmutabilidad tras add/scale; tests de formas únicas/límites/índices siguen. No se acredita FPS/TPS ni reducción de paquetes por evitar trigonometría local repetida.

CI45469198953/fa6f9ef: compilación/JUnit y617GameTests aprobados, pero ejecución global FAIL antes del cliente: servidor empaquetado generó mazmorra vanilla con `MonsterRoomFeature: Failed to fetch mob spawner entity at (-12,-11,-109)`; validador estricto de logs lo rechazó. No atribuirlo al cache ni marcar cliente aprobado. Fixture de arranque ahora usa semilla749123, plano plains de3capas, sin estructuras/features/lakes. Su fin es arranque/IDs/guardado/cierre del JAR; no acreditar generación survival. No se cambian GameTests de excavación ni detector de errores; nueva regresión exige que el error vanilla siga rechazándose y parsea configuración de fixture. Resultado completo pendiente nuevoCI.

Puntos locales precalculados confirmados en5e7a45f/CI45471762752SUCCESS:218JUnit/617GameTests/cliente32escenas64tooltips y bolsa viva10renders20/5. Tablas312Vec3 privadas, coordenadas exactas e inmutabilidad aprobadas.186Python(1omitida),25recursos,secret-scan528localesPASS. Primer run45469198953 falló por error de generación vanilla en smoke empaquetado; fixture plana reproducible sin relajar escáner ni modificar GameTests mineros. No confundir smoke plano con compatibilidad de generación survival. Rendimiento causal y balance global siguen abiertos; no publicación.

Revisión del seguimiento de caídas: encontrado presupuesto sobrante en último turno inicial. attemptsPerTick devolvía16 aunque quedasen1–15celdas planificadas; sobrante podía reexaminar inmediatamente celdas recién abiertas (hasta15intentos), antes del turno de asentamiento. Se limita turno inicial a min(16,celdas restantes). El siguiente turno mantiene vigilancia, límite64roturas/40ticks/deadline160 y presupuesto global; sin pausas por loot. Regresión nueva cubre22variantes, exactitud de intentos iniciales y vigilancia posterior de celda real rota. Pruebas de grava física y aparición tardía siguen obligatorias. PendienteCI; no atribuir mejoraFPS/TPS.

Transición inicial→asentamiento validada en3ad309c/CI45476450660SUCCESS:218JUnit/618GameTests/cliente32escenas64tooltips/bolsa viva10renders20/5. SIGNATURE_PHASE_BUDGET variants=22 redundant_transition_attempts_avoided=144. Exactitud de intentos en cada turno inicial y vigilancia posterior de celda rota aprobadas; grava física/tardía y límites globales siguen verdes. Hasta15intentos evitados por transición parcial, no por tick sostenido ni ahorroCPU medido. Regresión sólo llama succeed tras comprobar todas las variantes.186Python(1omitida),25recursos,secret-scan528localesPASS. Rendimiento causal/balance/modpacks siguen pendientes; no publicación.

Siguiente hueco de validación abordado, pendiente CI: carga de16firmas mixtas (once fuentes, primarias/secundarias) con bolsa y límite global por defecto192. A diferencia del ensayo8jobs/max128, exige alcanzar realmente el límite, no superarlo, rotación acotada por trabajo activo, cero pausas por loot, huella completa y conservación exacta por jugador además del agregado. Mantiene medición previa8jobs sin sustituirla; no modifica algoritmo/config ni habilidades. Avanza reloj sólo en fixture síncrona/restaura finally; no es tick servidor completo, benchmarkCPU/TPS/FPS/red ni prueba16clientesTCP.

Primer ensayo bfdd413/CI45484474986 FAIL: cantidad almacenada del jugador0 coincide con su huella, pero comprobación de entidades vecinas no vacía. No atribuir a duplicación ni asumir contaminación sin aislar. Fixture amplia16×32 se traslada4096Z y a maxBuildHeight−48; prepara todos los trabajos antes de arrancar ninguno y exige baseline de cero entidades en las16AABB. Comprobación final sigue contando todas las entidades, sin filtro de tipo/UUID y sin cambiar conservación. Pendiente segundoCI; último estado completo probado sigue3ad309c.

Carga mixta f14d6fd confirmada CI45486767302SUCCESS:218JUnit/619GameTests/cliente real. SATURATED_MIXED_LOAD jobs=16 blocks=1037 stored=1037 ticks=52 saturated_turns=43 max_attempts=192 max_service_gap=2 service_bound=3. Cero entidades iniciales/finales y conservación por trabajo. Incluye inspecciones de asentamiento, no192roturas/tick.186Python(1omitida),25recursos,secret-scan528localesPASS. Rendimiento causal, balance y modpacks siguen pendientes; no publicación.

Compatibilidad botín implementada, pendienteCI: captura deja nativas entidades ItemEntity con nombre custom, Forge persistent data no vacía o subclase custom, aunque el stack sea ordinario. Evita perder significado a nivel entidad al guardar sólo ItemStack; no serializa entidades en ruta caliente. Regresión listenersForgeNORMAL antes de capturaLOWEST: nombre, datos persistentes y reemplazo por subclase conservan instancia/datos/unaunidad en mundo/bolsa vacía; tras retirar listener, control ordinario vuelve a bolsa sin entidadduplicada. No promete detectar toda capability/metadata arbitraria ni listeners posterioresLOWEST. OriginalesIridium/Strata sin cambios.

Exclusión conservadora de botín con metadata de entidad confirmada7ac57b8/CI45493428135SUCCESS:218JUnit/620GameTests/cliente32escenas64tooltips/bolsa viva10renders20/5. Nombre,persistent dataForge y subclasecustom permanecen nativos con instancia/datos/unaunidad conservados; control ordinario posterior se captura una vez. No serialización completa de entidad por drop ni garantía universal sobre capabilities/listeners. Puede aumentar entidades nativas con esos mods deliberadamente para no perder significado.186Python(1omitida),25recursos,secret-scan528localesPASS. Saturación mixta sigue1037/1037,max192,intervalo2. Rendimiento causal/balance/modpacks siguen pendientes; no publicación.

A petición «Sigue y pasa shell», prerelease experimental7.0.0-dev.1 publicada:45501071537SUCCESS,release test-7.0.0-dev.1-45493428135,binario exacto7ac57b8 sin recompilar,1010605bytes/SHA2566f64e4bb2edd22be02aa96de1da1e6971f75cdac4f5c5c018a706293b42f1237. Noalpha.60/estable ni cierre de reforma. Shell seguro para instancia test-1; rendimiento causal/balance/modpacks pendientes.

## Reapertura por feedback directo del jugador (posterior a dev.1)

Dev.1 NO aceptada como repertorio OP/épico. Usuario reporta Ícaro secundario limitado/sólo un bloque/caída, primario insignificante, movimiento de mano persistente, secundarias NO deben ser primarias ampliadas, Faultsong insatisfactorio y barrera Stasis anterior preferida. Se revoca la dirección de variantes geométricas como diseño aceptado. No publicar otra versión ni usar conteos de tests como sustituto de utilidad.

Primera corrección implementada pendienteCI: ruta primaria real de Stasis vuelve a DomainFields/barrera original visible (radio16 o modo móvil2), con revalidación de contexto tras permiso, en lugar de SignatureExcavation. Test real exige dominio activo/ningún WorkQueue/terreno intacto. Re-equip de ArtifactItem sólo se dispara al cambiar slot o tipo de ítem, no cada modificación de NBT de progreso/cooldown/bolsa: regresión comprueba fin/idle y cambios reales. No modifica modelos/texturas. No se declara solucionado el ascenso ni Faultsong ni el repertorio secundario; requieren rediseño sustantivo siguiente, no simplemente agrandar cortes.

Causa Ícaro localizada: IcarianFlight dura32ticks y MAX_RISE14, además de lease espacial3D32bloques; protección custom reduce80% daño y sólo120ticks, no garantiza aterrizaje. Primario específico IcarianWingcut queda interceptado por SignatureExcavation. Estos límites no cumplen salida desde profundidad a superficie. Rediseño debe conservar física/noTP, permisos/cosechabilidad, interrupción segura, bucle hasta salida alcanzable y protección hasta aterrizar; probar pozo profundo/techo real, no sólo dos placas superficiales. Faultsong y secundarias necesitan acciones distintas, no fan frente a fan más grande. Permanecen pendientes.

Ícaro rehecho en código, pendienteCI: primario vuelve a IcarianWingcut antes de interceptores genéricos (alas32bloques de profundidad, no corte3bloques). Secundario detecta altura de superficie por heightmap de columna cargada y asciende físicamente hasta3bloques por encima; destino no baja al excavar el techo. Límite3D32 cambia a tetherhorizontal32, detección de desplazamiento externo por paso4 sigue; subterráneo tiene deadline1200, sin cap14; impulso corto32/14 sólo si ya estaba a cielo abierto. SinTP, sin romper líquidos/máquinas/protegidos y con lease/cosechabilidad/claims originales.

Protección de aterrizaje independiente: guard acotado128, mismo actor/dimensión, vence4000ticks desde último impulso o al aterrizar; cancelación/cambio de herramienta no lo elimina. Refresca caída lenta y cancela daño de caída, no sólo80% de reducción temporal. Logout/dimensión/muerte limpian con forget; stop del usuario sólo termina empuje. Protección no se borra al desaparecer el buff. Casos de permisos/techo/externalTP permanecen obligatorios.

Validación nueva: FakePlayer con movimiento nativo/collisiones atraviesa57bloques continuos y sube64, conserva57loot y consume guard al aterrizar; complemento, no cliente. Cliente survival real se cambia de2placas a53capas continuas104..156; exige salida>=159.98, paso<=2.5, esperar descenso físico/aterrizaje sin curar ni reposicionar, salud intacta, marcadoresSURFACE/LANDING obligatorios. No publicar hasta aprobar. Corrige cuatro fixturesStasis que todavía exigían la línea minera rechazada: mantienen recuperación de cooldown/input/cancel pero ahora dominio activo/cola vacía. CI anterior31a93d6falló exactamente esas cuatro, no se oculta como aprobado.

Cliente de pozo profundo exige además53unidades nativas exactas entre inventario y mundo: no confundir recogida survival con pérdida de loot. Cámara sellada lateralmente, limpia y sin ítems iniciales antes de activar; no se elimina ni inyecta loot durante vuelo/descenso. MarcadorICARUS_NATIVE_LOOT_OK obligatorio. Guías ES/ES-UY/EN actualizadas: alas primarias32de profundidad y secundario superficie/aterrizaje, con bloqueos de seguridad conservados. No corrige aún Faultsong ni todas las demás secundarias; no publicación.

CI45824957713/00ccb0a: compilación y624GameTests aprobados, cliente falló antes de Ícaro por aserción obsoleta que prohibía todoDomainFields en Stasis. Se reemplaza por dominioactivo/duraciónpositiva/colaminera vacía y marcadorSTASIS_BARRIER_OK requerido. No acredita aún ascenso real ni rendimiento; fallo preservado en evidenciaCI.

Faultsong: se retira de los interceptores genéricos de entrada (sin borrar clases antiguas de compatibilidad). Primaria frenteFAN autorado32de profundidad/anchura creciente hasta49/espesor5, bajo WorkQueue global y permisos/loot nativos; no pequeña cruz de2capas. Secundaria NUEVA onda sísmica no minera: radio24, hasta32mobs hostiles seleccionados con inspección1024, daño24 por playerAttack nativo (armadura/eventos respetados), ralentizaciónV100ticks y lanzamiento. Sin jugadores/animales/aliados, sin explosión real/fluidos/terreno/loot, sin duplicar minería primaria. Permiso en origen y cada objetivo y revalidación del actor tras callbacks. Sin jobs persistentes/entidades visuales, tres anillos48partículas bajo presupuestoVfx compartido + un sonido. Casos sin enemigos siguen siendo una activación visual real con cooldown normal. Esto no es Curios: equipados conservan resistenciaIII sin mundo/daño.

Pruebas nuevas por CI: primaria real exige punto distante20frente/16lateral; secundaria real desde ArtifactSkills.use exige daño/lanzamiento/slow a zombie, vaca y zombie remoto intactos, terracota intacta y cola vacía. Guías ES/ES-UY/EN ahora separan frente minero y onda de control. Pendiente compilar/ejecutar Java;186Python no acredita utilidad jugable ni rendimiento. No publicar ni dar por cerradas las demás secundarias.

CI46180396422/f90f822 SUCCESS:624GT y cliente real aprobados. Evidencia descargada/tmp/icarusok: STASIS_BARRIER_OK remaining1199 (ambosmodos); ICARUS_SURFACE_OK rise60.330400094985464; ICARUS_NATIVE_LOOT_OK world0/inventory53/total53; ICARUS_LANDING_OK; FLIGHT_OK rise62.13654209108839/maxStep1.3076000118255706. Es salida y aterrizaje reales de fixture de53capas, noTPS/FPS ni garantía ante toda geometría/servidor. No publicación.

CI46180573776/aa70417 FAIL4GT: tres contratos antiguos aún exigían minería para secundariaFaultsong (incluido ecoWorldbreaker y cancelación de job que ya no existe); se actualizan a terreno intacto/colavacía/cooldown, manteniendo prueba sin carga de chunk remoto. El cuarto es nuevo combatezombie: fixture estaba desplazado8192 a chunks no necesariamente visibles para consulta/permisos. Se trae a zona cargada del test, exige alta nativa y chunk cargado, imprime salud/slow/motion en fallo. Esto es hipótesis de fixture, no fallo declarado resuelto hasta nuevoCI. Prueba anterior choirMiningOnly sí detectó daño/movimiento real y por eso falló; no se restaura conducta rechazada para satisfacerla.

Faultsong cliente real añadido (pendienteCI): tras Ícaro, fixture survival con zombie100hp/cascoantisol/vaca/terracota. Espera30ticks de tracking y pulsaX víaRobot/red, nunca invoca habilidad desde fixture. Exige cooldown servidor y víctima dañada+slow+lanzada, vaca sana, terracota intacta y cola vacía. Screenshot y marcadorFAULTSONG_QUAKE_OK obligatorios, deja20ticks para captura y limpia criaturas antes de seguir. Complementa GameTests, no reemplaza ni acreditaTPS. GameTest de densidad40hostiles exige exactamente32golpeados/ralentizados; claim test ahora exige callback de objetivo exactamente1 (no basta que no haya daño si consulta omitió objetivo).

Alba secundaria nueva en implementación: **Renacer Solar**, no segunda excavación ni radar. Restaura portador y hasta32jugadores de su equipo a24bloques; cura por heal nativo (vetoForge/vida máxima modded respetados), limpia sólo veneno/marchitamiento, apaga; AbsorciónIV y resistenciafuego600ticks/RegeneraciónIV200ticks. Sin terreno/loot/WorkQueue, no curar enemigos/animales/jugadores ajenos. Selección1024inspecciones/32aliados, origen y objetivo con permiso y revalidación actor/dimensión/equipo/rango tras callbacks; veto healing no se sustituye por setHealth. Tres anillos16partículas bajo presupuesto compartido, nada tickeando por habilidad. Curios intacto; primaria de superficie intacta; Worldbreaker copia la restauración, no vieja nova.

Pruebas nuevas: rescate3hp+veneno+wither+fuego→curación/limpieza/protección; permisosdenegados sincooldown; vetoLivingHealEvent mantiene3hp; aliadoequipo recibe/ajeno no. Fixtures antiguos de entrada secundaria actualizados a efectos/terreno intacto/cooldown/eco; prueba de seguridad de primitivaSolarRupture.NOVA llama explícitamente esa primitiva heredada, no afirma que sea el nuevo controlX. Cliente survival añade fixture10hp/veneno/fuego trasFaultsong, espera teclaX real y exige saludmáxima/limpieza/protección/terreno intacto/colavacía antes de marcadorSOLAR_RENEWAL_OK obligatorio. PendienteJava/CI: pruebasPython no acreditan runtime. No publicar esta tanda ni cerrar reforma.

RenacerSolar CI46208593699/078b2cd SUCCESS:218JUnit/633GT y cliente real completos; evidencia/tmp/solarok, marcadorSOLAR_RENEWAL_OK health20 cleansed/protectedtrue terrainintact. No medición de balance oTPS, no publicación. No claims de capacidades Curios nuevas: equipados sin mundo intactos.

Worldloom secundaria siguiente: **Calzada tejida**. Nueva entrada antes deSignatureExcavation; promueve geometría arquitectónica pagada de regressiones a producción, elimina duplicación de planificador en tests. Desde pies/dirección sinraytarget: puentehasta64columnas, agachadoancho3 (máximo192celdas), escalerasvanilla suben/bajan segúnpitch (descenso>35grados). Sólo materialinerte/escaleras secas sinNBT de mano secundaria; paga1porbloque survival, nunca reservas inventario ni bolsa; gravedad(grava/arena)rechazada para no construir un suelo que caiga. Sin reemplazar sólidos/líquidos/contenedores, despeje2bloques en TODAS variantes; una fila obstruida acaba planificación. Cada paso usa WorkStep.BridgePlace/WorldSafety conclaims/revalidación/nativoForgePlace/rollback/cobroexacto; falla→termina sin saltarhuecos. Cola/presupuestoglobal y tether originales;Curios noinvoca construcción;Worldbreaker copia arquitectura no minería.

Cobertura existente de puentes/escaleras/ancho3/64bloques/rollback ahora delega al código vivo; primeras4activaciones usanArtifactSkills para demostrar dispatchreal/sincooldownsiNBT inválido. Nuevo test copiaWorldbreaker pagatres/no colaextra, callbackreentry+movimiento noobra/no cobro, rechazograva. Cliente survival posterior aSolar: XRobot/red debe construir9celdas pagando9manoizquierda, reserva64intacta, cofreobstáculo intacto y sin cola al acabar; marcadorWORLDLOOM_CAUSEWAY_OK obligatorio. Pendiente compilación/runtimeCI; controlesPython no equivalen a validaciónJava. Sin publicación ni cierre global.

CI46211347967/64c7aac FAIL7GT, Java compila. Seis fixturesnarrowbridge históricos sólo vaciaban suelo y no despeje2bloques, ahora exigido por código vivo para todas variantes; fixtures se vacían hasta cabeza en vez de retirar seguridad. Pruebas nuevas de copia/callback/gravedad y existentes escaleras/ancho3 no fallaron. Séptimo contrato obsoleto exigía extracción copiada sinmaterial; ahora afirma falta de material rechazada sin minería/cooldown y conserva menadiamante. Caso positivo de copia constructora con pago ya cubierto en WorldloomCausewayGameTests. Pendiente nuevaCI: no se declara corregido sólo por Python.
