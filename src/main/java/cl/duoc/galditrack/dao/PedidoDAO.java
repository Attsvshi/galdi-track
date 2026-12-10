package cl.duoc.galditrack.dao;

import cl.duoc.galditrack.model.Pedido;
import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza el repositorio.
 */
public interface PedidoDAO {

    /**
     * @return todos los pedidos almacenados, cada uno como objeto de su tipo
     *         (Torta, Coctel o CoffeeBreak), con todos sus datos y su cliente.
     */
    List<Pedido> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un pedido nuevo con todos sus datos, incluidos los propios de su tipo.
     * El código lo trae el pedido y no se puede modificar.
     */
    void insertar(Pedido pedido) throws PersistenciaException;

    /**
     * Modifica todos los datos del pedido que tiene el mismo código,
     * incluidos los propios de su tipo.
     */
    void actualizar(Pedido pedido) throws PersistenciaException;

    /**
     * Elimina el pedido con el código indicado.
     */
    void eliminar(String codigo) throws PersistenciaException;
}