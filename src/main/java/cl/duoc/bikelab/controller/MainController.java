package cl.duoc.bikelab.controller;

import cl.duoc.bikelab.dao.PersistenciaException;
import cl.duoc.bikelab.model.Viaje;
import cl.duoc.bikelab.repository.BikeLabRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Controlador principal de BikeLab.
 * Interactúa únicamente con {@link BikeLabRepository} y coordina la navegación hacia vistas secundarias.
 */
public class MainController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Viaje> tblViajes;
    @FXML private TableColumn<Viaje, Integer> colId;
    @FXML private TableColumn<Viaje, LocalDate> colFecha;
    @FXML private TableColumn<Viaje, String> colRuta;
    @FXML private TableColumn<Viaje, String> colTaxi;
    @FXML private TableColumn<Viaje, String> colConductor;
    @FXML private TableColumn<Viaje, String> colDetalle;
    @FXML private TableColumn<Viaje, Number> colPasajeros;
    @FXML private TableColumn<Viaje, Number> colTarifa;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnDetalle;
    @FXML private Button btnEliminar;
    @FXML private Button btnTaxis;
    @FXML private Button btnRecargar;
    @FXML private Label lblResumen;

    private BikeLabRepository repository;
    private FilteredList<Viaje> viajesFiltrados;

    @FXML
    public void initialize() {
        configurarColumnas();
        btnEditar.disableProperty().bind(tblViajes.getSelectionModel().selectedItemProperty().isNull());
        btnDetalle.disableProperty().bind(tblViajes.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tblViajes.getSelectionModel().selectedItemProperty().isNull());
    }

    public void inicializarConRepositorio(BikeLabRepository repository) {
        this.repository = repository;
        configurarFiltradoDinamico();
        cargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaServicio"));
        colFecha.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : FORMATO_FECHA.format(item));
            }
        });
        colRuta.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRuta()));
        colTaxi.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatenteTaxi()));
        colConductor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombreConductor()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetalleEspecifico()));
        colPasajeros.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadPasajeros()));
        colTarifa.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().calcularTarifaServicio()));
        colTarifa.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("$%,.0f", item.doubleValue()));
            }
        });
    }

    private void configurarFiltradoDinamico() {
        viajesFiltrados = new FilteredList<>(repository.getViajesObservable(), p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());

        SortedList<Viaje> sortedList = new SortedList<>(viajesFiltrados);
        sortedList.comparatorProperty().bind(tblViajes.comparatorProperty());
        tblViajes.setItems(sortedList);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        viajesFiltrados.setPredicate(viaje -> viaje.coincideCon(texto));
        actualizarResumen();
    }

    private void cargarDatos() {
        try {
            repository.recargarDatos();
            actualizarResumen();
        } catch (PersistenciaException ex) {
            mostrarError("Error de Base de Datos",
                    "No se pudo conectar o consultar MySQL.\nDetalle: " + ex.getMessage());
        }
    }

    private void actualizarResumen() {
        if (repository == null) {
            return;
        }
        int visibles = viajesFiltrados != null ? viajesFiltrados.size() : 0;
        double ingresos = repository.calcularIngresosTotales();
        lblResumen.setText(String.format("Servicios: %d | Ingresos Totales: $%,.0f", visibles, ingresos));
    }

    @FXML
    private void handleRecargar() {
        cargarDatos();
    }

    @FXML
    private void handleNuevoViaje() {
        abrirFormularioViaje(null);
    }

    @FXML
    private void handleEditarViaje() {
        Viaje seleccionado = tblViajes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormularioViaje(seleccionado);
        }
    }

    @FXML
    private void handleEliminarViaje() {
        Viaje seleccionado = tblViajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText("¿Eliminar el servicio de taxi #" + seleccionado.getId() + "?");
        confirm.setContentText("Recorrido: " + seleccionado.getRuta()
                + "\nTaxi: " + seleccionado.getPatenteTaxi());
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                repository.eliminarViaje(seleccionado);
                actualizarResumen();
            } catch (PersistenciaException ex) {
                mostrarError("Error al Eliminar", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleVerDetalle() {
        Viaje seleccionado = tblViajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Detalle del Servicio");
        info.setHeaderText("Resumen del Servicio #" + seleccionado.getId());
        info.setContentText(seleccionado.generarDetalleTarifa());
        info.showAndWait();
    }

    @FXML
    private void handleGestionarTaxis() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bikelab/view/taxi-view.fxml"));
            Parent root = loader.load();

            TaxiController controller = loader.getController();
            controller.inicializar(repository, false);

            Stage stage = new Stage();
            stage.setTitle("BikeLab - Gestión de Taxis");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnTaxis.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarDatos();
        } catch (IOException ex) {
            mostrarError("Error de Interfaz", "No se pudo abrir la ventana de taxis: " + ex.getMessage());
        }
    }

    private void abrirFormularioViaje(Viaje viajeEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bikelab/view/viaje-form-view.fxml"));
            Parent root = loader.load();

            ViajeFormController controller = loader.getController();
            controller.inicializar(repository, viajeEditar);

            Stage stage = new Stage();
            stage.setTitle(viajeEditar == null ? "BikeLab - Nuevo Servicio" : "BikeLab - Editar Servicio");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnNuevo.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                aplicarFiltro();
            }
        } catch (IOException ex) {
            mostrarError("Error de Interfaz", "No se pudo abrir el formulario de viaje: " + ex.getMessage());
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
