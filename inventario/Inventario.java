package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Inventario implements ReceptorRecompensa {
    private static final int CAPACIDAD = 8;
    private int indiceSeleccionado;
    private Set<String> entregasRegistradas;
    private final Slot[] slots = new Slot[CAPACIDAD];   // composición 1 a 8
    private Equipable armaEquipada;   // asociación 1 a 0..1
    private CatalogoObjetos catalogoObjetos;   // asociación 1 a 1

    public void seleccionarSlot(int indice) { /* TODO */ }
    public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) { return false; /* TODO */ }
    private boolean hayCapacidad(List<Objeto> objetos) { return false; /* TODO */ }
    public boolean usarSobrePersonaje(Personaje personaje) { return false; /* TODO */ }
    public boolean usarSobreElemento(Personaje personaje, ReceptorDeObjeto receptor) { return false; /* TODO */ }
    public boolean equiparArma(int indice) { return false; /* TODO */ }
    public int calcularAtaqueConArma(int ataqueBase) { return 0; /* TODO */ }
    public boolean descartarSeleccionado() { return false; /* TODO */ }
    @Override public boolean recibirRecompensa(Recompensa recompensa) { return false; /* TODO */ }
}
