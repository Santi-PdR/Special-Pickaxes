# Reforma 7: cotejo de requisitos y evidencia

Fuente integrada probada: `7ac57b865208098355fc88f6121b49aea58029bb`, Forge verification **45493428135 SUCCESS**: 218 JUnit sin fallos/errores/omisiones, 620 GameTests requeridos y cliente real. Las 620 pruebas no son 620 mecánicas. Se publicó ese JAR exacto sólo como prerelease experimental solicitada (45501071537); no se declara resuelto el rendimiento global.

## Correcciones posteriores a dev.1 (no incluidas en esa descarga)

La referencia anterior es histórica. Última revalidación completa aprobada: `10b8d1f11fca8028b3a58d70f2d688984c514e2a` / CI46739493375 SUCCESS700GT/220JUnit, servidor y cliente15variantes/30tooltips/bolsaviva; evidencia `/tmp/continuity-approved`, conteos exactos y logs estrictos revalidados. Incluye pasivas con slotvalidado, tiempos coherentes, salida lateral física deÍcaro con aterrizaje arriba, HUDretirado sincontadores, controles sinthrottlefantasma, tarjetasbrevescorrectas y continuidad de minería manual. Renovación de caída lenta y omisión de trabajo cosmético retirado ya aprobadas en `a1b1f2be99f9a47efa02216ab3513f3f3e51fa8f` / CI46756926453 SUCCESS:703GT=303actuales+400históricos,220JUnit sin fallos/errores/omisiones, cuatro logs estrictos limpios en `/tmp/effects-approved`. No pertenecen al JARdev.1. La posterior resolución única de partícula por ráfaga ya está aprobada en901865c/CI46769413566 SUCCESS703GT/220JUnit y cuatro logs estrictos limpios (`/tmp/burst-approved`). La ampliación Seda/Fortuna a once fuentes ya aprobada en0557bb2/CI46780545065 SUCCESS703GT/220JUnit y cuatro logs estrictos limpios (`/tmp/enchanted-approved`), con22casos y persistencia exacta. Plantillas relativas también aprobadas en `b63ebd00a3b1687ba78922c068644ce2d96949da` / CI46789118021 SUCCESS704GT=304actuales+400históricos/220JUnit sin fallos/errores/omisiones y cuatro logs estrictos limpios (`/tmp/templates-approved`). Comparación ordenada contra generador anterior:828casos incluidas fuentes decompatibilidad,3semillas/6direcciones/2variantes. No es un benchmark causal deFPS/TPS ni nueva publicación.

Revisión conjunta aprobada en c7f1995/CI46793441960 SUCCESS706GT/220JUnit, cuatro logs estrictos limpios (`/tmp/targets-approved`): snapshots de objetivos deAlba/Faultsong (incluidas copias) a través de claims y callbacks nativos de curación/daño/efectos. Se cortan etapas aún no concedidas si el objetivo cambia de posición/elegibilidad; beneficios ya aplicados conservan cooldown y callbacks. DosGT/12casos aprobados en esa fuente, no pertenecen a la aprobación704GT anterior. Lease dentro de colocación de calzada copiada ya aprobado en e5d91cc/CI46811238753 SUCCESS707GT/220JUnit sin fallos/errores/omisiones y cuatro logs estrictos limpios (`/tmp/bridge-approved`). Contexto estable entre efectos Curios de once fuentes y copias añadido después, pendienteCI709GT/220JUnit. Las demás rutas dirigidas revisadas ya tienen snapshots; las once identidades/Curios/originales no se rediseñan de nuevo por este ajuste.

| Pico | Primaria vigente | Secundaria vigente y diferencia de acción |
|---|---|---|
| Alba | Superficie amplia | Renacer Solar: curación/protección nativa del portador y equipo, sin radar ni excavación. |
| Faultsong | Frente sísmico en abanico | Onda de choque contra hostiles: daño/impulso/ralentización, sin romper terreno. |
| Eventide | Excavación en abanico estrechado | Velo nocturno:20s, ruptura de persecución y targetnativo; no invulnerabilidad/imán. |
| Paradox | Cuña causal minera | Devuelve los proyectiles entrantes existentes; no otra cuña ni transmutación. |
| Stasis/Éxtasis | Barrera fija o campo portátil restaurados | Aguja temporal: línea precisa de hasta13bloques; no una barrera mayor. |
| Worldloom | Terraza descendente | Calzada/puente/escalera con materiales pagados de mano secundaria; no cosecha/otra excavación. |
| Ícaro | Alas de excavación autoradas | Ascenso físico con apertura y salida lateral sobre apoyo seguro existente, validado en cliente; sinTP. |
| Axiom | Núcleo profundo estrecho | Salto seguro por espacio libre/suelo existente; no mina un segundo núcleo. |
| Exodium | Desmontaje de techo de arriba abajo | Sentencia estelar: un hostil bajo mira, aviso12ticks y golpe nativo; no explosión/terreno. |
| Hellspec | Corte compacto alto | Forja portátil de la mano secundaria con receta nativa; no erupción minera. |
| Worldbreaker | Brecha compacta | Desafío del titán: aggro nativo/debilidad/protección personal; copias ejecutan secundariafuente. |
| Iridium / Strata | Originales protegidos | Originales protegidos; no se cambian silenciosamente para homogeneizar repertorio. |

Esta tabla describe rutas de producción, no certifica que todas las primarias ya resulten suficientementeOP/épicas en juego normal. No se cuentan modos, tests, tooltips o escenas como nuevas habilidades. La guía breve de Stasis se corrigió en095fc46 para no seguir anunciando la antigua primaria lineal.

## Requisitos funcionales

| Requisito | Implementación / evidencia | Alcance y límite |
|---|---|---|
| No modificar modelos/texturas ni originales Iridium/Strata | `tools/test_major_reform_contracts.py` compara los hashes congelados de `REFORM-6-FROZEN.json`; aprobado. | Los dos originales quedan protegidos, no se redefinen silenciosamente para homogeneizarlos. |
| Picos diferentes, sin un mismo megafrente para todos | Once huellas propias en `SignatureExcavation`; `everySignatureHasUniqueBoundedForwardFootprint` y `everyReworkedPrimaryUsesItsBoundedSignatureAndNativeLoot`. | Geometría, límites y entrada real comprobados. La utilidad/balance percibidos no se deducen del número de tests. El ejemplo 6×6 no se convierte en una obligación. |
| Curios no excava ni cambia el mundo | `CuriosEffectActive`, perfiles de efectos por fuente; `equippedEffectsNeverStartMiningOrFlight`, copia de cada perfil y activación física `CURIO_KEY_OK`. | Los efectos pueden mejorar acciones del jugador (Prisa/Salto), pero activar no programa roturas ni fuerza ascenso. Los hooks originales protegidos no se cambian. |
| Paradox no queda en selector ni bloquea velocidad manual | `realParadoxControlStartsWedgeWithoutSelectionOrSpeedLock`. | SELECT rechaza selección retirada; ACTIVATE inicia cuña, cancelar termina el trabajo. No se recupera transmutación. |
| Ícaro asciende físicamente y abre techo sólo durante vuelo sostenido | `IcarianFlight`, controles/lease de fuente y escenario cliente `ICARUS_CEILINGS_OK`. | Sin teletransporte. La prueba actual exige salida lateral y aterrizaje arriba; no acepta volver al fondo protegido. Validado en35e6f5f/cffb494/10b8d1f. Activación Curios da efectos, no inicia este vuelo. |
| Sólo extractor resalta menas/drops apropiados | `WorldSafety.tagIridiumDrop`, `OreDropHighlight` y regresiones de loot no resaltado para Alba/copia/Curios. | No se añade brillo general de bloques. Partículas authored no equivalen a marcar entidades con Glowing. |
| Rompibles apropiados, arenisca/terracota; no líquidos, máquinas o irrompibles | Elegibilidad y cosechabilidad nativas en `NaturalExcavationProgram`/`WorldSafety`; regresión de once firmas sobre terracota, pruebas de barreras/fluidos/tiers. | El loot y la autorización siguen la ruta Forge nativa, no un reemplazo de loot tables. Compatibilidad universal con todos los mods no está demostrada. |
| Arena/grava que cae durante excavación | `signatureHarvestsRealGravelFallingAfterActivation` y seguimiento de celdas ya abiertas. | Seguimiento acotado en huella y tiempo; no escaneo infinito del mundo. |
| No detenerse por abundancia de loot | Presupuesto de cola, no backpressure por densidad; prueba con ocho trabajos y bolsa saturada. | Límites de trabajo/tiempo siguen existiendo; no son pausas por objetos. |
| Bolsa antes de añadir drops al mundo, sin pérdida/duplicación | Contexto de rotura nativa y captura opt-in LOWEST; pruebas emparejadas, Seda/Fortuna, overflow y ticks naturales. | El objeto Java ItemEntity se crea antes del evento. No se promete cero asignaciones ni control de listeners que actúen después. Datos/capacidades especiales siguen al mundo. |
| Capacidad y datos acotados; retirada segura | 64 tipos × 4096; UI de 26 materiales/página, hasta tres páginas, inventario lleno, cursor vacío, preferencia persistente y rechazo de vista obsoleta. | Iridium/Strata conservan ruta de drops original. Captura de habilidad, no imán ni captura manual universal. |
| Interfaz resumida y guía I, sin HUD añadido | Tooltip mínimo y guía; contratos de recursos/manual y cliente con controles reasignados. `POUCH_MENU_OK` físico. | Escenas/tooltips/capturas son validación, no habilidades nuevas. |

