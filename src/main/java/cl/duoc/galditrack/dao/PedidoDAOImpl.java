package cl.duoc.galditrack.dao;

import cl.duoc.galditrack.conexion.ConexionBD;
import cl.duoc.galditrack.model.Cliente;
import cl.duoc.galditrack.model.Coctel;
import cl.duoc.galditrack.model.CoffeeBreak;
import cl.duoc.galditrack.model.Pedido;
import cl.duoc.galditrack.model.Torta;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Implementación concreta del DAO para la entidad Pedido.
 * Los pedidos se guardan en la tabla 'pedido' y los datos propios de cada tipo
 * en 'pedido_torta', 'pedido_coctel' o 'pedido_coffee_break'.
 */
public class PedidoDAOImpl implements PedidoDAO
{
    // Constantes del discriminador de tipo (columna id_tipo de la tabla pedido)
    private static final int TIPO_TORTA = 1;
    private static final int TIPO_COCTEL = 2;
    private static final int TIPO_COFFEE_BREAK = 3;

    /*
     * Recupera todos los pedidos con un solo SELECT. Los LEFT JOIN traen las
     * columnas del tipo que corresponda; las otras vienen en NULL.
     */
    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {

        String sql = """
                SELECT p.codigo, p.id_tipo, p.fecha_entrega, p.franja, p.estado,
                      c.rut, c.nombre_completo, c.telefono, c.tipo_cliente,
                      t.pisos, t.relleno,
                      co.canapes, co.estilo,
                      cb.personas, cb.nivel_servicio
                FROM pedido p
                JOIN cliente c ON c.rut = p.rut_cliente
                LEFT JOIN pedido_torta t ON t.codigo_pedido = p.codigo
                LEFT JOIN pedido_coctel co ON co.codigo_pedido = p.codigo
                LEFT JOIN pedido_coffee_break cb ON cb.codigo_pedido = p.codigo
                ORDER BY p.codigo
                """;

        List<Pedido> lista = new ArrayList<>();

        // Un solo objeto Cliente por RUT: así sus pedidos quedan en la misma lista (relación 1 a N)
        Map<String, Cliente> clientes = new HashMap<>();

        // try-with-resources: cierra Connection, PreparedStatement y ResultSet solos
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirPedido(rs, clientes));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de pedidos.", e);
        } catch (IllegalArgumentException e) {
            // Un dato guardado no pasa las validaciones del modelo
            throw new PersistenciaException("Hay un pedido guardado con datos no válidos: " + e.getMessage(), e);
        }
    }

    /*
     * Guarda el pedido en dos tablas dentro de una transacción:
     * primero 'pedido' y luego la tabla de su tipo.
     */
    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {

        String sqlPedido = """
                INSERT INTO pedido (codigo, id_tipo, fecha_entrega, franja, estado, rut_cliente)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            // Se desactiva el auto-commit para que ambos INSERT sean una sola operación
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                ps.setString(1, pedido.getCodigo());
                ps.setInt(2, idTipoDe(pedido));
                ps.setDate(3, Date.valueOf(pedido.getFechaEntrega()));
                ps.setString(4, pedido.getFranja());
                ps.setString(5, pedido.getEstado());
                ps.setString(6, pedido.getCliente().getRut());
                ps.executeUpdate();

                // Segundo INSERT: los datos propios del tipo
                insertarDatosDelTipo(conn, pedido);

                conn.commit();
            } catch (SQLException e) {
                // Si algo falla, se deshace todos antes de avisar
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el pedido.", e);
        }
    }

    /*
     * Modifica el pedido que tiene el mismo código. El código, el tipo
     * y el cliente no se cambian.
     */
    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {

        String sqlPedido = """
                UPDATE pedido
                SET fecha_entrega = ?, franja = ?, estado = ?
                WHERE codigo = ?
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                ps.setDate(1, Date.valueOf(pedido.getFechaEntrega()));
                ps.setString(2, pedido.getFranja());
                ps.setString(3, pedido.getEstado());
                ps.setString(4, pedido.getCodigo());
                ps.executeUpdate();

                actualizarDatosDelTipo(conn, pedido);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el pedido.", e);
        }
    }

    /*
     * Elimina el pedido. El ON DELETE CASCADE de la base borra
     * también la fila de su tabla de tipo.
     */
    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String sql = "DELETE FROM pedido WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el pedido.", e);
        }
    }

    //Métodos privados de apoyo

    /*
     * Reconstruye el objeto de la subclase correcta según id_tipo (polimorfismo).
     * Si el cliente ya fue creado para otro pedido, se reutiliza el mismo objeto.
     */
    private Pedido construirPedido(ResultSet rs, Map<String, Cliente> clientes) throws SQLException {

        String rut = rs.getString("rut");
        Cliente cliente = clientes.get(rut);
        if (cliente == null) {
            cliente = new Cliente(
                    rut,
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("tipo_cliente")
            );
            clientes.put(rut, cliente);
        }

        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_entrega").toLocalDate();
        String franja = rs.getString("franja");

        Pedido pedido;
        int idTipo = rs.getInt("id_tipo");

        if (idTipo == TIPO_TORTA) {
            pedido = new Torta(codigo, fecha, franja, cliente,
                    rs.getInt("pisos"), rs.getString("relleno"));
        } else if (idTipo == TIPO_COCTEL) {
            pedido = new Coctel(codigo, fecha, franja, cliente,
                    rs.getInt("canapes"), rs.getString("estilo"));
        } else {
            pedido = new CoffeeBreak(codigo, fecha, franja, cliente,
                    rs.getInt("personas"), rs.getString("nivel_servicio"));
        }

        // El pedido nace en PENDIENTE, así que se le pone el estado guardado
        pedido.setEstado(rs.getString("estado"));

        // Relación 1 a N: el pedido se agrega a la lista de su cliente
        cliente.agregarPedido(pedido);

        return pedido;
    }

    // Devuelve el id_tipo según la subclase del pedido
    private int idTipoDe(Pedido pedido) {
        if (pedido instanceof Torta) {
            return TIPO_TORTA;
        } else if (pedido instanceof Coctel) {
            return TIPO_COCTEL;
        }
        return TIPO_COFFEE_BREAK;
    }

    // Segundo INSERT de la transacción: usa la misma conexión
    private void insertarDatosDelTipo(Connection conn, Pedido pedido) throws SQLException {

        if (pedido instanceof Torta torta) {
            String sql = "INSERT INTO pedido_torta (codigo_pedido, pisos, relleno) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, torta.getCodigo());
                ps.setInt(2, torta.getPisos());
                ps.setString(3, torta.getRelleno());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Coctel coctel) {
            String sql = "INSERT INTO pedido_coctel (codigo_pedido, canapes, estilo) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, coctel.getCodigo());
                ps.setInt(2, coctel.getCanapes());
                ps.setString(3, coctel.getEstilo());
                ps.executeUpdate();
            }
        } else if (pedido instanceof CoffeeBreak coffee) {
            String sql = "INSERT INTO pedido_coffee_break (codigo_pedido, personas, nivel_servicio) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, coffee.getCodigo());
                ps.setInt(2, coffee.getPersonas());
                ps.setString(3, coffee.getNivelServicio());
                ps.executeUpdate();
            }
        }
    }

    // Segundo UPDATE de la transacción: usa la misma conexión
    private void actualizarDatosDelTipo(Connection conn, Pedido pedido) throws SQLException {

        if (pedido instanceof Torta torta) {
            String sql = "UPDATE pedido_torta SET pisos = ?, relleno = ? WHERE codigo_pedido = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, torta.getPisos());
                ps.setString(2, torta.getRelleno());
                ps.setString(3, torta.getCodigo());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Coctel coctel) {
            String sql = "UPDATE pedido_coctel SET canapes = ?, estilo = ? WHERE codigo_pedido = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, coctel.getCanapes());
                ps.setString(2, coctel.getEstilo());
                ps.setString(3, coctel.getCodigo());
                ps.executeUpdate();
            }
        } else if (pedido instanceof CoffeeBreak coffee) {
            String sql = "UPDATE pedido_coffee_break SET personas = ?, nivel_servicio = ? WHERE codigo_pedido = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, coffee.getPersonas());
                ps.setString(2, coffee.getNivelServicio());
                ps.setString(3, coffee.getCodigo());
                ps.executeUpdate();
            }
        }
    }
}