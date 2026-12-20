package pixelacademy.personajes;

/**
 * Representa un atributo vital con valor actual y máximo (SALUD o MANA).
 */
public class AtributoVital {
    private final TipoAtributo tipo;
    private int valorActual;
    private int valorMaximo;

    public AtributoVital(TipoAtributo tipo, int valorMaximo) {
        this.tipo = tipo;
        this.valorMaximo = Math.max(1, valorMaximo);
        this.valorActual = this.valorMaximo;
    }

    /**
     * Descuenta hasta {@code cantidad} del valor actual y devuelve lo efectivamente consumido.
     */
    public int consumir(int cantidad) {
        if (cantidad <= 0 || valorActual <= 0) {
            return 0;
        }
        int consumido = Math.min(valorActual, cantidad);
        valorActual -= consumido;
        return consumido;
    }

    /**
     * Recupera hasta {@code cantidad} sin superar {@code valorMaximo} y devuelve lo recuperado.
     */
    public int recuperar(int cantidad) {
        if (cantidad <= 0 || valorActual >= valorMaximo) {
            return 0;
        }
        int recuperado = Math.min(valorMaximo - valorActual, cantidad);
        valorActual += recuperado;
        return recuperado;
    }

    public void aumentarMaximo(int cantidad) {
        if (cantidad > 0) {
            valorMaximo += cantidad;
        }
    }

    public boolean verificarAgotado() {
        return valorActual <= 0;
    }

    public void restablecerAlMaximo() {
        valorActual = valorMaximo;
    }

    public TipoAtributo getTipo() {
        return tipo;
    }

    public int getValorActual() {
        return valorActual;
    }

    public int getValorMaximo() {
        return valorMaximo;
    }
}