## Almacenamiento: cierre del último cambio

- Lista nueva por cada escritura aceptada: mantiene invalidación del menú vivo.
- Copia profunda únicamente de la entrada modificada; entradas ajenas compartidas **sólo para lectura interna**. Ninguna escritura de la API edita una entrada compartida in-place.
- Prototipos se deserializan desde copia de su NBT; entrada/salida, guardado/carga y preview no comparten estado mutable con el almacenamiento.
- Rechazos no copian la tabla entera. Búsqueda por registro no reconstruye prototipos de tipos distintos.
- Aprobados: snapshots previos intactos, 400 operaciones deterministas contra modelo de referencia, 64 tipos/tres páginas y compactación 3→2 con entrega exacta de los 12 tipos de la última página y otros 52 intactos.
- Mutación cruda de `materialPouchV1` por terceros fuera de la API no forma parte del contrato de invalidación. No se promete protección frente a cambios arbitrarios de NBT ajenos.

## Lo que aún NO puede marcarse como acreditado

1. **Mejora causal de FPS/TPS y tráfico real.** Los resultados completos de `PERFORMANCE-7.md` muestran conservación/reducción de entidades, pero los tiempos posteriores tienen deriva fuerte y la última ronda sin bolsa fue más rápida. No seleccionar sólo las muestras favorables. Falta comparación con calentamiento estable, clientes reales y perfiles de red/servidor repetidos.
2. **Balance y utilidad percibida de las once habilidades.** Las formas/bonificaciones son diferentes y funcionales; eso no demuestra por sí solo que el repertorio resulte suficientemente variado/OP/útil en una sesión normal.
3. **Compatibilidad universal de modpacks.** Se preservan callbacks/loot nativos y las regresiones de seguridad, pero no se han probado todos los listeners de loot/equipo de terceros ni hardware del usuario.

Estos límites no se ocultan detrás de un número de pruebas. No publicar alpha.60 ni vender el estado como reforma global cerrada por estar verde. `STATUS.md` fija fuente, tamaño y SHA256 exactos del JAR probado y no publicado.

### Actualización visible con bolsa abierta (577582c)

Cliente real aprobado: captura inicial con 17 diamantes, inserción servidor mediante API de 3 diamantes/5 lingotes, observación de slots tras render durante 10 frames estables y captura final revisada con 20 diamantes/5 lingotes. Sin pulsar slots ni cerrar la GUI entre capturas; sólo después se pulsa Escape y se comprueba conservación/cursor en servidor. Marcadores POUCH_LIVE_RENDER_OK, POUCH_MENU_UPDATED y POUCH_MENU_OK obligatorios. Conexión integrada/interna: no acredita TCP, latencia, bytes de red ni FPS/TPS. El ensayo adicional de codec aa825b5 está aprobado en b3737d8 y no sustituye este cliente.

### Codec nativo de inventario aprobado

CI 45420018800 SUCCESS: 216 JUnit, 615 GameTests requeridos y cliente real 32 escenas/64 tooltips; render vivo de bolsa repetido. ClientboundContainerSetSlotPacket.write/read conserva framing/NBT, 64 tipos y 262144 unidades, snapshot previo tras mutar la bolsa e independencia de copia decodificada. Registro POUCH_SLOT_CODEC: vacío 25 bytes, lleno 3912 bytes, cambio de una cantidad 3912 bytes (262143 unidades). Son bytes del payload de ese paquete, no tráfico TCP/comprimido ni latencia. La tabla completa sigue enviándose en cada actualización del stack; no es sincronización delta. Primera ejecución 45419913390 bloqueada por Maven HTTP429, sin atribuirlo al mod.

### Lectura única por slot aprobada

Fuente 3ba3f77 / CI45438613414 SUCCESS: 216JUnit sin fallos/errores/omisiones, 616GameTests requeridos, cliente32escenas/64tooltips y POUCH_LIVE_RENDER_OK10frames20/5, cierrePOUCH_MENU_OK. SlotView entrega stack separado y cantidad tras una única validación/deserialización; el menú deja de llamar preview+amount para el mismo slot. Lecturas públicas conservan validación; cantidades inválidas se descartan antes de construir el prototipo. Regresión aprobada de4096unidades/icono64/nombre4096, cero/sobrecapacidad/aire/noapilable/tagajeno/lista65 rechazados sin retirada ni reescritura, y restauración válida. No son deltas de red ni una mejora FPS/TPS medida.

### Refresco incremental aprobado

Fuente c0bf7e5 / CI45444309796 SUCCESS: 216JUnit sin fallos/errores/omisiones, 617GameTests requeridos, cliente32escenas/64tooltips y bolsa viva20/5 durante10renders estables, cierre físicoPOUCH_MENU_OK. Tokens de entrada copy-on-write permiten conservar displays detached de materiales no modificados en su slot. Aprobados cambio de una cantidad sin reconstruir el oro, toggle sin reconstruir materiales, append y compactación con limpieza del tail, paginación3→2 y clic obsoleto. El token global se sigue renovando para protección de clics. No se promete protección de mutaciones NBT crudas in-place ni reducción de paquetes/FPS/TPS; sincronización vanilla del stack aún envía tabla completa.

### Base yaw reutilizada en VFX, coordenadas preservadas

488215b / CI45453539106 SUCCESS:217JUnit sin fallos/errores/omisiones,617GameTests y cliente32escenas/64tooltips,bolsa viva10renders20/5. Cast y feedback de excavación calculan forward/right una vez por ráfaga, en lugar de por partícula. Prueba aprobada compara bits de las coordenadas con la fórmula anterior:13formas×2variantes×16puntos×107direcciones. Conserva orden de operaciones, fallback vertical/cero, formas, cantidades, presupuestos y destinatarios; no cambia habilidades/modelos/texturas. No se afirma ahorro de paquetes ni una mejora FPS/TPS medida.

