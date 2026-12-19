package pixelacademy.combate;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public abstract class Combatiente {
    private int saludActual;
    private int saludMaxima;
    private int ataqueBase;
    private int defensa;
    private Vector2 posicion;
    private EstadoVital estado;
    private float recargaAtaque;
    private float tiempoRestanteAtaque;

    public void atacar(Combatiente objetivo) { /* TODO */ }
    public void recibirAtaque(int ataque) { /* TODO */ }
    public void recibirDanio(int danio) { /* TODO */ }
    public void recibirDanioPorcentual(float porcentaje) { /* TODO */ }
    public boolean estaDerrotado() { return false; /* TODO */ }
    public boolean puedeAtacar() { return false; /* TODO */ }
    public float distanciaA(Combatiente otro) { return 0f; /* TODO */ }
    public void actualizarRecarga(float delta) { /* TODO */ }
    protected abstract void alSerDerrotado();
    protected int calcularAtaque() { return 0; /* TODO */ }
    protected boolean curar(int cantidad) { return false; /* TODO */ }
    protected void ampliarSaludMaxima(int cantidad) { /* TODO */ }
    protected void restablecer(Vector2 posicion) { /* TODO */ }
    protected void desplazar(Vector2 direccion, float distancia) { /* TODO */ }
    protected float porcentajeSalud() { return 0f; /* TODO */ }
}
