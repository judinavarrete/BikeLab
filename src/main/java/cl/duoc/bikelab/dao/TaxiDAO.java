package cl.duoc.bikelab.dao;

import cl.duoc.bikelab.model.Taxi;
import java.util.List;

/**
 * Contrato de acceso a datos para la flota de taxis.
 */
public interface TaxiDAO {

    List<Taxi> listarTodos() throws PersistenciaException;

    Taxi buscarPorId(int id) throws PersistenciaException;

    void insertar(Taxi taxi) throws PersistenciaException;

    void actualizar(Taxi taxi) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
