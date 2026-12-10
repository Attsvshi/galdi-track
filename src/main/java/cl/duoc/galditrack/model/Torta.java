package cl.duoc.galditrack.model;

import java.time.LocalDate;
import java.util.List;

// extends : hereda los datos de Pedido (código, fecha, franja, estado, cliente)
// implements: cumple el contrato de la interfaz (tiene que tener getTemperaturaMaxima)
public class Torta extends Pedido implements RequiereCadenaDeFrio {

    // Nombre del tipo, se muestra en la tabla
    public static final String TIPO = "Torta";

    // Límites de pisos (public para usarlos también en el formulario)
    public static final int PISOS_MINIMO = 1;
    public static final int PISOS_MAXIMO = 5;

    // Lista cerrada de rellenos (iguales a las que acepta la base de datos)
    public static final List<String> RELLENOS =
            List.of("MANJAR", "CREMA_PASTELERA", "CHOCOLATE", "FRUTAS_FRESCAS");

    // Reglas del precio
    private static final int PRECIO_BASE = 20000;
    private static final int PRECIO_POR_PISO = 15000;
    private static final int RECARGO_FRUTAS_FRESCAS = 5000;

    // Temperatura máxima de conservación en grados
    private static final int TEMPERATURA_MAXIMA = 8;

    // Datos propios de la torta (los otros pedidos no los tienen)
    private int pisos;
    private String relleno;

    public Torta(String codigo, LocalDate fechaEntrega, String franja,
                 Cliente cliente, int pisos, String relleno) {
        // super manda los datos comunes a Pedido. "TOR" es el prefijo que debe tener el código
        super(codigo, "TOR", fechaEntrega, franja, cliente);
        // Se usan los setters para que también validen al crear el objeto
        setPisos(pisos);
        setRelleno(relleno);
    }

    public int getPisos() { return pisos; }

    public void setPisos(int pisos) {
        // Si está fuera del rango, lanza el error y no guarda el dato
        if (pisos < PISOS_MINIMO || pisos > PISOS_MAXIMO) {
            throw new IllegalArgumentException("Los pisos de la torta deben estar entre 1 y 5.");
        }
        this.pisos = pisos;
    }

    public String getRelleno() { return relleno; }

    public void setRelleno(String relleno) {
        // Solo acepta uno de los rellenos de la lista, cualquier otro texto da error
        if (!RELLENOS.contains(relleno)) {
            throw new IllegalArgumentException("El relleno debe ser uno de: " + RELLENOS);
        }
        this.relleno = relleno;
    }

    // @Override = este métodos ya existe en Pedido y aquí se escribe a la manera de la torta
    @Override
    public String getTipo() {
        return TIPO;
    }

    // Polimorfismo: Pedido pide calcularPrecio() y cada hija lo calcula distinto
    @Override
    public int calcularPrecio() {
        int precio = PRECIO_BASE + PRECIO_POR_PISO * pisos;
        // Las frutas frescas tienen recargo
        if ("FRUTAS_FRESCAS".equals(relleno)) {
            precio += RECARGO_FRUTAS_FRESCAS;
        }
        return precio;
    }

    @Override
    public int getTemperaturaMaxima() {
        return TEMPERATURA_MAXIMA;
    }
}