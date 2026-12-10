package cl.duoc.galditrack.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {

    // Lista cerrada de tipos de cliente (iguales a las que acepta la base de datos)
    public static final List<String> TIPOS = List.of("PARTICULAR", "EMPRESA");

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String tipoCliente;   // PARTICULAR o EMPRESA

    // Pedidos del cliente (relación 1 a N: un cliente puede tener varios pedidos)
    private List<Pedido> pedidos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono, String tipoCliente) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setTipoCliente(tipoCliente);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.matches("\\d{7,8}-[\\dkK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9.");
        }
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        // Solo acepta uno de los tipos de la lista, cualquier otro texto da error
        if (!TIPOS.contains(tipoCliente)) {
            throw new IllegalArgumentException("El tipo de cliente debe ser uno de: " + TIPOS);
        }
        this.tipoCliente = tipoCliente;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void agregarPedido(Pedido pedido) {
        // No acepta un pedido vacío
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        pedidos.add(pedido);
    }
}
