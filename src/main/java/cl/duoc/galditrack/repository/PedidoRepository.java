package cl.duoc.galditrack.repository;

import cl.duoc.galditrack.dao.PersistenciaException;
import cl.duoc.galditrack.model.Cliente;
import cl.duoc.galditrack.model.Pedido;
import java.util.List;

/**
 * Operaciones que utiliza el controlador. Centraliza pedidos y clientes
 * y aplica las reglas del negocio antes de guardar.
 */
public interface PedidoRepository {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Cliente> obtenerClientes() throws PersistenciaException;

    Cliente buscarClientePorRut(String rut) throws PersistenciaException;

    void insertarCliente(Cliente cliente) throws PersistenciaException;
}