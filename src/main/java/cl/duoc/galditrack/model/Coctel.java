package cl.duoc.galditrack.model;

import java.time.LocalDate;

/**
 * Cóctel: hija de Pedido. Implementa la interfaz de cadena de frío.
 * <p>
 * Precio: cantidad de canapés por $1.200 (salado), $900 (dulce) o $1.050 (mixto).
 */
// extends : hereda los datos de Pedido (código, fecha, franja, estado, cliente)
// implements: cumple el contrato de la interfaz (tiene que tener getTemperaturaMaxima)
public class Coctel extends Pedido implements RequiereCadenaDeFrio {

    // Nombre del tipo, se muestra en la tabla
    public static final String TIPO = "Cóctel";

    // Límites de canapés (public para usarlos también en el formulario)
    public static final int CANAPES_MINIMO = 20;
    public static final int CANAPES_MAXIMO = 500;

    // Precio por canapé según el estilo
    private static final int PRECIO_SALADO = 1200;
    private static final int PRECIO_DULCE = 900;
    private static final int PRECIO_MIXTO = 1050;

    // Temperatura máxima de conservación en grados
    private static final int TEMPERATURA_MAXIMA = 5;

    // Datos propios del cóctel (los otros pedidos no los tienen)
    private int canapes;
    private String estilo;   // SALADO, DULCE o MIXTO

    public Coctel(String codigo, LocalDate fechaEntrega, String franja,
                  Cliente cliente, int canapes, String estilo) {
        // super manda los datos comunes a Pedido. "COC" es el prefijo que debe tener el código
        super(codigo, "COC", fechaEntrega, franja, cliente);
        // Se usan los setters para que también validen al crear el objeto
        setCanapes(canapes);
        setEstilo(estilo);
    }

    public int getCanapes() {
        return canapes;
    }

    public void setCanapes(int canapes) {
        // Si está fuera del rango, lanza el error y no guarda el dato
        if (canapes < CANAPES_MINIMO || canapes > CANAPES_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de canapés debe estar entre 20 y 500.");
        }
        this.canapes = canapes;
    }

    public String getEstilo() {
        return estilo;
    }

    public void setEstilo(String estilo) {
        // Solo acepta uno de los 3 estilos, cualquier otro texto da error
        if (!"SALADO".equals(estilo) && !"DULCE".equals(estilo) && !"MIXTO".equals(estilo)) {
            throw new IllegalArgumentException("El estilo debe ser SALADO, DULCE o MIXTO.");
        }
        this.estilo = estilo;
    }

    // @Override = este métodos ya existe en Pedido y aquí se escribe a la manera del cóctel
    @Override
    public String getTipo() {
        return TIPO;
    }

    // Polimorfismo: Pedido pide calcularPrecio() y cada hija lo calcula distinto
    @Override
    public int calcularPrecio() {
        int precioPorCanape;
        // Se elige el precio de cada canapé según el estilo
        if ("SALADO".equals(estilo)) {
            precioPorCanape = PRECIO_SALADO;
        } else if ("DULCE".equals(estilo)) {
            precioPorCanape = PRECIO_DULCE;
        } else {
            precioPorCanape = PRECIO_MIXTO;
        }
        // Precio total = cantidad de canapés por el precio de cada uno
        return canapes * precioPorCanape;
    }

    // Métodos que exige la interfaz RequiereCadenaDeFrio
    @Override
    public int getTemperaturaMaxima() {
        return TEMPERATURA_MAXIMA;
    }
}