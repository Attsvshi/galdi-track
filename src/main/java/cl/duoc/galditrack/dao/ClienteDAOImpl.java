package cl.duoc.galditrack.dao;

import cl.duoc.galditrack.conexion.ConexionBD;
import cl.duoc.galditrack.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO
{
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono, tipo_cliente
                FROM cliente
                ORDER BY nombre_completo
                """;

        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirCliente(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes.", e);
        } catch (IllegalArgumentException e) {
            // Un dato guardado no pasa las validaciones del modelo
            throw new PersistenciaException("Hay un cliente guardado con datos no válidos: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono, tipo_cliente
                FROM cliente
                WHERE rut = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirCliente(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el cliente.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un cliente guardado con datos no válidos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = """
                INSERT INTO cliente (rut, nombre_completo, telefono, tipo_cliente)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getTipoCliente());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el cliente.", e);
        }
    }

    // Arma un Cliente con la fila actual del ResultSet
    private Cliente construirCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("tipo_cliente"));
    }
}
