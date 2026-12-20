package pixelacademy.personajes;

/**
 * Contrato segregado (ISP) para el módulo de combate: consulta de alcance y recarga.
 */
public interface Atacante {
    boolean estaEnAlcanceDeAtaque(float distancia);

    float calcularRecargaDeAtaque();
}
