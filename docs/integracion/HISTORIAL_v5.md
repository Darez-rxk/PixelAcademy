# Historial de cambios v5 (diagrama final 1.0)

Cada PR de la ronda v5 agrega aquí su sección. Formato: clase · cambio · por qué.

## PR Núcleo (M0)

| Clase | Cambio | Por qué |
|---|---|---|
| ObservadorEventos | `alRecibirEvento` → `recibirEvento` | Diagrama final 1.0: los métodos empiezan con un verbo. Se actualizaron Juego, SistemaCombate, GestorMisiones, TableroMisionesPrototipo y los tests. |
| EventoJuego | `coincideCon` → `verificarCoincidencia` | Convención `verificar…` para consultas booleanas. Se actualizaron los usos en Misiones (Objetivo, Logro, GestorMisiones), Combate, Juego, prototipo y tests. |
| TipoAtributo (nuevo nombre) | El enum `AtributoVital {SALUD, MANA}` pasa a llamarse `TipoAtributo` | El diagrama final usa AtributoVital como clase. Se actualizaron Consumible, ConsumibleEvolucion, CatalogoObjetos, Personaje, EvolucionPersonaje y los tests. Comportamiento sin cambios. |
| AtributoVital (clase nueva) | Valor actual y máximo con `consumir`, `recuperar`, `aumentarMaximo`, `verificarAgotado`, `restablecer` | Lo usan Combatiente (salud) y Personaje (maná) en los PR de Combate y Personajes. La adelanta el Núcleo para que ninguno espere al otro. 6 pruebas nuevas. |
| Juego | `iniciarJuego()`, `finalizarJuego()` y `verificarTerminado()`; acciones y `actualizar` se ignoran con el juego terminado | Diagrama final 1.0 y la inconsistencia 12 del documento de integración: no existía el fin de la partida. 4 pruebas nuevas. |
| PixelAcademyApp | Llama a `juego.iniciarJuego()` al arrancar | Usa el inicio de partida nuevo. El MVP queda igual. |
| docs | `contrato_integracion_v5.md`, `integracion/plan_v5.md` y este historial | Referencia para los PR de los módulos. |

Resultado: 396 pruebas en verde (antes 382) y el MVP sin cambios de comportamiento.

## PR Combate y enemigos (M4)

| Clase | Cambio | Por qué |
|---|---|---|
| Combatiente | `saludActual`/`saludMaxima` → `salud: AtributoVital` | Diagrama final 1.0. La regla "no baja de 0 ni pasa del máximo" ya vive en AtributoVital y no se repite aquí (DRY, SRP). Los getters de pantalla (`getSaludActual`, `getSaludMaxima`) siguen igual y ahora leen del atributo. |
| Combatiente | `estaDerrotado()` → `verificarVida()` (devuelve lo contrario: true si sigue con vida) | Convención `verificar…`. Se actualizaron los usos en Personaje, Nivel, Escenario, PantallaJuego, SistemaCombate, Enemigo, Jefe y los tests (cambio mecánico: `!estaDerrotado()` → `verificarVida()`). |
| Combatiente | `recibirDanio(int): void` → `recibirDanio(int): int`, que devuelve el daño aplicado | Diagrama final 1.0. Sirve para mostrar el número de daño real. Se actualizaron los overrides de Personaje (invulnerabilidad) y Jefe (fases) y los dobles de prueba. |
| Combatiente | `#curar(int): boolean` → `+curar(int): int` (público, devuelve lo recuperado) | Diagrama final 1.0. Personaje.recuperar sigue devolviendo boolean (`curar(...) > 0`), así Inventario no cambia. |
| Combatiente, Personaje, Enemigo, Jefe | `alSerDerrotado()` → `#derrotar()` | Nombre del diagrama final 1.0. Misma plantilla: se llama una sola vez al llegar la salud a 0 (RN-32). |
| Combatiente | `#obtenerSalud(): AtributoVital` (protegido) | Pedido de Personajes, aprobado por integración. Coincide con `#salud` del diagrama sin hacer público el atributo: Personaje se lo pasa a Evolucion para validar el tope y llamar a `aumentarMaximo`. `ampliarSaludMaxima` se mantiene y ahora delega en `salud.aumentarMaximo`. |
| Combatiente | Se borra el constructor sin parámetros `@Deprecated` | Era de transición para el esqueleto de Personaje (v3); ya nadie lo usa. |
| Jefe | `+verificarFaseDos(): boolean` | Diagrama final 1.0. Saca la condición "salud ≤ 50 %" (RN-30) a un método con nombre; `recibirDanio` lo usa para cambiar de fase. |
| HabilidadEnemigo | `estaDisponible()` → `verificarRecarga()` | Convención `verificar…`. Se actualizaron Enemigo y los tests. |
| LEEME.md (combate) | Diagrama del paquete con las firmas v5 | Para que el líder explique el paquete con los nombres nuevos. |

No se crean los controladores, Proyectil, CalculadoraDanio, BotinSuelo, EntradaBotin, InterfazCombateHUD ni las clases Evento* del diagrama: según la sección 6 del plan v5 ya tienen su correspondencia en el código (SistemaCombate, Enemigo/Jefe, BusEventos + EventoJuego) y se mantienen para no romper el MVP.

Pruebas: 2 nuevas (`recibirDanioDevuelveElDanioAplicado_v5`, `lasSubclasesVenLaMismaSaludQueUsaCombatiente_v5`), aserciones nuevas de `verificarFaseDos` en JefeTest y `curar` en CombatienteTest; 398 en verde en total (antes 396). MVP sin cambios de comportamiento.
