package cl.duoc.bikelab.controller;

import cl.duoc.bikelab.dao.PersistenciaException;
import cl.duoc.bikelab.model.Taxi;
import cl.duoc.bikelab.model.ValidacionException;
import cl.duoc.bikelab.repository.BikeLabRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador de la vista de gestión de taxis.
 */
public class TaxiController {

    @FXML private TextField txtPatente;
    @FXML private TextField txtModelo;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtConductor;
    @FXML private Label lblError;
    @FXML private Button btnUsarSeleccionado;

    @FXML private TableView<Taxi> tblTaxis;
    @FXML private TableColumn<Taxi, Integer> colId;
    @FXML private TableColumn<Taxi, String> colPatente;
    @FXML private TableColumn<Taxi, String> colModelo;
    @FXML private TableColumn<Taxi, Integer> colCapacidad;
    @FXML private TableColumn<Taxi, String> colConductor;

    private BikeLabRepository repository;
    private Taxi taxiEnEdicion;
    private Taxi taxiSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidadPasajeros"));
        colConductor.setCellValueFactory(new PropertyValueFactory<>("nombreConductor"));
        tblTaxis.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarTaxiEnFormulario(newVal);
            }
        });
    }

    public void inicializar(BikeLabRepository repository, boolean modoSeleccion) {
        this.repository = repository;
        tblTaxis.setItems(repository.getTaxisObservable());
        btnUsarSeleccionado.setVisible(modoSeleccion);
        btnUsarSeleccionado.setManaged(modoSeleccion);
    }

    public Taxi getTaxiSeleccionado() {
        return taxiSeleccionado;
    }

    private void cargarTaxiEnFormulario(Taxi taxi) {
        taxiEnEdicion = taxi;
        txtPatente.setText(taxi.getPatente());
        txtModelo.setText(taxi.getModelo());
        txtCapacidad.setText(String.valueOf(taxi.getCapacidadPasajeros()));
        txtConductor.setText(taxi.getNombreConductor());
    }

    @FXML
    private void handleGuardar() {
        lblError.setText("");
        try {
            String capacidadTexto = txtCapacidad.getText();
            if (capacidadTexto == null || capacidadTexto.trim().isEmpty()) {
                throw new ValidacionException("La capacidad de pasajeros es obligatoria.");
            }
            int capacidad = Integer.parseInt(capacidadTexto.trim());
            Taxi taxi = taxiEnEdicion != null
                    ? new Taxi(taxiEnEdicion.getId(), txtPatente.getText(), txtModelo.getText(),
                    capacidad, txtConductor.getText())
                    : new Taxi(txtPatente.getText(), txtModelo.getText(), capacidad, txtConductor.getText());
            repository.guardarTaxi(taxi);
            limpiarFormulario();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            lblError.setText("La capacidad debe ser un número entero válido.");
        } catch (PersistenciaException ex) {
            lblError.setText("Error BD: " + ex.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        lblError.setText("");
        Taxi seleccionado = tblTaxis.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Seleccione un taxi de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarTaxi(seleccionado);
            limpiarFormulario();
        } catch (PersistenciaException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void handleUsarSeleccionado() {
        Taxi seleccionado = tblTaxis.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Seleccione un taxi de la tabla.");
            return;
        }
        taxiSeleccionado = seleccionado;
        cerrar();
    }

    @FXML
    private void handleCerrar() {
        cerrar();
    }

    private void limpiarFormulario() {
        taxiEnEdicion = null;
        txtPatente.clear();
        txtModelo.clear();
        txtCapacidad.clear();
        txtConductor.clear();
        tblTaxis.getSelectionModel().clearSelection();
    }

    private void cerrar() {
        Stage stage = (Stage) tblTaxis.getScene().getWindow();
        stage.close();
    }
}
