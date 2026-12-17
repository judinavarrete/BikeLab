package cl.duoc.bikelab.dao;

import cl.duoc.bikelab.conexion.ConexionBD;
import cl.duoc.bikelab.model.Taxi;
import cl.duoc.bikelab.model.Viaje;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL de {@link ViajeDAO} para los servicios de taxi.
 */
public class ViajeDAOMySQL implements ViajeDAO {

    private static final String SQL_LISTAR =
            "SELECT v.id_viaje, v.origen, v.destino, v.fecha_servicio, v.distancia_km, "
                    + "v.tarifa_por_km, v.cantidad_pasajeros, "
                    + "t.id_taxi, t.patente, t.modelo, t.capacidad_pasajeros, t.nombre_conductor "
                    + "FROM viaje v INNER JOIN taxi t ON v.id_taxi = t.id_taxi "
                    + "ORDER BY v.fecha_servicio DESC, v.id_viaje DESC";
    private static final String SQL_INSERTAR =
            "INSERT INTO viaje (id_taxi, origen, destino, fecha_servicio, distancia_km, tarifa_por_km, cantidad_pasajeros) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE viaje SET id_taxi = ?, origen = ?, destino = ?, fecha_servicio = ?, "
                    + "distancia_km = ?, tarifa_por_km = ?, cantidad_pasajeros = ? WHERE id_viaje = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM viaje WHERE id_viaje = ?";

    @Override
    public List<Viaje> listarTodos() throws PersistenciaException {
        List<Viaje> viajes = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                viajes.add(mapearViaje(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al listar servicios de taxi: " + ex.getMessage(), ex);
        }
        return viajes;
    }

    @Override
    public void insertar(Viaje viaje) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, viaje);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo registrar el servicio de taxi.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    viaje.setId(keys.getInt(1));
                } else {
                    throw new PersistenciaException("No se obtuvo el ID generado del servicio.");
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al guardar el servicio de taxi: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Viaje viaje) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, viaje);
            ps.setInt(8, viaje.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el servicio a actualizar (ID: " + viaje.getId() + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar el servicio: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el servicio a eliminar (ID: " + id + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar el servicio: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Viaje viaje) throws SQLException {
        ps.setInt(1, viaje.getTaxi().getId());
        ps.setString(2, viaje.getOrigen().trim());
        ps.setString(3, viaje.getDestino().trim());
        ps.setDate(4, Date.valueOf(viaje.getFechaServicio()));
        ps.setDouble(5, viaje.getDistanciaKm());
        ps.setDouble(6, viaje.getTarifaPorKm());
        ps.setInt(7, viaje.getCantidadPasajeros());
    }

    private Viaje mapearViaje(ResultSet rs) throws SQLException {
        Taxi taxi = new Taxi(
                rs.getInt("id_taxi"),
                rs.getString("patente"),
                rs.getString("modelo"),
                rs.getInt("capacidad_pasajeros"),
                rs.getString("nombre_conductor")
        );
        LocalDate fecha = rs.getDate("fecha_servicio").toLocalDate();
        return new Viaje(
                rs.getInt("id_viaje"),
                taxi,
                rs.getString("origen"),
                rs.getString("destino"),
                fecha,
                rs.getDouble("distancia_km"),
                rs.getDouble("tarifa_por_km"),
                rs.getInt("cantidad_pasajeros")
        );
    }
}
