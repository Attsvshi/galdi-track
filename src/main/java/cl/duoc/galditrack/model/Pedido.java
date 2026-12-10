package cl.duoc.galditrack.model;

import java.time.LocalDate;
import java.util.List;


public abstract class Pedido {

    // Listas cerradas (iguales a las que acepta la base de datos)
    public static final List<String> FRANJAS = List.of("MANANA", "TARDE");
    public static final List<String> ESTADOS =
            List.of("PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO");

    private final String codigo;      // final: no se puede modificar una vez registrado
    private LocalDate fechaEntrega;
    private String franja;
    private String estado = "PENDIENTE";   // todos pedido nace en Pendiente
    private Cliente cliente;

    /** El prefijo (TOR, COC o CBK) lo entrega cada hija para validar el código. */
    protected Pedido(String codigo, String prefijo, LocalDate fechaEntrega,
                     String franja, Cliente cliente) {
        if (codigo == null || !codigo.matches(prefijo + "-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato " + prefijo + "-0000 (ejemplo: " + prefijo + "-0001).");
        }
        this.codigo = codigo;
        setFechaEntrega(fechaEntrega);
        setFranja(franja);
        setCliente(cliente);
    }

    // El código solo tiene getter: no existe setCodigo, así no se puede cambiar
    public String getCodigo() { return codigo; }

    public LocalDate getFechaEntrega() { return fechaEntrega; }

    // Aquí solo se revisa que haya fecha. La regla "no anterior a hoy" está más abajo,
    // porque este setter también se usa al leer pedidos antiguos desde la base de datos.
    public void setFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("Debe indicar la fecha de entrega.");
        }
        this.fechaEntrega = fechaEntrega;
    }

    public static void validarFechaNoAnteriorAHoy(LocalDate fecha) {
        if (fecha != null && fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de entrega no puede ser anterior a hoy.");
        }
    }

    public String getFranja() { return franja; }

    public void setFranja(String franja) {
        if (!FRANJAS.contains(franja)) {
            throw new IllegalArgumentException("La franja debe ser una de: " + FRANJAS);
        }
        this.franja = franja;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser uno de: " + ESTADOS);
        }
        this.estado = estado;
    }

    /** Pasa al estado siguiente: Pendiente, En preparación, Listo, Entregado. */
    public void avanzarEstado() {
        int pos = ESTADOS.indexOf(estado);
        if (pos == ESTADOS.size() - 1) {
            throw new IllegalStateException("El pedido ya está en el último estado (ENTREGADO).");
        }
        estado = ESTADOS.get(pos + 1);
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar el pedido a un cliente.");
        }
        this.cliente = cliente;
    }

    /** Polimorfismo: cada tipo de pedido calcula su precio con su propia regla. */
    public abstract int calcularPrecio();

    /** Nombre del tipo de pedido, para mostrarlo en la tabla. */
    public abstract String getTipo();
}