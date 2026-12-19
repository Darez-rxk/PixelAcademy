package pixelacademy.personajes;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.ReceptorRecompensa;

/**
 * Evolución del personaje: topes de las mejoras permanentes, contador de mejoras y
 * experiencia (rfep16 a rfep20, Anexo A.4). Receptor de recompensas EXPERIENCIA (punto 9).
 *
 * Responsabilidad única: Personaje sabe cuánto vale su atributo; EvolucionPersonaje
 * sabe hasta dónde puede crecer y cuántas mejoras se aplicaron.
 */
public class EvolucionPersonaje implements ReceptorRecompensa {
    private static final int TOPE_SALUD = 200;
    private static final int TOPE_MANA = 50;
    private static final int EXPERIENCIA_MAXIMA_POR_RECOMPENSA = 9999;

    private int experiencia;
    private int mejorasAplicadas;

    EvolucionPersonaje() {
        this.experiencia = 0;
        this.mejorasAplicadas = 0;
    }

    /**
     * CU-PER-015/016/017/018: autoriza que el atributo pase a nuevoMaximo si no supera su
     * tope; si la autoriza, la cuenta como mejora aplicada (rfep18). Si la rechaza, no
     * cambia nada (rfep17) y Personaje responde false a Inventario.
     */
    public boolean autorizarMejora(AtributoVital atributo, int nuevoMaximo) {
        if (atributo == null || nuevoMaximo > topeDe(atributo)) {
            return false;
        }
        mejorasAplicadas++;
        return true;
    }

    /** rfep20: suma puntos a la experiencia acumulada (no hay subida de nivel en esta versión). */
    public void ganarExperiencia(int puntos) {
        if (puntos > 0) {
            experiencia += puntos;
        }
    }

    /** CU-PER-019: acepta recompensas EXPERIENCIA con cantidad de 1 a 9999. */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.EXPERIENCIA) {
            return false;
        }
        int cantidad = recompensa.getCantidad();
        if (cantidad < 1 || cantidad > EXPERIENCIA_MAXIMA_POR_RECOMPENSA) {
            return false;
        }
        ganarExperiencia(cantidad);
        return true;
    }

    private static int topeDe(AtributoVital atributo) {
        return atributo == AtributoVital.SALUD ? TOPE_SALUD : TOPE_MANA;
    }

    /** Consultas para el HUD y el progreso (regla 5 del contrato). */
    public int getExperiencia() {
        return experiencia;
    }

    public int getMejorasAplicadas() {
        return mejorasAplicadas;
    }
}
