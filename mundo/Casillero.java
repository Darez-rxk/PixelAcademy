package pixelacademy.mundo;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Casillero (Anexo B.2, rfeic17, RN-12). Entrega su contenido una sola vez.
 * Si el Inventario rechaza la entrega por falta de capacidad (RN-13), el casillero
 * sigue cerrado para que el jugador pueda volver a intentarlo.
 * El idEntrega es único por casillero ("entrega_" + id), así Inventario lo registra
 * una sola vez (RN-14, punto 6).
 */
public class Casillero extends ElementoEscenario implements Interactuable {
    static final String ABIERTO = "Casillero abierto";
    static final String YA_ABIERTO = "El casillero ya está abierto";

    private boolean abierto;
    private final List<String> contenido;

    /** @param contenido identificadores del Anexo C.2 (ej.: "herramienta_laboratorio") */
    public Casillero(String id, Vector2 posicion, float ancho, float alto, List<String> contenido) {
        super(id, posicion, ancho, alto, true);
        this.contenido = contenido == null ? List.of() : List.copyOf(contenido);
    }

    @Override
    public void interactuar(Personaje personaje) {
        if (abierto) {
            mostrarMensaje(YA_ABIERTO);
            return;
        }
        if (entregarContenido(personaje)) {
            abierto = true;
            mostrarMensaje(ABIERTO);
        }
    }

    @Override
    void restablecerEstado() {
        abierto = false;
    }

    String idEntrega() {
        return "entrega_" + getId();
    }

    /**
     * PENDIENTE (pedido P1 a Personajes vía M0): Personaje no ofrece aún una acción
     * para recibir objetos en su Inventario. Cuando exista
     * Personaje.recibirEntrega(idEntrega, idsObjetos), esta línea queda:
     *   return personaje.recibirEntrega(idEntrega(), contenido);
     * Mientras tanto solo se abren los casilleros vacíos.
     */
    private boolean entregarContenido(Personaje personaje) {
        return contenido.isEmpty();
    }
}
