package cl.duoc.galditrack.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Pedido: clase abstracta, madre de Torta, Coctel y CoffeeBreak.
 * Guarda los datos comunes. Cada hija calcula su precio a su manera.
 */
public abstract class Pedido {

    // Listas cerradas (iguales a las que acepta la base de datos)
    public static final List<String> FRANJAS = List.of("MANANA", "TARDE");
    public static final List<String> ESTADOS =
            List.of("PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO");

    private final String codigo;      // final: no se puede modificar una vez registrado
    private LocalDate fechaEntrega;
    private String franja;
    private String estado = "PENDIENTE";   // todo pedido nace en Pendiente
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


