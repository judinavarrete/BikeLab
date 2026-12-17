package cl.duoc.bikelab.repository;

import cl.duoc.bikelab.dao.PersistenciaException;
import cl.duoc.bikelab.dao.TaxiDAO;
import cl.duoc.bikelab.dao.ViajeDAO;
import cl.duoc.bikelab.model.Taxi;
import cl.duoc.bikelab.model.ValidacionException;
import cl.duoc.bikelab.model.Viaje;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Repositorio central de BikeLab.
 * Opera exclusivamente contra las interfaces {@link ViajeDAO} y {@link TaxiDAO}
 * y centraliza las colecciones observables de la aplicación.
 */
public class BikeLabRepository {

    private final ViajeDAO viajeDAO;
    private final TaxiDAO taxiDAO;
    private final ObservableList<Viaje> viajes;
    private final ObservableList<Taxi> taxis;

    public BikeLabRepository(ViajeDAO viajeDAO, TaxiDAO taxiDAO) {
        this.viajeDAO = viajeDAO;
        this.taxiDAO = taxiDAO;
        this.viajes = FXCollections.observableArrayList();
        this.taxis = FXCollections.observableArrayList();
    }

    public ObservableList<Viaje> getViajesObservable() {
        return viajes;
    }

    public ObservableList<Taxi> getTaxisObservable() {
        return taxis;
    }

    public void recargarDatos() throws PersistenciaException {
        taxis.setAll(taxiDAO.listarTodos());
        viajes.setAll(viajeDAO.listarTodos());
    }

    public void guardarViaje(Viaje viaje) throws ValidacionException, PersistenciaException {
        viaje.validar();
        if (viaje.getId() == 0) {
            viajeDAO.insertar(viaje);
            viajes.add(0, viaje);
        } else {
            viajeDAO.actualizar(viaje);
            recargarDatos();
        }
    }

    public void eliminarViaje(Viaje viaje) throws PersistenciaException {
        if (viaje == null) {
            return;
        }
        viajeDAO.eliminar(viaje.getId());
        viajes.remove(viaje);
    }

    public void guardarTaxi(Taxi taxi) throws ValidacionException, PersistenciaException {
        taxi.validar();
        if (taxi.getId() == 0) {
            taxiDAO.insertar(taxi);
            taxis.add(taxi);
        } else {
            taxiDAO.actualizar(taxi);
            recargarDatos();
        }
    }

    public void eliminarTaxi(Taxi taxi) throws PersistenciaException {
        if (taxi == null) {
            return;
        }
        taxiDAO.eliminar(taxi.getId());
        taxis.remove(taxi);
    }

    /**
     * Calcula los ingresos totales de los servicios registrados.
     */
    public double calcularIngresosTotales() {
        double total = 0.0;
        for (Viaje viaje : viajes) {
            total += viaje.calcularIngresos();
        }
        return total;
    }

}
