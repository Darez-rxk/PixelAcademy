package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Consumible extends Objeto implements AplicableAPersonaje {
    private AtributoVital atributo;
    private int cantidad;

    @Override public boolean aplicarA(Personaje personaje) { return false; /* TODO */ }
    @Override public boolean puedeApilarseCon(Objeto otro, int cantidadActual) { return false; /* TODO */ }
}
