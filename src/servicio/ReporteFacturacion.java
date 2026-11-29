
package servicio;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Resultado del reporte de facturación de un período. */
public class ReporteFacturacion {
    public static final String SIN_MEDIO_PAGO = "Cargos sin medio de pago (cancelaciones y señas)";

    private final LocalDate desde;
    private final LocalDate hasta;
    private int cantidadFacturas;
    private double totalFacturado;
    private int cantidadNotasCredito;
    private double totalNotasCredito;

    // Total vigente (sin las facturas anuladas) por medio de pago
    private final Map<String, Double> netoPorMedio = new HashMap<>();

    public ReporteFacturacion(LocalDate desde, LocalDate hasta) {
        this.desde = desde;
        this.hasta = hasta;
        netoPorMedio.put("Efectivo", 0.0);
        netoPorMedio.put("Débito", 0.0);
        netoPorMedio.put("Crédito", 0.0);
        netoPorMedio.put(SIN_MEDIO_PAGO, 0.0);
    }

    public void registrarFactura(double total) {
        cantidadFacturas++;
        totalFacturado += total;
    }

    public void registrarNotaCredito(double importe) {
        cantidadNotasCredito++;
        totalNotasCredito += importe;
    }

    public void sumarVigente(String medio, double total) {
        // Double::sum es la funcion que se ejecuta usando el valor nuevo y el existente. En este caso suma
        netoPorMedio.merge(medio, total, Double::sum);
    }

    public double getTotalNeto() {
        return totalFacturado - totalNotasCredito;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public int getCantidadFacturas() {
        return cantidadFacturas;
    }

    public double getTotalFacturado() {
        return totalFacturado;
    }

    public int getCantidadNotasCredito() {
        return cantidadNotasCredito;
    }

    public double getTotalNotasCredito() {
        return totalNotasCredito;
    }

    public Map<String, Double> getNetoPorMedio() {
        return new HashMap<>(netoPorMedio);
    }

    public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        sb.append("Facturación del ").append(desde).append(" al ").append(hasta).append("\n");
        sb.append(String.format("Facturas emitidas: %d - Total facturado: $%.2f%n", cantidadFacturas, totalFacturado));
        sb.append(String.format("Notas de crédito: %d - Total anulado: -$%.2f%n", cantidadNotasCredito, totalNotasCredito));
        sb.append(String.format("TOTAL NETO: $%.2f%n", getTotalNeto()));
        sb.append("\nNeto por medio de pago (facturas no anuladas):\n");

        String[] medios = {"Efectivo", "Débito", "Crédito", SIN_MEDIO_PAGO};

        for (String medio : medios) {
            sb.append(String.format("  %s: $%.2f%n", medio, netoPorMedio.getOrDefault(medio, 0.0)));
        }

        return sb.toString();
    }
}
