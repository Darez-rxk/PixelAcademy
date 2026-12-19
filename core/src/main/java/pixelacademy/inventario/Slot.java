package pixelacademy.inventario;

/**
 * Un espacio de la barra de inventario: un objeto y su cantidad.
 * La regla de apilamiento la decide el objeto (puedeApilarseCon), no el Slot.
 */
public class Slot {
    private int cantidad;
    private Objeto objeto;

    public boolean estaVacio() {
        return objeto == null;
    }

    public boolean puedeApilar(Objeto objeto) {
        return !estaVacio() && this.objeto.puedeApilarseCon(objeto, cantidad);
    }

    public boolean agregar(Objeto objeto) {
        if (objeto == null) {
            return false;
        }
        if (estaVacio()) {
            this.objeto = objeto;
            this.cantidad = 1;
            return true;
        }
        if (puedeApilar(objeto)) {
            cantidad++;
            return true;
        }
        return false;
    }

    /** Descuenta una unidad y libera el espacio al llegar a cero (rfuo12). */
    public void quitarUnidad() {
        if (estaVacio()) {
            return;
        }
        cantidad--;
        if (cantidad <= 0) {
            vaciar();
        }
    }

    /** Elimina todas las unidades del espacio (descarte, Anexo C.1). */
    public void vaciar() {
        objeto = null;
        cantidad = 0;
    }

    // ---- Ayudas internas del módulo (visibilidad de paquete) ----

    /** Copia para simular una entrega sin tocar el inventario real (rfao6). */
    Slot copia() {
        Slot copia = new Slot();
        copia.objeto = objeto;
        copia.cantidad = cantidad;
        return copia;
    }

    Objeto contenido() {
        return objeto;
    }

    boolean contiene(Object otro) {
        return otro != null && objeto == otro;
    }

    void mostrarEn(VistaInventario vista, int indice, boolean seleccionado, boolean equipado) {
        if (estaVacio()) {
            vista.mostrarEspacioVacio(indice);
        } else {
            objeto.mostrarEnEspacio(vista, indice, cantidad, seleccionado, equipado);
        }
    }
}
