package pixelacademy.personajes;

import java.util.List;

import pixelacademy.combate.Enemigo;
import pixelacademy.inventario.VistaInventario;
import pixelacademy.mundo.ReceptorDeObjeto;

/**
 * Contrato segregado (ISP) para operaciones de inventario del personaje.
 */
public interface PortadorInventario {
    boolean recibirEntrega(String idEntrega, List<String> idsObjetos);

    boolean recogerBotin(Enemigo enemigo);

    void seleccionarObjeto(int indice);

    boolean usarObjetoSeleccionado(ReceptorDeObjeto receptor);

    boolean descartarObjetoSeleccionado();

    void mostrarInventarioEn(VistaInventario vista);

    void registrarEstadoDeIngreso();

    void restablecerEstadoDeIngreso();
}
