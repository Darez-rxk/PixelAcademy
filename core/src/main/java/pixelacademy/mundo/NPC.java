package pixelacademy.mundo;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/** Personaje no jugable (Anexo B.2, rfeic18): muestra su diálogo con su nombre. */
public class NPC extends ElementoEscenario implements Interactuable {
    static final String SIN_DIALOGO = "Este personaje no tiene nada que decir";

    private final String nombre;
    private final List<String> dialogo;

    public NPC(String id, Vector2 posicion, float ancho, float alto, String nombre, List<String> dialogo) {
        super(id, posicion, ancho, alto, true);
        this.nombre = nombre;
        this.dialogo = dialogo == null ? List.of() : List.copyOf(dialogo);
    }

    @Override
    public void interactuar(Personaje personaje) {
        if (dialogo.isEmpty()) {
            mostrarMensaje(SIN_DIALOGO);
            return;
        }
        mostrarMensaje(nombre + ": " + String.join("\n", dialogo));
    }
}
