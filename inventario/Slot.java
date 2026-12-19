package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Slot {
    private int cantidad;
    private Objeto objeto;   // asociación 0..* a 0..1

    public boolean estaVacio() { return false; /* TODO */ }
    public boolean puedeApilar(Objeto objeto) { return false; /* TODO */ }
    public boolean agregar(Objeto objeto) { return false; /* TODO */ }
    public void quitarUnidad() { /* TODO */ }
    public void vaciar() { /* TODO */ }
}
