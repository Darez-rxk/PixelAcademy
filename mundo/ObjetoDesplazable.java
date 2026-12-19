package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Objeto desplazable (Anexo B.3, rfeic19). Es sólido; al chocar con él el jugador
 * lo empuja la misma distancia que intentaba avanzar, si el destino está libre de
 * muros, barricadas y otros objetos, y dentro de los límites (CU-MUN-019).
 * Moverlo no implica recogerlo (Anexo G.1).
 */
public class ObjetoDesplazable extends ElementoEscenario implements Colisionable {
    static final String NO_SE_PUEDE_MOVER = "No se puede mover el objeto";

    private Escenario escenario;
    private final Vector2 empujePendiente = new Vector2();

    public ObjetoDesplazable(String id, Vector2 posicion, float ancho, float alto) {
        super(id, posicion, ancho, alto, true);
    }

    @Override
    public void alColisionar(Personaje personaje) {
        if (escenario == null || empujePendiente.isZero()) {
            return;
        }
        Vector2 destino = getPosicion().add(empujePendiente);
        empujePendiente.setZero();
        if (escenario.puedeOcupar(this, destino)) {
            moverA(destino);
            mostrarMensaje("");
        } else {
            mostrarMensaje(NO_SE_PUEDE_MOVER);
        }
    }

    // ---------- Uso interno del paquete ----------

    void vincularCon(Escenario escenario) {
        this.escenario = escenario;
    }

    /** Escenario indica la dirección y distancia del empuje antes de avisar la colisión. */
    void prepararEmpuje(Vector2 desplazamiento) {
        empujePendiente.set(desplazamiento);
    }
}
