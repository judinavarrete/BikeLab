package cl.duoc.bikelab.dao;

import cl.duoc.bikelab.model.Viaje;
import java.util.List;

/**
 * Contrato de acceso a datos para la jerarquía de {@link Viaje}.
 */
public interface ViajeDAO {

    List<Viaje> listarTodos() throws PersistenciaException;

    void insertar(Viaje viaje) throws PersistenciaException;

    void actualizar(Viaje viaje) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}

