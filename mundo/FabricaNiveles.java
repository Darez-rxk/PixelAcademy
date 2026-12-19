package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.CatalogoEnemigos;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.nucleo.BusEventos;

/**
 * Construye los tres niveles del Anexo B.1 con sus escenarios.
 *
 * Punto 3 (contrato v4): FabricaNiveles crea los enemigos comunes con
 * CatalogoEnemigos.crearEnemigo en los escenarios del Anexo D.1; Juego crea los 3 jefes
 * y los pasa en jefesPorNivel, y aquí se agregan al escenario que les corresponde.
 * Mundo no conoce los datos de cada enemigo (los tiene Combate) y Combate no conoce los mapas.
 * La cantidad (2 por escenario) y las posiciones de aparición son PROVISIONALES.
 *
 * MVP: el Nivel 1 tiene sus cinco escenarios con un ejemplo de cada elemento. La
 * distribución, tamaños, NPC y diálogos son PROVISIONALES: el ERS no define los mapas.
 * Los niveles 2 y 3 tienen sus escenarios vacíos por ahora.
 */
public final class FabricaNiveles {
    private static final float ANCHO = 800f;
    private static final float ALTO = 480f;
    private static final Vector2 INICIO_NIVEL = new Vector2(64f, 240f);

    private FabricaNiveles() {
    }

    /**
     * @param enemigosPorEscenario enemigos adicionales por id de escenario (normalmente
     *                             Map.of(); sirve para pruebas o niveles de demostración)
     * @param jefesPorNivel        jefe final de cada nivel (1, 2 y 3), creado por Juego
     */
    public static List<Nivel> crearNiveles(BusEventos bus,
                                           Map<String, List<Enemigo>> enemigosPorEscenario,
                                           Map<Integer, Jefe> jefesPorNivel) {
        if (bus == null) {
            throw new IllegalArgumentException("FabricaNiveles necesita el bus de eventos");
        }
        Map<Integer, Jefe> jefes = jefesPorNivel == null ? Map.of() : jefesPorNivel;
        Map<String, List<Enemigo>> enemigos = poblarEnemigos(bus,
                enemigosPorEscenario == null ? Map.of() : enemigosPorEscenario, jefes);
        List<Nivel> niveles = new ArrayList<>();
        niveles.add(crearNivel1(bus, enemigos, jefes.get(1)));
        niveles.add(crearNivelVacio(2, "Facultad de Ingeniería Mecánica", bus, enemigos, jefes.get(2),
                "nivel2_patio", "Patio", "nivel2_pasillo", "Pasillo", "nivel2_biblioteca", "Biblioteca",
                "nivel2_laboratorio_ingenieria", "Laboratorio de ingeniería"));
        niveles.add(crearNivelVacio(3, "Edificio de Aulas y Relación con el Medio Externo / Facultad de Ciencias Administrativas",
                bus, enemigos, jefes.get(3),
                "nivel3_pasillo", "Pasillo", "nivel3_aula", "Aula", "nivel3_auditorio", "Auditorio",
                "nivel3_oficinas_administrativas", "Oficinas administrativas",
                "nivel3_oficina_direccion", "Oficina de dirección"));
        return niveles;
    }

    private static Nivel crearNivel1(BusEventos bus, Map<String, List<Enemigo>> enemigos, Jefe jefe) {
        Escenario patio = new Escenario("nivel1_patio", "Patio", ANCHO, ALTO, true, List.of(
                new Muro("muro_patio_banca_1", v(300, 300), 120, 24),
                new Muro("muro_patio_banca_2", v(300, 140), 120, 24),
                new NPC("npc_patio_guia", v(200, 220), 24, 32, "Estudiante guía",
                        List.of("[Provisional] Bienvenido a la Facultad de Ingeniería de Sistemas.")),
                new ObstaculoPeligroso("pinchos_patio", v(520, 60), 48, 24,
                        TipoObstaculo.PINCHOS.porcentajeDanio())),
                enemigos.get("nivel1_patio"));

        Escenario pasillo = new Escenario("nivel1_pasillo", "Pasillo", ANCHO, ALTO, true, List.of(
                new Muro("muro_pasillo_superior", v(0, 400), 800, 80),
                new Muro("muro_pasillo_inferior", v(0, 0), 800, 80),
                new Puerta("puerta_aula_n1", v(380, 376), 48, 24, false),
                new Barricada("barricada_laboratorio_n1", v(740, 200), 24, 80, bus),
                new ObjetoDesplazable("caja_pasillo", v(500, 200), 32, 32),
                new ObstaculoPeligroso("cable_pasillo", v(260, 100), 64, 16,
                        TipoObstaculo.CABLE_ELECTRICO_EXPUESTO.porcentajeDanio())),
                enemigos.get("nivel1_pasillo"));

        Escenario aula = new Escenario("nivel1_aula", "Aula", ANCHO, ALTO, true, List.of(
                new Muro("muro_aula_escritorio", v(360, 360), 160, 40),
                new Casillero("casillero_aula_n1", v(700, 360), 32, 48,
                        List.of("herramienta_laboratorio", "tonico_vitalidad")),
                new ObstaculoPeligroso("vidrios_aula", v(200, 120), 48, 32,
                        TipoObstaculo.VIDRIOS_ROTOS.porcentajeDanio())),
                enemigos.get("nivel1_aula"));

        Escenario laboratorio = new Escenario("nivel1_laboratorio_computacion", "Laboratorio de computación",
                ANCHO, ALTO, true, List.of(
                new Muro("muro_lab_mesa_1", v(200, 300), 160, 32),
                new Muro("muro_lab_mesa_2", v(440, 300), 160, 32),
                new ObstaculoPeligroso("derrame_lab", v(380, 120), 48, 48,
                        TipoObstaculo.DERRAME_QUIMICOS.porcentajeDanio())),
                enemigos.get("nivel1_laboratorio_computacion"));

        Escenario cafeteria = new Escenario("nivel1_cafeteria", "Cafetería", ANCHO, ALTO, true, List.of(
                new Muro("muro_cafeteria_barra", v(100, 380), 400, 40),
                new Casillero("casillero_cafeteria_n1", v(700, 60), 32, 48, List.of("esencia_mana")),
                new ObstaculoPeligroso("trampa_cafeteria", v(400, 200), 32, 32,
                        TipoObstaculo.TRAMPA.porcentajeDanio())),
                enemigos.get("nivel1_cafeteria"));

        conectar(patio, v(780, 240), pasillo, v(40, 240), "", bus);
        conectar(pasillo, v(20, 240), patio, v(740, 240), "", bus);
        conectar(pasillo, v(404, 390), aula, v(400, 40), "puerta_aula_n1", bus);
        conectar(aula, v(400, 20), pasillo, v(404, 340), "", bus);
        conectar(pasillo, v(780, 240), laboratorio, v(40, 240), "barricada_laboratorio_n1", bus);
        conectar(laboratorio, v(20, 240), pasillo, v(700, 240), "", bus);
        conectar(patio, v(400, 20), cafeteria, v(400, 440), "", bus);
        conectar(cafeteria, v(400, 460), patio, v(400, 60), "", bus);

        return new Nivel(1, "Facultad de Ingeniería de Sistemas", EstadoNivel.DESBLOQUEADO, INICIO_NIVEL,
                List.of(patio, pasillo, aula, laboratorio, cafeteria), jefe);
    }

