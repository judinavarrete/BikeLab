package cl.duoc.bikelab.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los parámetros de conexión a MySQL y gestiona la apertura y cierre de conexiones.
 */
public final class ConexionBD {

    private static volatile Configuracion configuracion = new Configuracion(
            obtenerConfiguracion("MYSQL_HOST", "localhost"),
            obtenerConfiguracion("MYSQL_PORT", "3306"),
            obtenerConfiguracion("MYSQL_DATABASE", "bikelab"),
            obtenerConfiguracion("MYSQL_USER", "root"),
            obtenerConfiguracion("MYSQL_PASSWORD", "")
    );

    private static String obtenerConfiguracion(String variable, String valorPredeterminado) {
        String valor = System.getenv(variable);
        return valor == null || valor.isBlank() ? valorPredeterminado : valor;
    }

    public static Configuracion obtenerConfiguracion() {
        return configuracion;
    }

    public static void configurar(String host, String puerto, String baseDatos, String usuario, String password) {
        if (host == null || host.isBlank()
                || puerto == null || puerto.isBlank()
                || baseDatos == null || baseDatos.isBlank()
                || usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("Host, puerto, base de datos y usuario son obligatorios.");
        }
        configuracion = new Configuracion(host.trim(), puerto.trim(), baseDatos.trim(), usuario.trim(),
                password == null ? "" : password);
    }

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        Configuracion actual = configuracion;
        String url = "jdbc:mysql://" + actual.host() + ":" + actual.puerto() + "/" + actual.baseDatos()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
        return DriverManager.getConnection(url, actual.usuario(), actual.password());
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException ex) {
                System.err.println("Error al cerrar la conexión JDBC: " + ex.getMessage());
            }
        }
    }

    public record Configuracion(String host, String puerto, String baseDatos, String usuario, String password) {
    }
}
