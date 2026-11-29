package servicio;

import modelo.agenda.Agenda;
import modelo.agenda.Turno;
import modelo.facturacion.Factura;
import modelo.inventario.Inventario;
import modelo.inventario.Lote;
import modelo.inventario.Producto;
import modelo.personas.Veterinario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GeneradorReportes {
    private Agenda agenda;
    private Inventario inventario;

    public GeneradorReportes(Agenda agenda, Inventario inventario) {
        this.agenda = agenda;
        this.inventario = inventario;
    }

    public List<Turno> turnosPorVeterinario(Veterinario veterinario, LocalDate desde, LocalDate hasta) {
        if (veterinario == null || desde == null || (hasta != null && hasta.isBefore(desde))) {
            return null;
        }

        return agenda.getTurnosDe(veterinario, desde, hasta);
    }

    public List<Producto> productosConStockBajo() {
        return inventario.getProductosBajoMinimo();
    }

    public List<Lote> lotesProximosAVencer(LocalDate fechaActual, int diasAnticipacion) {
        List<Lote> lotesProximos = new ArrayList<>();

        if (fechaActual == null || diasAnticipacion < 0) {
            return null;
        }

        LocalDate fechaLimite = fechaActual.plusDays(diasAnticipacion);

        for (Producto producto : inventario.getProductos()) {
            for (Lote lote : producto.getLotes()) {
                LocalDate vencimiento = lote.getFechaVencimiento();

                if (vencimiento != null
                        && !vencimiento.isBefore(fechaActual)
                        && !vencimiento.isAfter(fechaLimite)) {
                    lotesProximos.add(lote);
                }
            }
        }

        return lotesProximos;
    }

    public ReporteFacturacion facturacionPorPeriodo(List<Factura> facturas, LocalDate desde, LocalDate hasta) {
        // Valida que la lista y las fechas no sean null y que la fecha final no sea anterior a la inicial
        if (facturas == null || desde == null || hasta == null || hasta.isBefore(desde)) {
            return null;
        }
        // Crea un nuevo reporte con las fechas del período solicitado
        ReporteFacturacion reporte = new ReporteFacturacion(desde, hasta);
        // Recorre todas las facturas de la lista
        for (Factura factura : facturas) {
            // Obtiene la fecha de emisión de la factura actual
            LocalDate fecha = factura.getFecha();
            // Comprueba si la factura está fuera del período solicitado
            if (fecha.isBefore(desde) || fecha.isAfter(hasta)) {
                // Salta a la siguiente iteración del for sin procesar esta factura
                continue;
            }
            // Registra la factura y su total
            reporte.registrarFactura(factura.getTotal());
            // Comprueba si la factura fue anulada
            if (factura.estaAnulada()) {
                // Registra la nota de crédito y su total
                reporte.registrarNotaCredito(factura.getNotaCredito().getImporte());

            } else {
                // Obtiene el nombre del medio de pago
                // Si el medio de pago es null, utiliza la constante SIN_MEDIO_PAGO
                String medio = factura.getMedioPago() == null ?
                ReporteFacturacion.SIN_MEDIO_PAGO :
                factura.getMedioPago().getNombre();

                // Suma el importe de la factura en el total correspondiente a su medio de pago
                reporte.sumarVigente(medio, factura.getTotal());
            }
        }

        // Devuelve el reporte con todos los datos acumulados
        return reporte;
    }

}
