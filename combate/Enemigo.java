package pixelacademy.combate;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Enemigo extends Combatiente {
    private String id;
    private String nombre;
    private float velocidad;
    private float rangoDeteccion;
    private float rangoRetorno;
    private Vector2 posicionInicial;
    private EstadoEnemigo estadoIA;
    private List<String> botin;
    private HabilidadEnemigo especial;   // composición 1 a 1

    public void actualizarComportamiento(float delta, Combatiente objetivo) { /* TODO */ }
    public boolean estaEnRangoDeAtaque(Combatiente objetivo) { return false; /* TODO */ }
    public boolean usarHabilidadEspecial(Combatiente objetivo) { return false; /* TODO */ }
    public boolean entregarBotin(Inventario inventario) { return false; /* TODO */ }
    @Override protected void alSerDerrotado() { /* TODO */ }
    public void reiniciar() { /* TODO */ }
}
