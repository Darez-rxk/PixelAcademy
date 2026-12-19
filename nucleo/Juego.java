package pixelacademy.nucleo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.personajes.*;

public class Juego implements ObservadorEventos {
    private boolean enPausa;
    private final List<Personaje> personajes = new ArrayList<>();   // composición 1 a 0..*
    private final List<Nivel> niveles = new ArrayList<>();   // composición 1 a 3
    private BusEventos busEventos;   // composición 1 a 1
    private SistemaCombate sistemaCombate;   // composición 1 a 1
    private GestorMisiones gestorMisiones;   // composición 1 a 1
    private Progreso progreso;   // composición 1 a 1
    private GestorGuardado gestorGuardado;   // composición 1 a 1

    public Personaje crearPersonaje(String nombre, Apariencia apariencia) { return null; /* TODO */ }
    private boolean validarNombre(String nombre) { return false; /* TODO */ }
    public Personaje seleccionarPersonaje(String nombre) { return null; /* TODO */ }
    public boolean iniciarNivel(int numero) { return false; /* TODO */ }
    public void reiniciarNivel() { /* TODO */ }
    public void pausar() { /* TODO */ }
    public void reanudar() { /* TODO */ }
    public void actualizar(float delta) { /* TODO */ }
    @Override public void alRecibirEvento(EventoJuego evento) { /* TODO */ }
}
