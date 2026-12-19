package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Muro del Anexo B.3 (paredes, mesas, estantes y mobiliario): siempre sólido (rfmn2v1.1). */
public class Muro extends ElementoEscenario {

    public Muro(String id, Vector2 posicion, float ancho, float alto) {
        super(id, posicion, ancho, alto, true);
    }
}
