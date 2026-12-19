package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public abstract class Objeto {
    private String id;
    private String nombre;
    private String descripcion;
    private boolean esencial;

    public boolean puedeApilarseCon(Objeto otro, int cantidadActual) { return false; /* TODO */ }
    public boolean puedeDescartarse() { return false; /* TODO */ }
}
