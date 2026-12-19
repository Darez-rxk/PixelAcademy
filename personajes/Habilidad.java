package pixelacademy.personajes;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;

public abstract class Habilidad {
    private String nombre;
    private int costoMana;
    private float duracion;
    private float tiempoRecarga;
    private float tiempoRestante;

    public boolean ejecutar(Personaje personaje) { return false; /* TODO */ }
    protected abstract void aplicarEfecto(Personaje personaje);
    public boolean estaDisponible() { return false; /* TODO */ }
    public void actualizarRecarga(float delta) { /* TODO */ }
}