### Puntos locales de impacto/final precalculados

Fuente5e7a45f/CI45471762752 SUCCESS:218JUnit sin fallos/errores/omisiones,617GameTests requeridos y cliente32escenas/64tooltips,bolsa viva20/5 durante10renders y cierrePOUCH_MENU_OK. RelicWorkShape conserva312Vec3 inmutables en tablas privadas; no retiene mundos/jugadores/posiciones. Coordenadas comparadas bit a bit con implementación previa, identidad reutilizada y transformaciones consumidoras sin mutación del punto. Cantidades, límites, destinatarios, presupuesto y dibujos no cambian; originales/modelos/texturas intactos. No acredita FPS/TPS ni reduce paquetes.

El primer run45469198953 falló en logs del servidor empaquetado por MonsterRoomFeature vanilla: faltó entidad spawner durante generación aleatoria, pese a JUnit/GameTests aprobados. No se filtra ese error: regresión exige que siga rechazándose. Fixture de arranque usa ahora mundo plano/semilla749123 sin estructuras/features/lakes; el run completo pasó con detector estricto intacto. Ese smoke acredita arranque/IDs/guardado/cierre, no generación survival/modpacks.

### Transición a seguimiento de caídas sin intentos sobrantes

Fuente3ad309c/CI45476450660 SUCCESS:218JUnit sin fallos/errores/omisiones,618GameTests requeridos y cliente32escenas/64tooltips con bolsa viva10renders20/5. El último turno inicial de SignatureExcavation recibe min(16,celdas pendientes), no16incondicionales: evita revisar de inmediato celdas recién abiertas usando el sobrante. Siguiente turno conserva seguimiento y límites64roturas/40ticks/deadline160. Fixture22variantes registra144intentos redundantes de transición evitados en total; no es porcentaje deCPU ni benchmarkFPS/TPS. Seguimiento real de grava que cae y material tardío siguen aprobados, al igual que conservación/budgets globales. Iridium/Strata y perfilesCurios no cambian.

### Cola mixta realmente saturada: conservación y rotación

Fuente f14d6fd / CI45486767302 SUCCESS:218JUnit sin fallos/errores/omisiones,619GameTests requeridos,cliente32escenas/64tooltips y bolsa viva10renders20/5. Fixture aislada:16trabajos,oncefirmas/primarias-secundarias,1037bloques→1037guardados,conservación por jugador y agregado,baseline/final ceroentidades en cadaAABB. Finaliza en52turnos,43alcanzan192intentos (máximo192), intervalo máximo de servicio2turnos frente al límite3, sin pausas por botín. Los intentos incluyen seguimiento/celdas vacías; NO192roturas/tick ni16clientes/TCP ni tiempo de tick completo. Sólo nueva evidencia de planificación; no cambia habilidades ni acredita rendimientoFPS/TPS o balance.

Primer run45484474986/bfdd413 falló por entidades próximas al jugador0 con su bolsa ya exacta; origen de esos ítems no identificado. Segundo escenario se separa4096Z y en altura, establece baselines antes de arrancar ningún trabajo y mantiene comprobaciones estrictas de todas las entidades, sin filtrar IDs/UUIDs. Aprobación aislada no identifica retrospectivamente el origen del fallo ni prueba compatibilidad universal.

### Botín con significado a nivel entidad permanece nativo

Fuente7ac57b8/CI45493428135 SUCCESS:218JUnit sin fallos/errores/omisiones,620GameTests requeridos y cliente32escenas/64tooltips con bolsa viva10renders20/5. Captura excluye ItemEntity con nombre custom, persistent data Forge no vacía o subclase custom aunque ItemStack sea ordinario. ListenersForgeNORMAL reales decoran/reemplazan botín antes del capturadorLOWEST: misma instancia/reemplazo, nombre/datos/tipo y unaunidad en mundo intactos, bolsa vacía. Tras retirar listener, control ordinario vuelve a guardarse una vez y sin entidad duplicada. No se serializa entidad en ruta caliente; Iridium/Strata conservan exclusión previa.

Alcance conservador, no universal: no detecta toda metadata/capability arbitraria de entidad, ni garantiza control sobre listeners posterioresLOWEST. Pueden quedar más entidades nativas cuando un mod aporta estos datos; preservar su significado prima sobre capturarlas. No se atribuye mejoraFPS/TPS. Carga mixta16trabajos/1037materiales/max192/intervalo2 sigue aprobada.


### Corrección de fixture Curios tras CI47004286999
Fuente b2052f62ba9d46ccfe45fd1c78499f2552cf9c35 / CI47004286999 FAIL: una regresión nueva falla en WORLDBREAKER copy=true porque sourceKind rechaza explícitamente autocopia. No acredita integración708 ni cliente. Evidencia descargada `/tmp/curio-failed`, logverification-gametest conserva fallo. Corregida fixture para11perfilesnativos+10copiasválidas,21casos; las anotaciones previas de22casos eran incorrectas. No se cambia producción ni se relajan aserciones de perfilesválidos. NuevoGT separado exige autocopiainválida rechazada sincallback/efecto/cooldown y activaciónnativa inmediata al retirar etiqueta. Esperado709GT=309actuales+400históricos/220JUnit, pendienteCI exacta. Base e5d91cc/CI46811238753 SUCCESS707GT sigue última aprobación completa.


### Revalidación Curios709 y frontera de materiales de todo el repertorio
Fuente `c0b0e215eb52a0a41a06341b9b9721ce70cf8237` / CI [47009674068](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47009674068) **SUCCESS709GT=309actuales+400históricos/220JUnit**, sin fallos/errores/omisiones; cuatro logs estrictos limpios, servidor empaquetado y cliente real completos. Evidencia descargada `/tmp/curios-approved`. Marcador CURIO_MOVED_CALLBACK sources=11 native=11 valid_copies=10 cases=21 added_per_case=1 world_work=0. Sustituye anotaciones pendientes anteriores del contextoCurios; fallo47004286999/autocopia sigue histórico, no se oculta ni se atribuye su fallo a producción.

Nueva regresión transversal pendienteForge: once fuentes nativas y diez copiasválidas, cada una con arenisca/areniscaroja/terracota/terracotaroja bajoSeda y bolsaactiva. Exige84roturas conlootnativoexacto retirado una vez y84rechazos deagua/lava/bedrock/cofre sinmutar estado delbloque ni NBT/desgaste completo deltool. Sinentidadesduplicadas. Se invoca WorldSafety.mine: acredita frontera transaccional compartida, no reemplaza pruebas decontroles/huellas/claims ni convierte barreraStasis enprimariaminera. OriginalesIridium/Strata sin cambios, autocopiaWorldbreaker inválida no cuenta como perfilválido. UnGTnuevo esperado710GT=310actuales+400históricos/220JUnit, pendienteCI exacta;203Python(1skip)/25recursos locales. Ningúncambio depoder/arte/loot tables ni publicación; no benchmark causalFPS/TPS ni compatibilidaduniversal.


### Integración conjunta posterior: menú de todos los dueños y formas autoradas
Trabajo posterior a basec0b0e21/709GT aprobada, aún pendiente deCIexacta. UnGTmenú recorre21dueñosválidos (11nativos+10copias): clics prohibidos/slots-botonesinválidos inertes, derecha1, retiradaparcial1+retorno63, inventariolleno sinpérdida, stackigualreemplazado revoca menú, preferencia y126unidades trasreabrir. No cambia código deproducción delmenú por no encontrar defecto en esas rutas; no cuenta casos como habilidades. Se suma alGTmateriales previo(84aceptaciones+84rechazos), no se atribuye aCI709 anterior.

