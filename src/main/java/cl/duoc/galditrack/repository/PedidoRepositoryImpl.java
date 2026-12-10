package cl.duoc.galditrack.repository;

import cl.duoc.galditrack.dao.ClienteDAO;
import cl.duoc.galditrack.dao.ClienteDAOImpl;
import cl.duoc.galditrack.dao.PedidoDAO;
import cl.duoc.galditrack.dao.PedidoDAOImpl;
import cl.duoc.galditrack.dao.PersistenciaException;
import cl.duoc.galditrack.model.Cliente;
import cl.duoc.galditrack.model.Coctel;
import cl.duoc.galditrack.model.CoffeeBreak;
import cl.duoc.galditrack.model.Pedido;
import cl.duoc.galditrack.model.Torta;

import java.time.LocalDate;
import java.util.List;

/**
 * Centraliza las operaciones de pedidos y clientes.
 * Usa los DAO para hablar con la base de datos y aplica las reglas del negocio.
 */
public class PedidoRepositoryImpl implements PedidoRepository {

    private static final int MAX_PEDIDOS_POR_CLIENTE = 4;

    private static final int MAX_TORTAS = 6;
    private static final int MAX_COCTELES = 4;
    private static final int MAX_COFFEE_BREAKS = 3;

    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        return pedidoDAO.obtenerTodos();
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        if (pedido == null) {
            throw new PersistenciaException("El pedido no puede ser nulo.");
        }

        List<Pedido> existentes = pedidoDAO.obtenerTodos();

        for (Pedido existente : existentes) {
            if (existente.getCodigo().equalsIgnoreCase(pedido.getCodigo())) {
                throw new PersistenciaException(
                        "Ya existe un pedido con el código " + pedido.getCodigo() + ".");
            }
        }

        validarFecha(pedido.getFechaEntrega());

        int pedidosDelCliente = 0;
        for (Pedido existente : existentes) {
            if (existente.getCliente().getRut().equals(pedido.getCliente().getRut())) {
                pedidosDelCliente++;
            }
        }
        if (pedidosDelCliente >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new PersistenciaException("El cliente ya tiene " + MAX_PEDIDOS_POR_CLIENTE
                    + " pedidos, que es el máximo permitido.");
        }

        int pedidosDelTipo = 0;
        for (Pedido existente : existentes) {
            if (existente.getTipo().equals(pedido.getTipo())
                    && !"ENTREGADO".equals(existente.getEstado())) {
                pedidosDelTipo++;
            }
        }
        int maximo = maximoDelTipo(pedido);
        if (pedidosDelTipo >= maximo) {
            throw new PersistenciaException("Ya hay " + maximo + " pedidos de tipo "
                    + pedido.getTipo() + " sin entregar, que es el máximo permitido.");
        }

        if (clienteDAO.buscarPorRut(pedido.getCliente().getRut()) == null) {
            clienteDAO.insertar(pedido.getCliente());
        }
        pedidoDAO.insertar(pedido);
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        if (pedido == null) {
            throw new PersistenciaException("El pedido no puede ser nulo.");
        }

        for (Pedido existente : pedidoDAO.obtenerTodos()) {
            if (existente.getCodigo().equalsIgnoreCase(pedido.getCodigo())
                    && !existente.getFechaEntrega().equals(pedido.getFechaEntrega())) {
                validarFecha(pedido.getFechaEntrega());
            }
        }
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
        if (cliente == null) {
            throw new PersistenciaException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new PersistenciaException(
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    private void validarFecha(LocalDate fecha) throws PersistenciaException {
        try {
            Pedido.validarFechaNoAnteriorAHoy(fecha);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(e.getMessage(), e);
        }
    }

    private int maximoDelTipo(Pedido pedido) {
        if (pedido instanceof Torta) {
            return MAX_TORTAS;
        } else if (pedido instanceof Coctel) {
            return MAX_COCTELES;
        }
        return MAX_COFFEE_BREAKS;
    }
}