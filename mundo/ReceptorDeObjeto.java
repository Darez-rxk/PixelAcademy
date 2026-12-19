package pixelacademy.mundo;

import pixelacademy.inventario.UtilizableEnEscenario;

/**
 * Clase compartida congelada (punto 5): elemento sobre el que Inventario usa una llave
 * o herramienta. Devuelve true solo si la puerta se abrió o la barricada se rompió.
 */
public interface ReceptorDeObjeto {
    boolean recibirObjeto(UtilizableEnEscenario objeto);
}
