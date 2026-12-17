package cl.duoc.bikelab.dao;

import cl.duoc.bikelab.conexion.ConexionBD;
import cl.duoc.bikelab.model.Taxi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL de {@link TaxiDAO} mediante sentencias parametrizadas.
 */
public class TaxiDAOMySQL implements TaxiDAO {

    private static final String SQL_LISTAR =
            "SELECT id_taxi, patente, modelo, capacidad_pasajeros, nombre_conductor FROM taxi ORDER BY patente ASC";
    private static final String SQL_BUSCAR_ID =
            "SELECT id_taxi, patente, modelo, capacidad_pasajeros, nombre_conductor FROM taxi WHERE id_taxi = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO taxi (patente, modelo, capacidad_pasajeros, nombre_conductor) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE taxi SET patente = ?, modelo = ?, capacidad_pasajeros = ?, nombre_conductor = ? WHERE id_taxi = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM taxi WHERE id_taxi = ?";

    @Override
    public List<Taxi> listarTodos() throws PersistenciaException {
        List<Taxi> taxis = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                taxis.add(mapearTaxi(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al listar taxis: " + ex.getMessage(), ex);
        }
        return taxis;
    }

    @Override
    public Taxi buscarPorId(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTaxi(rs);
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al buscar taxi por ID: " + ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public void insertar(Taxi taxi) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, taxi.getPatente().trim().toUpperCase());
            ps.setString(2, taxi.getModelo().trim());
            ps.setInt(3, taxi.getCapacidadPasajeros());
            ps.setString(4, taxi.getNombreConductor().trim());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo registrar el taxi (0 filas afectadas).");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    taxi.setId(keys.getInt(1));
                } else {
                    throw new PersistenciaException("No se obtuvo el ID generado del taxi.");
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al registrar taxi (verifique que la patente no esté repetida): "
                    + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Taxi taxi) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, taxi.getPatente().trim().toUpperCase());
            ps.setString(2, taxi.getModelo().trim());
            ps.setInt(3, taxi.getCapacidadPasajeros());
            ps.setString(4, taxi.getNombreConductor().trim());
            ps.setInt(5, taxi.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el taxi a actualizar (ID: " + taxi.getId() + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar taxi: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el taxi a eliminar (ID: " + id + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se puede eliminar el taxi porque tiene servicios asignados.", ex);
        }
    }

    private Taxi mapearTaxi(ResultSet rs) throws SQLException {
        return new Taxi(
                rs.getInt("id_taxi"),
                rs.getString("patente"),
                rs.getString("modelo"),
                rs.getInt("capacidad_pasajeros"),
                rs.getString("nombre_conductor")
        );
    }
}
