package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Personaje;

/**
 * Paso de un lugar a otro (rfef13, rfef14, rfef15).
 * Se puede cruzar si el destino está desbloqueado según el progreso (rfef15) y, si
 * tiene condición de acceso, esta se cumple (rfef14).
 * Supuesto: condicionAcceso es el id de un elemento del escenario de origen que debe
 * permitir el paso (puerta abierta o barricada rota). Vacío o null = sin condición.
 */
public class PuntoConexion {
    private static final float RADIO_USO = 32f;   // supuesto, igual al de interacción

    private final Vector2 posicion;
    private final Vector2 posicionLlegada;
    private final String condicionAcceso;
    private final Escenario destino;   // asociación 0..* a 1
    private final BusEventos busEventos;
    private Escenario origen;

    /**
     * @param posicionLlegada lugar del escenario destino donde aparece el jugador
     */
    public PuntoConexion(Vector2 posicion, Escenario destino, Vector2 posicionLlegada,
                         String condicionAcceso, BusEventos busEventos) {
        if (posicion == null || destino == null || posicionLlegada == null || busEventos == null) {
            throw new IllegalArgumentException("Punto de conexión incompleto");
        }
        this.posicion = new Vector2(posicion);
        this.destino = destino;
        this.posicionLlegada = new Vector2(posicionLlegada);
        this.condicionAcceso = condicionAcceso == null ? "" : condicionAcceso;
        this.busEventos = busEventos;
    }

    public boolean puedeCruzar(Personaje personaje) {
        return destino.estaDesbloqueado() && cumpleCondicionAcceso();
    }

    /**
     * Publica ZONA_INGRESADA con el id del escenario destino (rfef13).
     * PENDIENTE (pedido P4 a Personajes vía M0): trasladar al personaje a
     * posicionLlegada necesita una acción de Personaje que lo ubique sin restablecer
     * sus atributos (reaparecer sí los restablece).
     */
    public void cruzar(Personaje personaje) {
        if (!puedeCruzar(personaje)) {
            return;
        }
        busEventos.publicar(new EventoJuego(TipoEvento.ZONA_INGRESADA, destino.getId()));
    }

    // ---------- Uso interno del paquete ----------

    void vincularOrigen(Escenario origen) {
        this.origen = origen;
    }

    boolean estaCercaDe(Vector2 punto) {
        return punto != null && punto.dst(posicion) <= RADIO_USO;
    }

    private boolean cumpleCondicionAcceso() {
        if (condicionAcceso.isEmpty()) {
            return true;
        }
        return origen != null && origen.elementoPermitePaso(condicionAcceso);
    }

    // ---------- Consultas para la pantalla y Juego ----------

    public Vector2 getPosicion() {
        return new Vector2(posicion);
    }

    public Vector2 getPosicionLlegada() {
        return new Vector2(posicionLlegada);
    }

    public Escenario getDestino() {
        return destino;
    }
}
