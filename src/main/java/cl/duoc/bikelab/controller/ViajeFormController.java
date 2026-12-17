package cl.duoc.bikelab.controller;

import cl.duoc.bikelab.dao.PersistenciaException;
import cl.duoc.bikelab.model.Taxi;
import cl.duoc.bikelab.model.ValidacionException;
import cl.duoc.bikelab.model.Viaje;
import cl.duoc.bikelab.repository.BikeLabRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Controlador del formulario para registrar o editar un servicio de taxi.
 */
public class ViajeFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Taxi> cmbTaxi;
    @FXML private Button btnNuevoTaxi;
    @FXML private TextField txtOrigen;
    @FXML private TextField txtDestino;
    @FXML private DatePicker dpFechaServicio;
    @FXML private TextField txtDistancia;
    @FXML private TextField txtTarifaPorKm;
    @FXML private TextField txtPasajeros;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private BikeLabRepository repository;
    private Viaje viajeEnEdicion;
    private boolean guardadoExitoso;

    @FXML
    public void initialize() {
        dpFechaServicio.setValue(LocalDate.now());
    }

    public void inicializar(BikeLabRepository repository, Viaje viajeEnEdicion) {
        this.repository = repository;
        this.viajeEnEdicion = viajeEnEdicion;
        cmbTaxi.setItems(repository.getTaxisObservable());
        if (viajeEnEdicion != null) {
            cargarDatosEdicion(viajeEnEdicion);
        } else if (!cmbTaxi.getItems().isEmpty()) {
            cmbTaxi.getSelectionModel().selectFirst();
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarDatosEdicion(Viaje viaje) {
        lblTitulo.setText("Editar Servicio #" + viaje.getId());
        txtOrigen.setText(viaje.getOrigen());
        txtDestino.setText(viaje.getDestino());
        dpFechaServicio.setValue(viaje.getFechaServicio());
        txtDistancia.setText(String.valueOf(viaje.getDistanciaKm()));
        txtTarifaPorKm.setText(String.valueOf((long) viaje.getTarifaPorKm()));
        txtPasajeros.setText(String.valueOf(viaje.getCantidadPasajeros()));
        for (Taxi taxi : cmbTaxi.getItems()) {
            if (taxi.getId() == viaje.getTaxi().getId()) {
                cmbTaxi.setValue(taxi);
                break;
            }
        }
    }

    @FXML
    private void handleAbrirTaxis() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bikelab/view/taxi-view.fxml"));
            Parent root = loader.load();
            TaxiController controller = loader.getController();
            controller.inicializar(repository, true);

            Stage stage = new Stage();
            stage.setTitle("BikeLab - Seleccionar o Registrar Taxi");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnNuevoTaxi.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Taxi seleccionado = controller.getTaxiSeleccionado();
            if (seleccionado != null) {
                cmbTaxi.setValue(seleccionado);
            }
        } catch (IOException ex) {
            lblError.setText("Error al abrir la gestión de taxis: " + ex.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        lblError.setText("");
        try {
            Viaje viaje = construirViajeDesdeFormulario();
            repository.guardarViaje(viaje);
            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            lblError.setText("Formato numérico inválido en distancia, tarifa por kilómetro o pasajeros.");
        } catch (PersistenciaException ex) {
            lblError.setText("Error al guardar en base de datos: " + ex.getMessage());
        }
    }

    private Viaje construirViajeDesdeFormulario() throws ValidacionException {
        Taxi taxi = cmbTaxi.getValue();
        if (taxi == null) {
            throw new ValidacionException("Debe seleccionar un taxi.");
        }
        double distancia = leerNumero(txtDistancia.getText(), "La distancia es obligatoria.");
        double tarifaPorKm = leerNumero(txtTarifaPorKm.getText(), "La tarifa por kilómetro es obligatoria.");
        int pasajeros = leerEntero(txtPasajeros.getText(), "La cantidad de pasajeros es obligatoria.");
        int id = viajeEnEdicion != null ? viajeEnEdicion.getId() : 0;
        return new Viaje(id, taxi, txtOrigen.getText(), txtDestino.getText(), dpFechaServicio.getValue(),
                distancia, tarifaPorKm, pasajeros);
    }

    private double leerNumero(String texto, String mensajeVacio) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(mensajeVacio);
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    private int leerEntero(String texto, String mensajeVacio) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(mensajeVacio);
        }
        return Integer.parseInt(texto.trim());
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }
}