Optimización deproducción: IcarianWingcut conserva8plantillasrelativas (4orientaciones×2variantes), ResonantFault conserva4frentesFAN. El generador previo construía todas las posiciones intermedias y, enFaultsong, ordenaba de nuevo en cadaactivación. Ahora sólo traslada celdasfinales a nuevalista inmutable; sin mundo/jugador/posiciónabsoluta ni crecimiento porusuarios. CASCADE/REPLICAlegacy mantienen generador anterior. No cambia celdas/orden/geometrías/caps/config/cola/ritmos/claims ni convierteÍcaro enTP. Memoriafija adicional, no ceroasignaciones ni benchmarkFPS/TPS. OriginalesIridium/Strata sin cambios.

UnGTdeequivalencia usa algoritmosanteriores independientes:60listasordenadas (3semillas×4orientaciones×5formas), origennegativo/cercaborde, seedmutable sin alias y listasinmutables. GatePython protege tablasacotadasZERO/excepciónlegacy/noestadomundo. Esperado712GT=312actuales+400históricos/220JUnit para conjuntoexacto(materiales+menú+formas), pendienteForge. Local204Python(1skip)/25recursos; arteprotegido sinmodificar. Sin publicación ni reforma globalterminada.


### Cierre de validación integrada712 (no cierre de reforma)
Fuente ae200e750944f03276efaba3935fb0d17d43a520 / CI47459916224 SUCCESS712GT=312actuales+400históricos/220JUnit, sin fallos/errores/omisiones. Evidencia `/tmp/authored-approved` descargada, conteos revalidados contra fuenteexacta y cuatro logs runtime estrictos limpios; cliente real y servidor empaquetado completos. Marcadores: AUTHORED_TEMPLATES ordered_cases=60 live_wings=8 live_fans=4 legacy_forms=preserved; ROSTER_MATERIAL_BOUNDARY profiles=21 accepted=84 rejected=84 world_duplicates=0; ROSTER_POUCH_MENU profiles=21 invalid_clicks=inert partial_inventory=exact full_inventory=returned equal_replacement=revoked reopen=exact. Sustituye notaspendientes materiales/menú/formas de secciones anteriores. Menú9e3e9f7/CI47459795641 SUCCESS711/220 también revalidado porseparado (`/tmp/menu-roster-approved`). No mejora causalFPS/TPS/TCP acreditada, balance/percepción/compatibilidaduniversal siguen abiertos. No nueva publicación.


### Cola viva: no leer terreno para una pausa de loot retirada — pendienteCI
IcarianWingcut.backpressured consultaba chunk/procedencia/estado/eligibilidad antes de llamar WorldSafety.backpressuredMine, que devuelvefalse incondicionalmente desde reforma7. Ahora hereda defaultfalse puro deWorkProgram. ResonantFault hace earlyreturn sólo source==null&&FAN (frente enmano); CASCADE/REPLICA/equippedlegacy mantienen ruta previa. Evita consultasrepetidas del siguiente candidato en cada intentodelscheduler; no suprime validación transaccional. apply conserva chunk/altura/bloquescolocados/elegibilidad y WorldSafety.mineNaturalQueued con permisos y cosechabilidad nativos. Copias usan mismo programa. OriginalesIridium/Strata no cambian; no se toca cola global ni presupuesto ni geometría/ritmos.

UnGTnuevo consulta100veces cadauna de12formasvivas conactornull (debe serfunciónpura, no leer mundo/jugador), sin consumir celdas; gatePython exige earlyreturn antesdemundo y conserva chequeosdeapply. Regresionesruntime existentes depermisos/cosecha/loot/formas siguenincluidas. Esperado713GT=313actuales+400históricos/220JUnit pendienteCIexacta;205Python(1skip)/25recursos locales. No mideFPS/TPS/tiempodetick/TCP ni cambia loot. Baseaprobada ae200e7/CI47459916224 sigue712GT/220JUnit. Sin publicación ni reforma globalcerrada.


### Selector Worldbreaker: cancelar recuperación copiada antes de cambiar origen — pendienteCI
acceptCopy validaba identidad/secuencia/estado y escribía nuevoorigen sin detener DropRecall. UnarecuperacióndeIridium copiada seguía tickeando tras elegir otroperfil. Ahora selecciónválida detiene recuperaciónantesdemutar origen/modo; reelecciónmismafuente y volveranativo tambiénson transiciones explícitas. Identidadincorrecta/seleccióninválida/trabajoocupado no cancelan una acciónválida. Sólo entradaWorldbreaker; el archivo protegidoDropRecall.java y los58hashes permanecenidénticos. Se descartó modificar ese núcleo compartido precisamente por laprotección deloriginal.

UnGTnuevo recorre13seleccionesjugables: inicia recuperacióncopiada real conentidadpropia marcada, rechazaidentidadincorrectasinpararla, aceptaselecciónválida y exige cancelacióninmediata/ningúnimpulsoposterior/mismaentidadycantidad/copiaelegidapersistente. GatePythonprotege ordenvalidar→stop→escribir. Esperado714GT=314actuales+400históricos/220JUnit incluyendooptimizaciónpendiente713;206Python(1skip)/25recursoslocales. No se promete protección general frente a retagNBTcrudo de terceros entre ticks, porque eso requeriría tocar núcleo protegido o un contrato adicional. No cambia originalIridium/Strata ni convierteotrasidentidadesenimanes; sin publicación/cierreglobal.


