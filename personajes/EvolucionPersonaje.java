package pixelacademy.personajes;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;

public class EvolucionPersonaje implements ReceptorRecompensa {
    private static final int TOPE_SALUD = 200;
    private static final int TOPE_MANA = 50;
    private int experiencia;

    public boolean autorizarMejora(AtributoVital atributo, int nuevoMaximo) { return false; /* TODO */ }
    public void ganarExperiencia(int puntos) { /* TODO */ }
    @Override public boolean recibirRecompensa(Recompensa recompensa) { return false; /* TODO */ }
}
