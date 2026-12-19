package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Escenario {
    private String id;
    private String nombre;
    private float ancho;
    private float alto;
    private boolean desbloqueado;
    private final List<ElementoEscenario> elementos = new ArrayList<>();   // composición 1 a 0..*
    private final List<PuntoConexion> puntosConexion = new ArrayList<>();   // composición 1 a 0..*
    private final List<Enemigo> enemigos = new ArrayList<>();   // composición 1 a 0..9

    public boolean estaDentroDeLimites(Vector2 posicion) { return false; /* TODO */ }
    public boolean hayObstaculoSolido(Vector2 posicion) { return false; /* TODO */ }
    public ElementoEscenario buscarElementoCercano(Vector2 posicion) { return null; /* TODO */ }
    public List<Enemigo> buscarEnemigosEnRango(Vector2 posicion, float alcance) { return null; /* TODO */ }
    public void reiniciarEnemigos() { /* TODO */ }
    public void desbloquear() { /* TODO */ }
}
