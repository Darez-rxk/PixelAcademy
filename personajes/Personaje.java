package pixelacademy.personajes;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;

public class Personaje extends Combatiente {
    private String nombre;
    private int manaActual;
    private int manaMaximo;
    private float tiempoInvulnerable;
    private Apariencia apariencia;   // composición 1 a 1
    private GestorHabilidades gestorHabilidades;   // composición 1 a 1
    private Inventario inventario;   // composición 1 a 1
    private EvolucionPersonaje evolucionPersonaje;   // composición 1 a 1

    public Personaje(String nombre, Apariencia apariencia) { /* TODO */ }
    private void inicializarAtributosBase() { /* TODO */ }
    public void personalizarApariencia(Apariencia apariencia) { /* TODO */ }
    @Override public void recibirDanio(int danio) { /* TODO */ }
    @Override protected void alSerDerrotado() { /* TODO */ }
    @Override protected int calcularAtaque() { return 0; /* TODO */ }
    public boolean recuperar(AtributoVital atributo, int cantidad) { return false; /* TODO */ }
    public boolean aplicarEvolucion(AtributoVital atributo, int cantidad) { return false; /* TODO */ }
    public boolean consumirMana(int costo) { return false; /* TODO */ }
    public boolean puedeActuar() { return false; /* TODO */ }
    public void reaparecer(Vector2 puntoInicio) { /* TODO */ }
    public boolean usarHabilidad(int ranura) { return false; /* TODO */ }
    public void mover(Direccion direccion, float delta) { /* TODO */ }
    public void saltar() { /* TODO */ }
    public void interactuar(Interactuable elemento) { /* TODO */ }
}
