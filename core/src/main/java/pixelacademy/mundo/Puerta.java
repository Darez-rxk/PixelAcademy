package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.personajes.Personaje;

/**
 * Puerta (Anexo B.2, rfeic16). Sin cerradura se abre al interactuar; con cerradura
 * solo se abre con su llave, que llega desde Inventario por ReceptorDeObjeto (punto 5).
 * El estado abierto se conserva durante la partida (rfef12) y solo se restablece al
 * reiniciar el nivel.
 */
public class Puerta extends ElementoEscenario implements Interactuable, ReceptorDeObjeto {
    static final String MENSAJE_BLOQUEADA = "Puerta bloqueada";

    private final boolean conCerradura;
    private boolean abierta;

    public Puerta(String id, Vector2 posicion, float ancho, float alto, boolean conCerradura) {
        super(id, posicion, ancho, alto, true);
        this.conCerradura = conCerradura;
    }

    @Override
    public void interactuar(Personaje personaje) {
        if (abierta) {
            return;
        }
        if (conCerradura) {
            mostrarMensaje(MENSAJE_BLOQUEADA);
            return;
        }
        abrir();
    }

    /** Punto 5: devuelve true solo si la puerta se abrió con este objeto. */
    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        if (abierta || !conCerradura || objeto == null) {
            return false;
        }
        if (!objeto.verificarCompatibilidad(getId())) {
            mostrarMensaje(MENSAJE_BLOQUEADA);
            return false;
        }
        abrir();
        return true;
    }

    @Override
    public boolean bloqueaPaso(Vector2 posicion) {
        return !abierta && super.bloqueaPaso(posicion);
    }

    @Override
    boolean permitePaso() {
        return abierta;
    }

    @Override
    void restablecerEstado() {
        abierta = false;
    }

    private void abrir() {
        abierta = true;
        mostrarMensaje("");
    }
}
