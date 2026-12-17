package cl.duoc.bikelab.model;

/**
 * Taxi de la flota de BikeLab y su conductor asignado.
 */
public class Taxi {

    private int id;
    private String patente;
    private String modelo;
    private int capacidadPasajeros;
    private String nombreConductor;

    public Taxi() {
    }

    public Taxi(int id, String patente, String modelo, int capacidadPasajeros, String nombreConductor) {
        this.id = id;
        this.patente = patente;
        this.modelo = modelo;
        this.capacidadPasajeros = capacidadPasajeros;
        this.nombreConductor = nombreConductor;
    }

    public Taxi(String patente, String modelo, int capacidadPasajeros, String nombreConductor) {
        this(0, patente, modelo, capacidadPasajeros, nombreConductor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCapacidadPasajeros() {
        return capacidadPasajeros;
    }

    public void setCapacidadPasajeros(int capacidadPasajeros) {
        this.capacidadPasajeros = capacidadPasajeros;
    }

    public String getNombreConductor() {
        return nombreConductor;
    }

    public void setNombreConductor(String nombreConductor) {
        this.nombreConductor = nombreConductor;
    }

    public void validar() throws ValidacionException {
        if (patente == null || patente.trim().length() < 5) {
            throw new ValidacionException("La patente es obligatoria (mínimo 5 caracteres).");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del taxi es obligatorio.");
        }
        if (capacidadPasajeros <= 0) {
            throw new ValidacionException("La capacidad de pasajeros debe ser mayor a 0.");
        }
        if (nombreConductor == null || nombreConductor.trim().isEmpty()) {
            throw new ValidacionException("El nombre del conductor es obligatorio.");
        }
    }

    @Override
    public String toString() {
        return patente + " - " + modelo + " (" + capacidadPasajeros + " pasajeros)";
    }
}
