package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import lombok.Data;

// DOCUMENTO EMBEBIDO: vive dentro del socio (socio.membresia), no tiene colección propia.
// [REQUISITO - Embebidas y Referenciadas] Es el subdocumento; además referencia al plan con planId.
@Data
public class Membresia {

    private String planId;        // referencia al plan (colección planes)
    private String nombrePlan;    // copia del nombre para no tener que buscar el plan
    private Double precio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    // Activa si todavía no llega la fecha de fin. (No se guarda en Mongo, se calcula.)
    public boolean isActiva() {
        return fechaFin != null && !fechaFin.isBefore(LocalDate.now());
    }
}
