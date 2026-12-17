package cl.duoc.bikelab.model;

import java.time.LocalDate;

/**
 * Servicio de taxi con recorrido, tarifa por kilómetro y pasajeros asignados.
 */
public class Viaje implements Tarifable {

    private int id;
    private Taxi taxi;
    private String origen;
    private String destino;
    private LocalDate fechaServicio;
    private double distanciaKm;
    private double tarifaPorKm;
    private int cantidadPasajeros;

    public Viaje(int id, Taxi taxi, String origen, String destino, LocalDate fechaServicio,
                 double distanciaKm, double tarifaPorKm, int cantidadPasajeros) {
        this.id = id;
        this.taxi = taxi;
        this.origen = origen;
        this.destino = destino;
        this.fechaServicio = fechaServicio;
        this.distanciaKm = distanciaKm;
        this.tarifaPorKm = tarifaPorKm;
        this.cantidadPasajeros = cantidadPasajeros;
    }

    public Viaje(Taxi taxi, String origen, String destino, LocalDate fechaServicio,
                 double distanciaKm, double tarifaPorKm, int cantidadPasajeros) {
        this(0, taxi, origen, destino, fechaServicio, distanciaKm, tarifaPorKm, cantidadPasajeros);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Taxi getTaxi() { return taxi; }
    public void setTaxi(Taxi taxi) { this.taxi = taxi; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public LocalDate getFechaServicio() { return fechaServicio; }
    public void setFechaServicio(LocalDate fechaServicio) { this.fechaServicio = fechaServicio; }
    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }
    public double getTarifaPorKm() { return tarifaPorKm; }
    public void setTarifaPorKm(double tarifaPorKm) { this.tarifaPorKm = tarifaPorKm; }
    public int getCantidadPasajeros() { return cantidadPasajeros; }
    public void setCantidadPasajeros(int cantidadPasajeros) { this.cantidadPasajeros = cantidadPasajeros; }

    public String getPatenteTaxi() {
        return taxi != null ? taxi.getPatente() : "";
    }

    public String getNombreConductor() {
        return taxi != null ? taxi.getNombreConductor() : "";
    }

    public String getRuta() {
        return origen + " -> " + destino;
    }

    public String getDetalleEspecifico() {
        return String.format("%.1f km | %d pasajero(s)", distanciaKm, cantidadPasajeros);
    }

    @Override
    public double calcularTarifaServicio() {
        return distanciaKm * tarifaPorKm;
    }

    @Override
    public double calcularIngresos() {
        return calcularTarifaServicio();
    }

    @Override
    public String generarDetalleTarifa() {
        return "Servicio de taxi #" + id + "\n"
                + "Recorrido: " + getRuta() + "\n"
                + "Taxi: " + getPatenteTaxi() + " (Conductor: " + getNombreConductor() + ")\n"
                + "Fecha: " + fechaServicio + "\n"
                + "Distancia: " + String.format("%.1f km", distanciaKm) + "\n"
                + "Tarifa por kilómetro: $" + String.format("%,.0f", tarifaPorKm) + "\n"
                + "Pasajeros: " + cantidadPasajeros + " / " + taxi.getCapacidadPasajeros() + "\n"
                + "TOTAL DEL SERVICIO: $" + String.format("%,.0f", calcularTarifaServicio());
    }

    public void validar() throws ValidacionException {
        if (taxi == null || taxi.getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un taxi registrado.");
        }
        if (origen == null || origen.trim().isEmpty()) {
            throw new ValidacionException("El punto de recogida es obligatorio.");
        }
        if (destino == null || destino.trim().isEmpty()) {
            throw new ValidacionException("El destino es obligatorio.");
        }
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new ValidacionException("El origen y el destino no pueden ser iguales.");
        }
        if (fechaServicio == null) {
            throw new ValidacionException("La fecha del servicio es obligatoria.");
        }
        if (distanciaKm <= 0) {
            throw new ValidacionException("La distancia debe ser mayor a 0 km.");
        }
        if (tarifaPorKm <= 0) {
            throw new ValidacionException("La tarifa por kilómetro debe ser mayor a 0.");
        }
        if (cantidadPasajeros <= 0 || cantidadPasajeros > taxi.getCapacidadPasajeros()) {
            throw new ValidacionException("La cantidad de pasajeros debe estar entre 1 y la capacidad del taxi ("
                    + taxi.getCapacidadPasajeros() + ").");
        }
    }

    public boolean coincideCon(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return true;
        }
        String filtro = criterio.trim().toLowerCase();
        return getRuta().toLowerCase().contains(filtro)
                || getPatenteTaxi().toLowerCase().contains(filtro)
                || getNombreConductor().toLowerCase().contains(filtro)
                || getDetalleEspecifico().toLowerCase().contains(filtro);
    }

}
