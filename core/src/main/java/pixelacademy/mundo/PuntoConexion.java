package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class PuntoConexion {
    private Vector2 posicion;
    private String condicionAcceso;
    private Escenario destino;   // asociación 0..* a 1

    public boolean puedeCruzar(Personaje personaje) { return false; /* TODO */ }
    public void cruzar(Personaje personaje) { /* TODO */ }
}
