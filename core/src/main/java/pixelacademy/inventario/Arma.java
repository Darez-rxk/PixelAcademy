package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Arma extends Objeto implements Equipable {
    private int bonoAtaque;
    private float alcance;
    private float tiempoRecarga;

    @Override public int calcularAtaque(int ataqueBase) { return 0; /* TODO */ }
    @Override public boolean estaEnAlcance(float distancia) { return false; /* TODO */ }
    @Override public float calcularRecarga(float recargaBase) { return 0f; /* TODO */ }
}
