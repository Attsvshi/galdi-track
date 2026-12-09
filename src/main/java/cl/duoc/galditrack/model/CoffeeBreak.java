package cl.duoc.galditrack.model;

import java.time.LocalDate;

/**
 * Coffee break: hija de Pedido. No implementa la interfaz de cadena de frío.
 * Precio: cantidad de personas por $4.500 (básico), $6.500 (ejecutivo) o $9.000 (premium),
 * más $30.000 de montaje si supera las 100 personas.
 */
// "extends" = hereda los datos de Pedido (código, fecha, franja, estado, cliente)
public class CoffeeBreak extends Pedido {

    // Nombre del tipo, se muestra en la tabla
    public static final String TIPO = "Coffee break";

    // Límites de personas (public para usarlos también en el formulario)
    public static final int PERSONAS_MINIMO = 10;
    public static final int PERSONAS_MAXIMO = 200;

    // Precio por persona según el nivel de servicio
    private static final int PRECIO_BASICO = 4500;
    private static final int PRECIO_EJECUTIVO = 6500;
    private static final int PRECIO_PREMIUM = 9000;

    // Montaje: se cobra solo si hay más de 100 personas
    private static final int PERSONAS_PARA_MONTAJE = 100;
    private static final int COSTO_MONTAJE = 30000;

    // Datos propios del coffee break (los otros pedidos no los tienen)
    private int personas;
    private String nivelServicio;   // BASICO, EJECUTIVO o PREMIUM

    public CoffeeBreak(String codigo, LocalDate fechaEntrega, String franja,
                       Cliente cliente, int personas, String nivelServicio) {
        // super manda los datos comunes a Pedido. "CBK" es el prefijo que debe tener el código
        super(codigo, "CBK", fechaEntrega, franja, cliente);
        // Se usan los setters para que también validen al crear el objeto
        setPersonas(personas);
        setNivelServicio(nivelServicio);
    }

    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        // Si está fuera del rango, lanza el error y no guarda el dato
        if (personas < PERSONAS_MINIMO || personas > PERSONAS_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 10 y 200.");
        }
        this.personas = personas;
    }

    public String getNivelServicio() {
        return nivelServicio;
    }

    public void setNivelServicio(String nivelServicio) {
        // Solo acepta uno de los 3 niveles, cualquier otro texto da error
        if (!"BASICO".equals(nivelServicio) && !"EJECUTIVO".equals(nivelServicio)
                && !"PREMIUM".equals(nivelServicio)) {
            throw new IllegalArgumentException("El nivel de servicio debe ser BASICO, EJECUTIVO o PREMIUM.");
        }
        this.nivelServicio = nivelServicio;
    }

    // @Override = este método ya existe en Pedido y aquí se escribe a la manera del coffee break
    @Override
    public String getTipo() {
        return TIPO;
    }

    // Polimorfismo: Pedido pide calcularPrecio() y cada hija lo calcula distinto
    @Override
    public int calcularPrecio() {
        int precioPorPersona;
        // Se elige el precio de cada persona según el nivel de servicio
        if ("BASICO".equals(nivelServicio)) {
            precioPorPersona = PRECIO_BASICO;
        } else if ("EJECUTIVO".equals(nivelServicio)) {
            precioPorPersona = PRECIO_EJECUTIVO;
        } else {
            precioPorPersona = PRECIO_PREMIUM;
        }
        int precio = personas * precioPorPersona;
        // Si hay más de 100 personas, se suma el montaje
        if (personas > PERSONAS_PARA_MONTAJE) {
            precio += COSTO_MONTAJE;
        }
        return precio;
    }
}