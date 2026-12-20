package pixelacademy.personajes;

/**
 * Contrato de solo lectura (ISP) para que las pantallas y el HUD consulten
 * el estado del personaje sin acoplarse a sus métodos de mutación.
 */
public interface EstadoPersonajeVista {
    String getNombre();

    int getSaludActual();

    int getSaludMaxima();

    int getManaActual();

    int getManaMaximo();

    boolean estaEnElAire();

    boolean estaDerrotado();

    Apariencia getApariencia();
}
