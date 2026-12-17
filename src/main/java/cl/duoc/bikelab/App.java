package cl.duoc.bikelab;

import cl.duoc.bikelab.controller.MainController;
import cl.duoc.bikelab.dao.TaxiDAO;
import cl.duoc.bikelab.dao.TaxiDAOMySQL;
import cl.duoc.bikelab.dao.ViajeDAO;
import cl.duoc.bikelab.dao.ViajeDAOMySQL;
import cl.duoc.bikelab.conexion.ConexionBD;
import cl.duoc.bikelab.repository.BikeLabRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Punto de entrada JavaFX de la aplicación BikeLab.
 * Inyecta los DAO concretos en el repositorio y vincula el controlador principal.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        if (!conectarABaseDeDatos()) {
            return;
        }

        ViajeDAO viajeDAO = new ViajeDAOMySQL();
        TaxiDAO taxiDAO = new TaxiDAOMySQL();
        BikeLabRepository repository = new BikeLabRepository(viajeDAO, taxiDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/bikelab/view/main-view.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.inicializarConRepositorio(repository);

        Scene scene = new Scene(root, 1060, 620);
        primaryStage.setTitle("BikeLab - Empresa de Taxis");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(920);
        primaryStage.setMinHeight(560);
        primaryStage.show();
    }

    private boolean conectarABaseDeDatos() {
        SQLException ultimoError;
        try (var ignored = ConexionBD.obtenerConexion()) {
            return true;
        } catch (SQLException ex) {
            ultimoError = ex;
        }

        while (true) {
            Optional<ConexionBD.Configuracion> configuracion = solicitarConfiguracion(ultimoError);
            if (configuracion.isEmpty()) {
                mostrarError("Conexión a MySQL cancelada",
                        "No se pudo conectar a MySQL. Verifica las credenciales y que el servicio esté iniciado.");
                return false;
            }

            ConexionBD.Configuracion datos = configuracion.get();
            try {
                ConexionBD.configurar(datos.host(), datos.puerto(), datos.baseDatos(), datos.usuario(),
                        datos.password());
            } catch (IllegalArgumentException ex) {
                mostrarError("Configuración incompleta", ex.getMessage());
                continue;
            }
            try (var ignored = ConexionBD.obtenerConexion()) {
                return true;
            } catch (SQLException ex) {
                ultimoError = ex;
                mostrarError("No se pudo conectar a MySQL", describirError(ex));
            }
        }
    }

    private Optional<ConexionBD.Configuracion> solicitarConfiguracion(SQLException error) {
        ConexionBD.Configuracion actual = ConexionBD.obtenerConfiguracion();
        Dialog<ConexionBD.Configuracion> dialog = new Dialog<>();
        dialog.setTitle("Conexión a MySQL");
        dialog.setHeaderText("Ingresa las credenciales de MySQL.\n" + describirError(error));

        TextField host = new TextField(actual.host());
        TextField puerto = new TextField(actual.puerto());
        TextField baseDatos = new TextField(actual.baseDatos());
        TextField usuario = new TextField(actual.usuario());
        PasswordField password = new PasswordField();
        password.setPromptText("Contraseña de MySQL");

        GridPane campos = new GridPane();
        campos.setHgap(10);
        campos.setVgap(8);
        campos.setPadding(new Insets(10));
        campos.addRow(0, new Label("Host:"), host);
        campos.addRow(1, new Label("Puerto:"), puerto);
        campos.addRow(2, new Label("Base de datos:"), baseDatos);
        campos.addRow(3, new Label("Usuario:"), usuario);
        campos.addRow(4, new Label("Contraseña:"), password);

        dialog.getDialogPane().setContent(campos);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) {
                return null;
            }
            return new ConexionBD.Configuracion(host.getText(), puerto.getText(), baseDatos.getText(),
                    usuario.getText(), password.getText());
        });
        return dialog.showAndWait();
    }

    private String describirError(SQLException error) {
        String mensaje = error.getMessage();
        if ("28000".equals(error.getSQLState())) {
            return "Usuario o contraseña incorrectos. Ingresa las credenciales válidas de MySQL.";
        }
        if (mensaje != null && mensaje.contains("Unknown database")) {
            return "No existe la base de datos indicada. Comprueba el nombre y crea el esquema si es necesario.";
        }
        return mensaje == null ? "Revisa que MySQL esté iniciado y que los datos de conexión sean correctos."
                : mensaje;
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
