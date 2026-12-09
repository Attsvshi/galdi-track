package cl.duoc.galditrack.model;
import java.time.LocalDate;
import java.util.List;

public class Torta extends Pedido implements RequiereCadenaDeFrio {

    public static final List<String> RELLENOS =
            List.of("MANJAR", "CREMA_PASTELERA", "CHOCOLATE", "FRUTAS_FRESCAS");

    private int pisos;
    private String relleno;

    public Torta(String codigo, LocalDate fechaEntrega, String franja,
                 Cliente cliente, int pisos, String relleno) {
        super(codigo, "TOR", fechaEntrega, franja, cliente);
        setPisos(pisos);
        setRelleno(relleno);
    }

    public int getPisos() { return pisos; }

    public void setPisos(int pisos) {
        if (pisos < 1 || pisos > 5) {
            throw new IllegalArgumentException("Los pisos de la torta deben estar entre 1 y 5.");
        }
        this.pisos = pisos;
    }

    public String getRelleno() { return relleno; }

    public void setRelleno(String relleno) {
        if (!RELLENOS.contains(relleno)) {
            throw new IllegalArgumentException("El relleno debe ser uno de: " + RELLENOS);
        }
        this.relleno = relleno;
    }

    /** $20.000 + $15.000 por piso, más $5.000 si el relleno es frutas frescas. */
    @Override
    public int calcularPrecio() {
        int precio = 20000 + 15000 * pisos;
        if ("FRUTAS_FRESCAS".equals(relleno)) {
            precio += 5000;
        }
        return precio;
    }

    @Override
    public String getTipo() { return "Torta"; }

    /** Las tortas se conservan a 8 °C como máximo. */
    @Override
    public int getTemperaturaMaxima() { return 8; }
}
