package cl.duoc.bikelab.model;

/**
 * Contrato para servicios de taxi que calculan el costo del trayecto,
 * los ingresos y generan un desglose de tarifa.
 */
public interface Tarifable {

    /**
     * Calcula el costo total del servicio según la distancia y tarifa por kilómetro.
     *
     * @return costo total del servicio.
     */
    double calcularTarifaServicio();

    /**
     * Calcula los ingresos aportados por el servicio.
     *
     * @return monto total recaudado.
     */
    double calcularIngresos();

    /**
     * Genera un resumen legible con el desglose del servicio.
     *
     * @return detalle formateado para mostrar al usuario.
     */
    String generarDetalleTarifa();
}
