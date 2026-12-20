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
