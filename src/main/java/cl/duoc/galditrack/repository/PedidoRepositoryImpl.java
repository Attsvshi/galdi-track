package cl.duoc.galditrack.repository;

import cl.duoc.galditrack.dao.ClienteDAO;
import cl.duoc.galditrack.dao.ClienteDAOImpl;
import cl.duoc.galditrack.dao.PedidoDAO;
import cl.duoc.galditrack.dao.PedidoDAOImpl;
import cl.duoc.galditrack.dao.PersistenciaException;
import cl.duoc.galditrack.model.Cliente;
import cl.duoc.galditrack.model.Pedido;

import java.util.List;

/**
 * Centraliza las operaciones de pedidos y clientes.
 * Usa los DAO para hablar con la base de datos y revisa que no se repitan códigos ni RUT.
 */
public class PedidoRepositoryImpl implements PedidoRepository {

    // El Repository es el único que conoce los DAO; los controladores no
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        return pedidoDAO.obtenerTodos();
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        // El código es único: no se puede registrar dos veces
        for (Pedido existente : pedidoDAO.obtenerTodos()) {
            if (existente.getCodigo().equalsIgnoreCase(pedido.getCodigo())) {
                throw new PersistenciaException(
                        "Ya existe un pedido con el código " + pedido.getCodigo() + ".");
            }
        }
        pedidoDAO.insertar(pedido);
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        pedidoDAO.actualizar(pedido);
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        pedidoDAO.eliminar(codigo);
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    @Override
    public Cliente buscarClientePorRut(String rut) throws PersistenciaException {
        return clienteDAO.buscarPorRut(rut);
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        // El RUT es único: no se puede registrar dos veces
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new PersistenciaException(
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }
}