    /** Niveles 2 y 3: escenarios del Anexo B.1 en fila, conectados entre sí, sin elementos aún. */
    private static Nivel crearNivelVacio(int numero, String nombre, BusEventos bus,
                                         Map<String, List<Enemigo>> enemigos, Jefe jefe,
                                         String... idsYNombres) {
        List<Escenario> escenarios = new ArrayList<>();
        for (int i = 0; i < idsYNombres.length; i += 2) {
            String id = idsYNombres[i];
            escenarios.add(new Escenario(id, idsYNombres[i + 1], ANCHO, ALTO, true, List.of(), enemigos.get(id)));
        }
        for (int i = 0; i + 1 < escenarios.size(); i++) {
            conectar(escenarios.get(i), v(780, 240), escenarios.get(i + 1), v(40, 240), "", bus);
            conectar(escenarios.get(i + 1), v(20, 240), escenarios.get(i), v(740, 240), "", bus);
        }
        return new Nivel(numero, nombre, EstadoNivel.BLOQUEADO, INICIO_NIVEL, escenarios, jefe);
    }

    /** Anexo D.1: qué enemigo común aparece en cada escenario, y dónde está cada jefe. */
    private static final Map<String, String> COMUNES_POR_ESCENARIO = Map.ofEntries(
            Map.entry("nivel1_patio", "estudiante_rival"),
            Map.entry("nivel1_pasillo", "estudiante_rival"),
            Map.entry("nivel1_aula", "ayudante_catedra"),
            Map.entry("nivel1_cafeteria", "ayudante_catedra"),
            Map.entry("nivel2_patio", "tecnico_taller"),
            Map.entry("nivel2_pasillo", "tecnico_taller"),
            Map.entry("nivel2_biblioteca", "profesor_estricto"),
            Map.entry("nivel3_pasillo", "guardia_campus"),
            Map.entry("nivel3_oficinas_administrativas", "guardia_campus"),
            Map.entry("nivel3_aula", "asistente_administrativo"),
            Map.entry("nivel3_auditorio", "asistente_administrativo"));
    private static final Map<Integer, String> ESCENARIO_DEL_JEFE = Map.of(
            1, "nivel1_laboratorio_computacion",
            2, "nivel2_laboratorio_ingenieria",
            3, "nivel3_oficina_direccion");
    /** PROVISIONAL: puntos de aparición libres de muros en todos los escenarios. */
    private static final List<Vector2> APARICIONES = List.of(new Vector2(600, 130), new Vector2(600, 350));

    private static Map<String, List<Enemigo>> poblarEnemigos(BusEventos bus, Map<String, List<Enemigo>> extra,
                                                             Map<Integer, Jefe> jefes) {
        Map<String, List<Enemigo>> resultado = new HashMap<>();
        COMUNES_POR_ESCENARIO.forEach((escenario, idEntidad) -> {
            List<Enemigo> lista = resultado.computeIfAbsent(escenario, k -> new ArrayList<>());
            for (Vector2 aparicion : APARICIONES) {
                lista.add(CatalogoEnemigos.crearEnemigo(idEntidad, new Vector2(aparicion), bus));
            }
        });
        jefes.forEach((nivel, jefe) -> {
            String escenario = ESCENARIO_DEL_JEFE.get(nivel);
            if (escenario != null && jefe != null) {
                resultado.computeIfAbsent(escenario, k -> new ArrayList<>()).add(jefe);
            }
        });
        extra.forEach((escenario, lista) -> resultado.computeIfAbsent(escenario, k -> new ArrayList<>()).addAll(lista));
        return resultado;
    }

    private static void conectar(Escenario origen, Vector2 posicion, Escenario destino, Vector2 llegada,
                                 String condicion, BusEventos bus) {
        origen.agregarPuntoConexion(new PuntoConexion(posicion, destino, llegada, condicion, bus));
    }

    private static Vector2 v(float x, float y) {
        return new Vector2(x, y);
    }
}
