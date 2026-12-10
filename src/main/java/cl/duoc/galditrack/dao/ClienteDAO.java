package cl.duoc.galditrack.dao;

import cl.duoc.galditrack.model.Cliente;
import java.util.List;

public interface ClienteDAO
{
    /**
     * @return todos los clientes almacenados.
     */
    List<Cliente> obtenerTodos() throws PersistenciaException;

    /**
     * @return el cliente con ese RUT, o null si no existe.
     */
    Cliente buscarPorRut(String rut) throws PersistenciaException;

    /**
     * Guarda un cliente nuevo con todos sus datos.
     */
    void insertar(Cliente cliente) throws PersistenciaException;
}