### Revalidación714 y selección de todas las copias persistentes
Fuente `26400c15d5e1b10f411a5be6b55118c1b1b674d8` / CI [47463017244](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47463017244) **SUCCESS714GT=314actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/copy-selector-approved`, conteos exactos y cuatro logs runtime estrictos limpios; servidor empaquetado y cliente real completos. Incluye salto deconsultasdrop retiradas y cancelaciónrecall al seleccionar Worldbreaker. Sustituye sus notaspendientes previas, no acredita cambiosposteriores.

Ajusteposterior pendienteCI: selectorWorldbreaker cancela también DomainFields/IcarianFlight/ExodiumJudgment antes decambiarorigen. Stasis carecía deinvalidaciónporretag y podía mantener campoanterior; vuelo/marca tenían invalidaciónaltick pero ahora cesaninmediatamente también alreelegirmismafuente ovolvera nativo. IcarianFlight.stop (nunca forget) mantiene guardiaindependientedeaterrizaje. Validacionesidentidad/secuencia/ocupado/fuente precedenlateardown; se revalidan actor/mundo/posición/stack/controlIdentity/origen/modo trasliberarStasis porposiblescallbacksnativos. No se copiaNBTdebolsa ni se sobrescribemutaciónexterna. OriginalesIridium/Strata/DropRecall.java siguenintactos.

TresGTnuevos,39casos (13destinos×barrera/vuelo/marca): identidadinválida nointerrumpe; selecciónválida desactiva enelmismoinstante; barrera/telemetría dejan pertenencia, vuelo conserva guardiadecaída, marca no daña ni iniciaexcavación. GatePython conserva stop-no-forget yrevalidación trasliberación. Esperado717GT=317actuales+400históricos/220JUnit, pendienteForge;207Python(1skip)/25recursos locales. No nueva habilidad ni resultadosFPS/TPS/compatibilidaduniversal; sinpublicación ni cierre de reforma.


### Liberación deStasis: impedir selección reentrante y secuencia fantasma — pendienteCI
Al liberar efectos nativos, un listener puede intentar llamar acceptCopy dentrodeacceptCopy. Se añade guardiaUUIDsíncrona antes de tocarSEEN y finalmente se retira enfinally; la secuencia anidada rechazada no debe bloquear la próxima selección real. No es un lockpersistente ni una nueva habilidad. Snapshots de actor/origen/modo trasliberación del bloque anterior siguenvigentes; no se sobrescriben movimientos o cambiosfuente/modo externos.

UnGTnuevo/4casos establece barreracopiada+Dominionnativo conlease y escuchaMobEffectEvent.Remove real. En todos intenta selecciónanidada99 (rechazada); luego mueve actor/retaggeaorigen/cambiamodo o deja contexto intacto. Exige uncallbackexacto, rechazoexterno salvo contextointacto, mutaciónexternapersistente, campoliberado y siguienteselecciónreal2 aceptada (guardialimpiaySEQ99noconsumida). Amplía comprobación de39destinos persistentes anterior, no atribuye su aprobación a fuenteanterior. Esperado718GT=318actuales+400históricos/220JUnit, pendienteForge deesta fuenteexacta;208Python(1skip)/25recursos localesOK. Última base descargada26400c1/CI47463017244 SUCCESS714GT/220JUnit; CI9bbe33d/47467388693 de717 aúnencurso alregistrar. OriginalesIridium/Strata/58hashes intactos; sinpublicación ni reforma globalcerrada.


### Integración718 verificada; cobertura adicional de campos y reemplazos — pendiente fuente siguiente
Fuente `31ee7bd5533ae26946fcddc80d999cd1adb8034c` / CI [47467599875](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47467599875) **SUCCESS718GT=318actuales+400históricos/220JUnit0fallos/0errores/0omitidos**. Descarga `/tmp/copy-release-approved`; verify_gametests718, cuatro logs estrictos limpios; cliente real y servidor empaquetado completos. Sustituye pendientes717/718 anteriores sólo hasta esa fuente.

Ampliaciónposterior de pruebas (sin modificar gameplay): GTnuevo26casos para camposcopiadosEventide/Crucible×13destinos; identidadinválida nodebecancelar, selecciónválida cancela y tickposterior noresucita campo. Junto con39casosprevios cubre65transiciones de5continuaciones (Stasis/vuelo/marca/velo/gravedad), además de13recall. CallbackGT existente aumenta4→6casos: reemplazomismotipo/copiamismoNBT noautoriza escrituraenstacknuevonienviejo; controlIdentitymutado persisteysincommitobsoleto; siguienteselección2conidentidadvigente seacepta. Esperado719GT=319actuales+400históricos/220JUnit, pendienteCIexacta;208Python1skip/25recursoslocalesOK. Frozen58intactos; sinJARnuevo/cierreglobal ni promesadeFPS/TPS.


### Integración 719 verificada y transición de modo nativo — pendiente de nueva CI

Fuente `1b1b37835f2c229258a185295b705f3902e1b7a1`, CI [47470683002](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47470683002): **SUCCESS, 719 GameTests (319 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada en `/tmp/copy-fields-approved`; conteo validado y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Esta aprobación sustituye los pendientes anteriores hasta esa fuente, no los cambios posteriores.

La revisión posterior detecta la misma ventana de callback en el cambio de modo nativo de Stasis: `DomainFields.stop` libera Dominion mediante un evento nativo antes de rotar el modo y escribir `artifactMode`. Ahora MODE captura `HeldUtilityContext` y el modo anterior antes de liberar; después exige contexto válido y modo sin cambios antes de cualquier escritura. No sigue a un actor movido, no escribe sobre una herramienta reemplazada y no sobrescribe un modo alterado por otro listener. El vuelo sigue usando stop, no forget, para conservar la protección de aterrizaje. Los originales protegidos no tienen modos vivos y no se modifica su ruta.

Un GameTest nuevo recorre cinco callbacks nativos de eliminación de Dominion: movimiento, reemplazo de stack con copia NBT idéntica, cambio externo de modo, retirada del permiso de construcción y callback sin mutación. Exige un evento exacto, campo liberado, rechazo en los cuatro casos mutados, preservación del cambio externo y aceptación normal sólo cuando el contexto sigue intacto. Gate Python comprueba el orden captura → liberación → revalidación → escrituras. Esperado: **720 GameTests (320 + 400) / 220 JUnit**, pendiente de CI de la nueva fuente; 209 Python (una omitida) y 25 recursos locales. No se declara compatibilidad universal ni rendimiento FPS/TPS medido; sin publicación de JAR ni cierre global de reforma.


### Cancelación de emergencia del repertorio completo — pruebas pendientes de CI

Dos GameTests nuevos ejercitan controles públicos reales de los 21 perfiles rediseñados (11 nativos + 10 copias válidas): ACTIVATE seguido de CANCEL en el mismo tick, con `inputTick` todavía vigente. El segundo repite en los 19 perfiles con excavación en cola, pausando realmente antes de cancelar; Stasis nativo/copiado son campos, no colas. Exigen desaparición inmediata del trabajo, tres ticks posteriores sin cambios de bloque objetivo/NBT de herramienta/bolsa, cancelación repetida inerte y conservación del origen/modo copiado. Marcadores `ROSTER_EMERGENCY_CANCEL profiles=21 paused=false` y `profiles=19 paused=true`, ambos con `stale_work=0`. Esto no mide rendimiento ni sustituye geometría/loot de cada primaria; verifica exclusivamente el control de cancelación.

No hay cambio adicional de gameplay en esta tanda de pruebas. Se acumula con la revalidación de modo nativo posterior a la base aprobada 719: esperado **722 GameTests (322 actuales + 400 históricos) / 220 JUnit**, pendiente de nueva CI exacta. Local: 209 Python (una omitida), 25 recursos; manifiesto congelado sin cambios. Sin publicación de JAR ni cierre de la reforma.


### Cambio de modo aéreo: regresión de seguridad en ambos sentidos — pendiente CI

Se añade un GameTest con vuelo físico real para cada modo nativo de Ícaro: 0→1 y 1→0. Tras establecer impulso y guardia independiente, el control público MODE debe detener el vuelo sin retirar protección de caída, sincronizar modo persistente y `artifactMode`, y rechazar una repetición rápida sin ciclar de nuevo. Complementa los cinco callbacks de Stasis y las 40 cancelaciones públicas del repertorio; no crea nueva física ni promete aterrizaje seguro en terreno sin apoyo. Esperado acumulado **723 GameTests (323 + 400) / 220 JUnit**, pendiente de CI exacta. Base aprobada descargada: 719; no se acredita la ampliación con evidencia anterior. Local: 209 Python (una omitida), 25 recursos; sin modificar originales congelados ni publicar JAR.


### Última integración completa aprobada: modos, copias persistentes y cancelación

Fuente `e71a98dc665b1d66ff4114cfc6fd3f71678421a1`, CI [47564727464](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47564727464): **SUCCESS, 723 GameTests (323 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/air-mode-approved`; conteo contra esa misma fuente y cuatro logs runtime estrictos limpios. Servidor empaquetado y cliente real completos.

Esta ejecución integra cancelación inmediata de recuperaciones/campos/vuelo/marcas al seleccionar origen Worldbreaker, guardia contra selección reentrante durante liberación de Stasis, preservación de cambios externos y revalidación del cambio de modo nativo tras callbacks. Confirma 21 cancelaciones de primarias en el tick de activación y 19 de colas pausadas, con tres ticks posteriores sin trabajo residual; ambos sentidos del cambio de modo aéreo de Ícaro detienen impulso y mantienen guardia de aterrizaje. No se retira la guardia para forzar una cancelación aparente.

