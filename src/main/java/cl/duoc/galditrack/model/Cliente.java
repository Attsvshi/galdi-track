package cl.duoc.galditrack.model;

public class Cliente {
    package cl.duoc.galditrack.model;

    /** Cliente de la pastelería. Un cliente puede tener varios pedidos. */
    public class Cliente {

        private String rut;
        private String nombreCompleto;
        private String telefono;
        private String tipoCliente;   // PARTICULAR o EMPRESA

        public Cliente(String rut, String nombreCompleto, String telefono, String tipoCliente) {
            setRut(rut);
            setNombreCompleto(nombreCompleto);
            setTelefono(telefono);
            setTipoCliente(tipoCliente);
        }

        public String getRut() { return rut; }

        public void setRut(String rut) {
            if (rut == null || !rut.matches("\\d{7,8}-[\\dkK]")) {
                throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9.");
            }
            this.rut = rut;
        }

        public String getNombreCompleto() { return nombreCompleto; }

        public void setNombreCompleto(String nombreCompleto) {
            if (nombreCompleto == null || nombreCompleto.isBlank()) {
                throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
            }
            this.nombreCompleto = nombreCompleto.trim();
        }
}
    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getTipoCliente() { return tipoCliente; }

    public void setTipoCliente(String tipoCliente) {
        if (!"PARTICULAR".equals(tipoCliente) && !"EMPRESA".equals(tipoCliente)) {
            throw new IllegalArgumentException("El tipo de cliente debe ser PARTICULAR o EMPRESA.");
        }
        this.tipoCliente = tipoCliente;
    }
}