package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.EnemigoDoble;
import pixelacademy.mundo.Dobles.JefeDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;

class NivelTest {
    private PersonajeDoble personaje;
    private JefeDoble jefe;
    private EnemigoDoble comun;
    private Escenario lab;

    @BeforeEach
    void preparar() {
        personaje = new PersonajeDoble();
        jefe = new JefeDoble();
        comun = new EnemigoDoble();
        lab = new Escenario("lab", "Lab", 400, 300, true, List.of(), List.of(comun, jefe));
    }

    private Nivel nivel(EstadoNivel estado, com.badlogic.gdx.math.Vector2 inicio) {
        return new Nivel(1, "Sistemas", estado, inicio, List.of(lab), jefe);
    }

    @Test
    void nivelBloqueadoNoSePuedeIniciar_rfmn3() {
        Nivel nivel = nivel(EstadoNivel.BLOQUEADO, v(10, 10));
        assertFalse(nivel.puedeIniciarse());
        assertEquals("Nivel bloqueado", nivel.getUltimoMensaje());
        nivel.desbloquear();
        assertTrue(nivel.puedeIniciarse());
    }

    @Test
    void desbloquearNoBorraElCompletado_RN42() {
        Nivel nivel = nivel(EstadoNivel.DESBLOQUEADO, v(10, 10));
        jefe.derrotado = true;
        nivel.completar();
        nivel.desbloquear();
        assertEquals(EstadoNivel.COMPLETADO, nivel.getEstado());
    }

    @Test
    void victoriaSoloConElJefeFinalDerrotado_rfmn5_RN31() {
        Nivel nivel = nivel(EstadoNivel.DESBLOQUEADO, v(10, 10));
        assertFalse(nivel.evaluarVictoria());
        nivel.completar();
        assertEquals(EstadoNivel.DESBLOQUEADO, nivel.getEstado());
        jefe.derrotado = true;
        assertTrue(nivel.evaluarVictoria());
        nivel.completar();
        nivel.completar();
        assertEquals(EstadoNivel.COMPLETADO, nivel.getEstado());
    }

    @Test
    void reubicarLlevaAlPuntoDeInicioYReiniciaComunes_rfmn4_rfmn10_RN41() {
        Nivel nivel = nivel(EstadoNivel.DESBLOQUEADO, v(64, 240));
        jefe.derrotado = true;
        nivel.reubicar(personaje);
        assertEquals(List.of(v(64, 240)), personaje.reapariciones);
        assertEquals(1, comun.reinicios);
        assertEquals(0, jefe.reinicios);
    }

    @Test
    void sinPuntoDeInicioAvisa() {
        Nivel nivel = nivel(EstadoNivel.DESBLOQUEADO, null);
        nivel.reubicar(personaje);
        assertTrue(personaje.reapariciones.isEmpty());
        assertEquals("Punto de inicio no definido", nivel.getUltimoMensaje());
    }

    @Test
    void reinicioManualTambienRestableceAlJefe_RN33() {
        Nivel nivel = nivel(EstadoNivel.DESBLOQUEADO, v(64, 240));
        jefe.derrotado = true;
        nivel.reiniciar();
        assertEquals(1, jefe.reinicios);
        assertFalse(nivel.evaluarVictoria());
    }

    @Test
    void desbloqueaUnEscenarioPorSuId_rfef15() {
        Escenario oficina = new Escenario("oficina", "Oficina", 10, 10, false, List.of(), List.of());
        Nivel nivel = new Nivel(3, "Admin", EstadoNivel.DESBLOQUEADO, v(1, 1), List.of(lab, oficina), jefe);
        assertTrue(nivel.desbloquearEscenario("oficina"));
        assertTrue(oficina.estaDesbloqueado());
        assertFalse(nivel.desbloquearEscenario("no_existe"));
    }

    @Test
    void fabricaCreaLosTresNivelesDelAnexoB1() {
        Map<String, List<Enemigo>> enemigos = Map.of("nivel1_laboratorio_computacion", List.of(jefe));
        Map<Integer, Jefe> jefes = Map.of(1, jefe);
        List<Nivel> niveles = FabricaNiveles.crearNiveles(new BusEventosDoble(), enemigos, jefes);

        assertEquals(3, niveles.size());
        assertEquals(EstadoNivel.DESBLOQUEADO, niveles.get(0).getEstado());
        assertEquals(EstadoNivel.BLOQUEADO, niveles.get(1).getEstado());
        assertEquals(EstadoNivel.BLOQUEADO, niveles.get(2).getEstado());
        assertEquals("nivel1_patio", niveles.get(0).getEscenarioInicial().getId());
        assertEquals("nivel3_pasillo", niveles.get(2).getEscenarioInicial().getId());
        jefe.derrotado = true;
        assertTrue(niveles.get(0).evaluarVictoria());
    }

    @Test
    void enElNivel1LaBarricadaCierraElLaboratorio() {
        List<Nivel> niveles = FabricaNiveles.crearNiveles(new BusEventosDoble(), Map.of(), Map.of());
        Escenario patio = niveles.get(0).getEscenarioInicial();
        Escenario pasillo = patio.getPuntosConexion().get(0).getDestino();
        PuntoConexion haciaLab = pasillo.buscarPuntoConexionCercano(v(780, 240));
        assertEquals("nivel1_laboratorio_computacion", haciaLab.getDestino().getId());
        assertFalse(haciaLab.puedeCruzar(personaje));
    }
}
