package pixelacademy.mundo;

import pixelacademy.personajes.Personaje;

/** Clase compartida congelada: elemento con el que el jugador interactúa (Puerta, Casillero, NPC). */
public interface Interactuable {
    void interactuar(Personaje personaje);
}
