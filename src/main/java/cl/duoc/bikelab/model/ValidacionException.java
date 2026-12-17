package cl.duoc.bikelab.model;

/**
 * Excepción específica de dominio lanzada cuando los datos de un taxi
 * o un servicio no cumplen con las reglas de validación.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String message) {
        super(message);
    }
}