Marcadores de esta ejecución: `ROSTER_EMERGENCY_CANCEL profiles=21 paused=false subsequent_ticks=3 stale_work=0` y `profiles=19 paused=true subsequent_ticks=3 stale_work=0`. Los casos de callbacks de Stasis y las transiciones de campos Eventide/Crucible están en la misma fuente aprobada. Los 58 hashes congelados siguen idénticos. Sustituye notas pendientes hasta e71a98d; los números no equivalen a habilidades nuevas, mejoras FPS/TPS medidas, balance resuelto ni compatibilidad universal. No publicación de JAR ni cierre global de reforma. Los cambios documentales posteriores no se atribuyen a esa CI.


### Campos copiados: invalidación semántica fuera del selector — pendiente de CI

Cambio posterior a la aprobación e71a98d/723. `DomainFields.Field` captura el mismo `HeldSkillLease` de vuelo, marcas y cola: origen/modo/presencia de copia Worldbreaker. Si un listener retaggea el mismo stack directamente, la transición no depende de que haya usado `acceptCopy`. Las consultas contains/remainingStasisTicks rechazan inmediatamente el campo obsoleto; relocate revalida antes y después del callback de permiso; trabajo/efectos/pinning revalidan la lease y el siguiente tick libera el campo y su frontera. No se reescribe el NBT externo ni se convierte una invalidación en otro campo. `active` sigue indicando existencia pendiente de teardown, no autorización para aplicar efectos. Un primer beneficio ya concedido no se revierte artificialmente dentro del callback; no se conceden los restantes y la liberación posterior conserva el contrato de propiedad de efectos.

Se conserva explícitamente `HeldSkillLease.valid` verdadero para herramientas nativas: no cambia la semántica de campos nativos ni los originales protegidos. No se extiende la nueva regla al pulso nativo legacy de Stasis ni al archivo congelado DropRecall; los cambios de recuperación copiada por el selector siguen cubiertos por la aprobación anterior.

