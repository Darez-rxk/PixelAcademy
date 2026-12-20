package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/**
 * Elemento ubicado en un escenario (Anexos B.2 y B.3).
 *
 * Decisiones de diseño:
 * - Abierta a extensión (OCP): cada elemento redefine solo lo que lo distingue
 *   (bloquear el paso, interactuar, recibir objetos o colisionar).
 * - Los métodos sin modificador son internos del paquete pixelacademy.mundo y no
 *   forman parte del contrato: los usa Escenario para coordinar a sus elementos.
 * - Los get existen solo porque la pantalla necesita dibujar el elemento y mostrar
 *   sus mensajes (regla 5 del contrato).
 */
public abstract class ElementoEscenario {
    /** Distancia máxima, en píxeles, para interactuar con un elemento (supuesto, el ERS no la fija). */
    private static final float RADIO_INTERACCION = 32f;

    private final String id;
    private final Vector2 posicion;
    private final Vector2 posicionInicial;
    private final float ancho;
    private final float alto;
    private final boolean solido;
    private String ultimoMensaje = "";

    /**
     * @param posicion esquina inferior izquierda del elemento, en píxeles del escenario
     */
    protected ElementoEscenario(String id, Vector2 posicion, float ancho, float alto, boolean solido) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El elemento necesita un identificador");
        }
        if (posicion == null || ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("Posición o tamaño inválidos para " + id);
        }
        this.id = id;
        this.posicion = new Vector2(posicion);
        this.posicionInicial = new Vector2(posicion);
        this.ancho = ancho;
        this.alto = alto;
        this.solido = solido;
    }

    /** rfmn2: un elemento sólido impide el paso por el área que ocupa. */
    public boolean bloqueaPaso(Vector2 posicion) {
        return solido && contiene(posicion);
    }

    /** Indica si el jugador está lo bastante cerca para interactuar con el elemento. */
    public boolean verificarCercania(Vector2 posicion) {
        return posicion != null && distanciaA(posicion) <= RADIO_INTERACCION;
    }

    // ---------- Uso interno del paquete ----------

    boolean contiene(Vector2 punto) {
        return punto != null
                && punto.x >= posicion.x && punto.x <= posicion.x + ancho
                && punto.y >= posicion.y && punto.y <= posicion.y + alto;
    }

    boolean seSuperponeCon(Vector2 otraPosicion, float otroAncho, float otroAlto) {
        return otraPosicion.x < posicion.x + ancho && otraPosicion.x + otroAncho > posicion.x
                && otraPosicion.y < posicion.y + alto && otraPosicion.y + otroAlto > posicion.y;
    }

    float distanciaA(Vector2 punto) {
        float dx = Math.max(Math.max(posicion.x - punto.x, 0f), punto.x - (posicion.x + ancho));
        float dy = Math.max(Math.max(posicion.y - punto.y, 0f), punto.y - (posicion.y + alto));
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    boolean esSolido() {
        return solido;
    }

    /** Para condiciones de acceso (rfef14): true si el elemento ya no impide avanzar. */
    boolean permitePaso() {
        return !solido;
    }

    void moverA(Vector2 nuevaPosicion) {
        posicion.set(nuevaPosicion);
    }

    void mostrarMensaje(String mensaje) {
        ultimoMensaje = mensaje;
    }

    /** rfmn11: vuelve al estado inicial al reiniciar el nivel. */
    void restablecer() {
        posicion.set(posicionInicial);
        ultimoMensaje = "";
        restablecerEstado();
    }

    /** Cada subclase con estado propio lo devuelve a su valor inicial. */
    void restablecerEstado() {
        // Por defecto no hay estado que restablecer.
    }

    // ---------- Consultas para la pantalla ----------

    public String getId() {
        return id;
    }

    public Vector2 getPosicion() {
        return new Vector2(posicion);
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }

    /** Último mensaje para el jugador ("Puerta bloqueada", "Casillero abierto"...), o vacío. */
    public String getUltimoMensaje() {
        return ultimoMensaje;
    }
}
