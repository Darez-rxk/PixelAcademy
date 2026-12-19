package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Obstáculo peligroso (Anexo B.3, rfeic20, RN-08). No es sólido: el jugador puede
 * pisarlo y recibe un porcentaje de su salud máxima como daño.
 * Mundo no calcula ni declara la derrota: pide la acción a Personaje
 * (recibirDanioPorcentual) y Personajes se encarga del resto (RN-04, i-frames RN-25).
 */
public class ObstaculoPeligroso extends ElementoEscenario implements Colisionable {
    /** Fracción de la salud máxima, de 0 a 1 (ej.: 0.15 = 15 %). */
    private final float porcentajeDanio;

    public ObstaculoPeligroso(String id, Vector2 posicion, float ancho, float alto, float porcentajeDanio) {
        super(id, posicion, ancho, alto, false);
        if (porcentajeDanio <= 0f || porcentajeDanio > 1f) {
            throw new IllegalArgumentException("El porcentaje de daño va de 0 a 1: " + porcentajeDanio);
        }
        this.porcentajeDanio = porcentajeDanio;
    }

    @Override
    public void alColisionar(Personaje personaje) {
        if (personaje != null) {
            personaje.recibirDanioPorcentual(porcentajeDanio);
        }
    }
}