Dos GameTests nuevos: nueve casos de tres campos (Stasis/Eventide/Crucible) × tres cambios directos (origen/modo/retirada), con consultas inmediatas sin pertenencia/telemetría, relocate rechazado y teardown sin reescribir herramienta; tres callbacks reales de primer efecto Stasis que invalidan la copia e impiden todos los efectos restantes del mismo tick. Gates Python comprueban las fronteras y excepción nativa. Esperado **725 GameTests (325 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **211 Python (una omitida), 25 recursos** locales. 58 hashes congelados intactos; sin publicación de JAR ni cierre de reforma.


### Copia invalidada durante permiso de pinning — pendiente de CI exacta

Se amplía la regresión de campos copiados con seis casos: tres mutaciones semánticas en los dos caminos de Stasis (escaneo par y mantenimiento impar). Un zombi real se congela primero y luego se desplaza; un listener de AbilityUseEvent retaggea la copia al pedir permiso en su posición actual. Se exige un callback, ningún retorno a la posición de captura tras invalidar, y liberación posterior de la membresía congelada/restauración del impulso capturado sin teletransporte. El impulso restaurado pertenece a la liberación existente, no a un nuevo golpe o lanzamiento. Complementa los nueve casos de retag previo y tres callbacks de primer efecto. Esperado acumulado **726 GameTests (326 + 400) / 220 JUnit**, pendiente CI; 211 Python (una omitida), 25 recursos locales. No acredita compatibilidad universal con todos los listeners ni cambia el pulso legacy nativo. Base íntegra aprobada sigue e71a98d/723.


### Lease semántica, no igualdad NBT completa — pendiente de CI

Un GameTest de control positivo recorre los tres campos copiados: tras iniciar cada uno cambia desgaste, añade NBT ajeno e inserta siete diamantes con la API real de bolsa. El campo debe seguir activo sin reescribir herramienta; al retirar los materiales debe seguir activo y la bolsa quedar vacía. Stasis conserva pertenencia y telemetría. Evita que la protección contra cambios de origen se amplíe accidentalmente a invalidar toda modificación del mismo stack. Esperado acumulado **727 GameTests (327 + 400) / 220 JUnit**, pendiente de CI exacta; 211 Python (una omitida), 25 recursos locales. No se presenta como benchmark de NBT o red.


### Última integración completa aprobada: leases de campos copiados

Fuente `0faf4ba3bcf2029d9bd3e59689c6d9260b5cae00`, CI [47568218040](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47568218040): **SUCCESS, 727 GameTests (327 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/field-lease-approved`; conteos contra esa misma fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Los 58 hashes protegidos siguen idénticos.

En esta misma fuente están aprobados los 21 casos nuevos de lease de campos copiados: nueve retags previos (tres campos × origen/modo/retirada), tres cambios durante el primer efecto de Stasis, seis cambios durante permisos de criaturas ya congeladas (escaneo par/mantenimiento impar), y tres controles positivos de bolsa/desgaste/NBT ajeno. Al invalidar origen/modo, pertenencia/telemetría/relocate no autorizan el campo anterior, los callbacks no pueden conceder los efectos restantes ni volver a fijar criaturas, y el siguiente tick libera el campo. Las modificaciones no semánticas del stack conservan la habilidad y los materiales. La liberación conserva el contrato existente de restauración de impulso, sin teletransportar a la captura anterior.

La misma ejecución integra los 21/19 casos de cancelación del repertorio y los cambios de modo/copia aprobados en e71a98d. Sustituye pendientes de 725/726/727 hasta 0faf4ba; no convierte los conteos en mecánicas nuevas ni acredita rendimiento causal, balance completo o compatibilidad universal. La invalidación semántica añadida es sólo para campos creados con Worldbreaker; las herramientas nativas conservan la excepción explícita y los originales Iridium/Strata/DropRecall permanecen intactos. No publicación de JAR ni cierre global de reforma. Cambios documentales posteriores no se atribuyen a esta CI.


### Mejora de movilidad: apoyo seco en losas para Axiom e Ícaro — pendiente CI

Cambio posterior al JAR de prueba 727 publicado a petición del usuario. Helper compartido `SafeLandingSupport` reconoce alturas exactas de bloques completos y losas (inferior/superior/doble), sin generar bloques ni cargar chunks. Comprueba toda la huella del jugador: rechaza vacío parcial, suelo con fluidos, bloques de caída y apoyos peligrosos. Axiom busca medias alturas y mantiene barrido de ruta, permisos, veto Forge, límites 4..48 y revalidación final de suelo; no convierte el salto en atravesar paredes ni en subir escalones por teletransporte. Algunas rutas diagonales hacia abajo siguen rechazadas si rozan el suelo de origen: aceptar losas no elimina colisiones. Ícaro busca hasta diez alturas acotadas de salida, conserva corredor seco y descenso libre y consulta permisos en todo el apoyo usando la altura real, incluida losa inferior. No cambia velocidad/guardia ni fabrica plataformas.

Tres GameTests nuevos: soporte exacto en tres tipos de losa y rechazo de agua/hueco parcial; seis saltos reales Axiom nativo/copiado sobre los tres tipos sin alterar terreno; ascenso físico de Ícaro bajo techo de losa con salida lateral sobre apoyo existente y guardia conservada. Gates Python exigen soporte compartido, huella completa y revalidación de ruta/apoyo. Esperado **730 GameTests (330 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **213 Python (una omitida), 25 recursos** locales. Modelos/texturas y originales Iridium/Strata intactos; no se modifica el JAR ya entregado ni se declara cerrada la reforma.


### Movilidad: no confundir aire sin colisión con una ruta inocua — pendiente CI

Axiom e Ícaro comparten ahora la lista de peligros de cuerpo/apoyo. Además de fuego, nieve en polvo, bayas y apoyos peligrosos existentes, se excluyen rosa del Wither y los bloques de portal Nether/End/gateway. Evita aceptar una ruta aparentemente libre que aplique Wither o dispare una transición dimensional. No cancela los portales del mundo ni impide usarlos caminando; sólo rechaza basar esta movilidad automática en ellos. Se mantienen checks de fluidos y colisión nativos, sin convertir el helper en un detector universal de bloques de mods.

Un GameTest nuevo recorre cuatro obstáculos realmente colocados en el aire intermedio de una ruta Axiom que, de otro modo, tendría un aterrizaje válido al otro lado de una brecha. Exige rechazo sin movimiento ni cooldown; el gate local verifica que ambos movimientos compartan esos peligros. Esperado acumulado **731 GameTests (331 + 400) / 220 JUnit**, pendiente CI exacta; **214 Python (una omitida), 25 recursos** locales. El JAR publicado de 727 sigue inalterado; sin publicación automática de esta ampliación.


### Ícaro: despegar desde losa colocada sin confundir apoyo con obstrucción — pendiente CI

La revisión del arranque y headroom encontró que enumerar la celda de los pies incluye una losa inferior incluso cuando su colisión termina justo debajo del jugador. Ahora ambas comprobaciones omiten sólo una losa inferior seca cuyo techo no exceda la altura de los pies, después del check de chunk cargado. No se mina ni se solicita permiso para romper el apoyo porque no se toca; su marca de bloque colocado permanece. No se omiten losas superiores que intersecten el cuerpo, fluidos, techos colocados ni cualquier otro bloque protegido. El barrido de colisión ascendente sigue aplicándose.

Un GameTest nuevo ejecuta la secundaria real en seis casos: nativo/copia × suelo de losa colocado seco/inundado/techo colocado. Sólo el caso seco despega: primer impulso ascendente real y guardia de caída activos; apoyo intacto, misma procedencia colocada y bolsa vacía. Los bloqueados no cambian NBT de herramienta ni gastan cooldown. Gate Python comprueba la excepción estrecha tanto en arranque como en despeje. Esperado acumulado **732 GameTests (332 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **215 Python (una omitida), 25 recursos** locales. Sin cambios a originales congelados ni al JAR publicado de 727.


### Última integración completa aprobada: movilidad segura sobre losas

Fuente `44ad965f1e41456c0120c27e29bc16843a790b77`, CI [47668391622](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47668391622): **SUCCESS, 732 GameTests (332 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia `/tmp/slab-launch-approved`, conteo contra esa fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Los 58 hashes congelados permanecen idénticos.

Axiom puede usar alturas de losa inferior, superior y doble, con ruta despejada y apoyo seco bajo toda su huella. Ícaro busca apoyos laterales a media altura y puede despegar desde una losa inferior colocada sin minarla ni borrar su procedencia. La excepción de arranque sólo afecta a la losa seca que queda debajo del cuerpo: agua y techo colocado siguen rechazados sin coste. Ambos movimientos rechazan rosa del Wither y disparadores de dimensión como rutas automáticas. No hay modificación de terreno para crear apoyos, phasing, subida de límites, chunks cargados bajo demanda o eliminación de guardia de caída.

Los cinco GameTests nuevos verifican soporte geométrico exacto/rechazos, seis saltos nativos/copiados, ascenso físico con salida a losa, cuatro obstáculos de daño/portal y seis arranques secos/inundados/bajo techo. Todas las regresiones previas del repertorio están en esta integración. Sustituye los pendientes 730/731/732 hasta esa fuente; no acredita balance universal, rendimiento causal o cierre de reforma.

**Entrega separada:** el enlace directo publicado a petición del usuario sigue siendo el binario exacto de fuente `0faf4ba` / CI47568218040, 727 GameTests. Estas mejoras posteriores NO están en ese JAR; no se ha reemplazado silenciosamente un archivo ya entregado. Los cambios documentales posteriores tampoco se atribuyen a la CI de 732.


### Worldloom: continuar calzadas existentes pagando sólo huecos — pendiente CI

Cambio posterior a la integración 732 aprobada. La planificación acepta bloques ya existentes sólo si coinciden exactamente con el estado del material elegido (incluida orientación de escaleras), tienen el mismo despeje exigido y pasan permiso de habilidad. Revalida actor/lease, estado y techo tras el callback. Esos bloques no generan WorkSteps, eventos de colocación ni cobro; su marca de colocado permanece. Cada fila se examina completa antes de encolar sus huecos, manteniendo el contrato de detenerse ante un hombro obstruido. Materiales distintos, fluidos, contenedores y techos bloqueados siguen terminando el trazado; no se reemplazan ni minan. Se conserva el límite geométrico de64filas/192celdas y el colocador pagado nativo, con veto Forge y rollback por celda. No se convierte la calzada en restauración gratuita: sólo los bloques que ya estaban exactamente en el mundo se omiten.

Dos GameTests nuevos: cuatro calzadas reales (nativo/copia × estrecha/ancha) con primera fila completa y centro de segunda existentes; sólo uno/cinco huecos generan colocaciones nativas y consumen exactamente uno/cinco bloques. Exigen trazado final completo, procedencia anterior intacta y barrera distinta conservada. Otra prueba deniega el permiso en el tramo existente inicial y exige no construir más allá, sin pago ni cooldown. Gates Python comprueban igualdad exacta, permiso+revalidación, fila completa y uso del colocador existente. Esperado **734 GameTests (334 actuales + 400 históricos) / 220 JUnit**, pendiente CI exacta; **217 Python (una omitida), 25 recursos** locales. Hellspec conserva su transacción atómica actual: no se relaja la protección de NBT/capabilities ni se inventan materiales. No cambia el JAR ya publicado ni cierra la reforma.


### Continuación de Worldloom: escaleras y callbacks del tramo reutilizado — pendiente CI

Dos GameTests adicionales: dieciséis continuaciones de escaleras exactas (nativo/copia × cuatro direcciones × ascenso/descenso), con dos peldaños existentes y un hueco; exigen un solo bloque pagado, orientación exacta conservada y barrera distinta intacta. Cuatro callbacks de permiso sobre el tramo reutilizado intentan reentrar y cambian origen, modo copiado, posición o reemplazan la mano secundaria por un stack igual. Todos deben abortar la activación sin cola/cobro/cooldown ni sobrescribir la mutación externa. No se permite usar la reutilización como nueva ruta para eludir el contrato de contexto.

Esperado acumulado **736 GameTests (336 actuales + 400 históricos) / 220 JUnit**, pendiente de fuente exacta; 217 Python (una omitida), 25 recursos locales. La última aprobación integral descargada sigue siendo 732; no se atribuyen las pruebas nuevas a esa fuente. Sin nueva publicación binaria ni cierre de reforma.


### Worldloom: intención geométrica vigente al confirmar permisos — pendiente CI

La activación revalida dirección horizontal, ancho (agachado) y pendiente semántica de escaleras tras permisos de tramos existentes y antes de iniciar la cola. Antes un listener podía girar al actor o cambiar ancho/pendiente y dejar un trazado aceptado con el diseño viejo. No se fuerza el giro ni se restaura agachado/pitch; se rechaza sin cobro/cooldown. Cambios de pitch que no alteran la pendiente no invalidan un puente plano. La regla también cubre el permiso inicial del camino sin tramos reutilizados. No impide mirar alrededor una vez que la construcción está aceptada; la cola existente mantiene sus demás invariantes.

El GameTest de callbacks amplía cuatro→siete casos: giro, agachado y pendiente de escalera además de origen/modo/traslado/pago. Exige un callback, rechazo sin cola ni cobro/cooldown, terreno intacto y mutación externa conservada. Gate local protege ambos puntos de revalidación. Sigue esperado **736 GameTests (336 + 400) / 220 JUnit**, ahora pendiente de esta fuente posterior; **218 Python (una omitida), 25 recursos** locales. No se acredita con ejecuciones anteriores, aunque lleven el mismo conteo. JAR publicado de727 inalterado.


### Última integración completa aprobada: Worldloom reanuda calzadas y conserva intención de diseño

Fuente `db3fe0606098ec1be491f06aed52a390bbe06d3a`, CI [47671686421](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47671686421): **SUCCESS, 736 GameTests (336 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/worldloom-design-approved`; conteos contra esa misma fuente, cuatro logs runtime estrictos limpios, cliente real y servidor empaquetado completos. Los 58 hashes congelados siguen idénticos.

Worldloom acepta tramos existentes del estado exacto elegido, con permiso y despeje comprobados; sólo los huecos se encolan y pagan mediante el colocador nativo ya existente. No reemplaza el suelo previo ni borra su procedencia. Se conserva la planificación de fila completa y el límite de64filas/192celdas. Material distinto, techo obstruido o tramo denegado detiene la planificación. La dirección horizontal, ancho y pendiente semántica se revalidan después de callbacks y antes de arrancar; no se construye usando una intención anterior a un giro/cambio externo. Mirar alrededor después de aceptar el trabajo conserva el comportamiento de la cola.

En esta fuente están aprobados cuatro GameTests nuevos: cuatro caminos estrechos/anchos nativos/copiados con pagos exactos de huecos; permiso denegado sobre suelo existente sin consumo; dieciséis escaleras (cuatro direcciones × ascenso/descenso × nativo/copia) con un solo bloque faltante pagado; siete mutaciones durante callbacks (origen/modo/posición/pago/dirección/ancho/pendiente), todas sin cola/cobro/cooldown y sin sobrescribir cambios externos. Incluye también las mejoras de losas aprobadas en732. La aprobación previa 0004d37/CI47670920403 tiene igualmente736, pero no se utiliza para acreditar los tres últimos casos de intención geométrica.

Sustituye pendientes734/736 hasta db3fe06. Hellspec conserva su transacción atómica revisada: no se relajaron límites ni preservación de datos/recipientes. Sin benchmark FPS/TPS, compatibilidad universal o cierre global. **El JAR directo ya entregado sigue siendo la fuente0faf4ba/727; esta ampliación no está en esa descarga ni la reemplaza silenciosamente.** Los cambios documentales posteriores no se atribuyen a esta CI.


### Faultsong: impulso sísmico adicional respeta resistencia nativa — pendiente CI

Cambio posterior a la integración736. La sacudida leía permisos/identidad/callbacks pero añadía un `push(.9,.65)` sin consultar KNOCKBACK_RESISTANCE. Ahora el impulso adicional se multiplica por 1−resistencia, acotada0..1; valor no finito se trata conservadoramente como ausencia de impulso. Se lee después del callback nativo de ralentización y de revalidar caster/objetivo. Resistencia0 conserva el vector previo, .5 lo reduce a la mitad, 1 no añade impulso. No sobrescribe la velocidad existente ni cambia daño24, slowV100, radio24, cap32, cooldown, selección de hostiles o claims. No se presenta como un evento nuevo LivingKnockBackEvent: se corrige la porción adicional específica de la habilidad; el daño nativo conserva sus propios hooks.

Dos GameTests nuevos,12casos: nativo/copia × resistencia0/.5/1 × estable/cambiada dentro del primer callback de slow. Capturan velocidad real después del daño y antes del impulso para separar knockback vanilla del extra sísmico; exigen suma vectorial exacta, daño+slow presentes y repetición bloqueada por cooldown. Gate Python protege lectura posterior al callback, finitud y acotación. Esperado **738 GameTests (338 actuales +400 históricos) /220JUnit**, pendiente CI exacta; **219 Python (una omitida),25 recursos** locales. WorldbreakerChallenge conserva su setTarget nativo con veto/redirección Forge; no se añade un empuje ni se fuerza IA. Originales/modelos/texturas congelados intactos. Sin nueva publicación de JAR ni cierre global.


### Faultsong: veto/redirección nativos del impulso adicional — pendiente CI exacta

Ampliación posterior a la fuente de resistencia738: la porción sísmica adicional publica ahora `LivingKnockBackEvent`, separada del knockback que pueda haber producido el daño nativo. Los listeners pueden cancelarla, reducirla o redirigirla. Fuerza negativa/cero/no finita o componentes no finitos no producen movimiento; una fuerza amplificada se limita al máximo autorado anterior (.9horizontal/.65vertical). Se revalida contexto, objetivo/posición y hostilidad después del evento; después se lee la resistencia nativa vigente. No se modifica posición ni se devuelve daño/slow ya aplicados: la activación parcial sigue pagada, sin reintento gratis. La nota anterior que decía que no había un evento adicional describe sólo la fuente3c718e5 y queda sustituida aquí para esta ampliación.

Dos GameTests más,12casos: ocho políticas de listeners (nativo/copia × cancelar, mitad+redirigir, NaN, amplificar×10) con vector final exacto y cooldown; cuatro traslados de caster/objetivo durante ese nuevo evento, con intento recursivo rechazado, ningún impulso posterior obsoleto y mutación externa conservada. Los doce casos previos de resistencia también parten ahora de velocidad inicial no nula para demostrar que no se borra movimiento previo. Gate Python protege el orden evento→contexto→resistencia→push y límites/finitud. Esperado acumulado **740 GameTests (340 actuales+400 históricos) /220JUnit**, pendiente CI exacta; **220 Python (una omitida),25recursos** locales. WorldbreakerChallenge ya conserva su propio veto/redirección nativo de aggro y no necesitó un empuje artificial ni cambio de IA. JAR publicado de727 inalterado; originales58 intactos.


### Última integración completa aprobada: resistencia y hooks nativos del impulso de Faultsong

Fuente `985d02a1119f6ad06ab11f89c96bca5250431bef`, CI [47680708251](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47680708251): **SUCCESS, 740 GameTests (340 actuales +400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/quake-hooks-approved`, conteos contra esa fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos; los 58 hashes protegidos siguen idénticos.

El impulso adicional de Faultsong escala por resistencia nativa vigente, sin borrar velocidad anterior ni cambiar daño24/ralentización/radio24/cap32/cooldown. Publica su propio LivingKnockBackEvent después del daño y slow: admite veto, reducción y redirección, rechaza valores no finitos y mantiene el máximo autorado aunque un listener amplifique fuerza. Revalida caster/objetivo tras el evento antes de añadir movimiento; traslados externos se conservan. Daño o efectos ya concedidos siguen siendo una activación pagada, no un reintento gratis. No reemplaza ni cancela retroactivamente el knockback propio del daño nativo.

Cuatro GameTests nuevos/24casos en esa misma fuente: doce casos de resistencia estable o cambiada en el callback de slow (nativo/copia ×0/.5/1), ocho políticas de evento (veto, mitad+redirigir, NaN, amplificación limitada) y cuatro traslados de caster/objetivo con reentrada rechazada. Se captura velocidad después del daño y antes del extra; el control de resistencia parte de velocidad no nula. La base3c718e5/CI47680516695 también está descargada y aprobada738, pero no se usa para acreditar los eventos posteriores. WorldbreakerChallenge revisado mantiene su veto/redirección nativo de aggro y no necesitó empuje artificial ni cambios de IA.

Sustituye pendientes738/740 hasta985d02a, incluyendo regresiones anteriores de movilidad/calzada. No acredita compatibilidad universal con listeners, nuevos poderes, balance final ni rendimiento FPS/TPS. **El JAR directo publicado sigue siendo fuente0faf4ba/727 y no contiene estas mejoras posteriores.** No publicación nueva ni cierre global de reforma; los cambios documentales posteriores no se atribuyen a esta CI.
