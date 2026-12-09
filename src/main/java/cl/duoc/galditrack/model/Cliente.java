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
