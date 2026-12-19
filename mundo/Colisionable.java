package pixelacademy.mundo;

import pixelacademy.personajes.Personaje;

/** Clase compartida congelada: elemento que reacciona cuando el jugador choca con él. */
public interface Colisionable {
    void alColisionar(Personaje personaje);
}
