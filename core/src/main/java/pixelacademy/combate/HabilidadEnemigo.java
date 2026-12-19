package pixelacademy.combate;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class HabilidadEnemigo {
    private String nombre;
    private float multiplicador;
    private float alcance;
    private float tiempoRecarga;
    private float tiempoRestante;

    public boolean estaDisponible() { return false; /* TODO */ }
    public void activar() { /* TODO */ }
    public void actualizarRecarga(float delta) { /* TODO */ }
    public void reducirRecarga(float porcentaje) { /* TODO */ }
    public int calcularAtaque(int ataqueBase) { return 0; /* TODO */ }
}
