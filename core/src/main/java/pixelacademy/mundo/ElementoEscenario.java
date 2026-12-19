package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public abstract class ElementoEscenario {
    private String id;
    private Vector2 posicion;
    private boolean solido;

    public boolean bloqueaPaso(Vector2 posicion) { return false; /* TODO */ }
    public boolean estaCercaDe(Vector2 posicion) { return false; /* TODO */ }
}
