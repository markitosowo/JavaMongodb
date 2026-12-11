package itses.edu.marg.gymcontrol.dto;

import lombok.Data;

// Resultado de una agregación: { _id: "...", total: 0, cantidad: 0 }
// El _id de Mongo se guarda en "id" (será el mes "2026-11" o el método de pago).
@Data
public class ResumenDto {
    private String id;
    private Double total;
    private Integer cantidad;
}
