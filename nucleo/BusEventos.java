package pixelacademy.nucleo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.personajes.*;

public class BusEventos {
    private final List<ObservadorEventos> suscriptores = new ArrayList<>();   // asociación 1 a 0..*

    public void suscribir(ObservadorEventos observador) { /* TODO */ }
    public void publicar(EventoJuego evento) { /* TODO */ }
}
