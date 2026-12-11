package itses.edu.marg.gymcontrol.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import itses.edu.marg.gymcontrol.model.MetodoPago;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PagoDto {

    private String id;

    @NotBlank(message = "Selecciona un socio")
    private String socioId;

    private String nombreSocio;

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a 0")
    private Double monto;

    @NotNull(message = "La fecha es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)   // para <input type="date">
    private LocalDate fecha;

    @NotNull(message = "Selecciona un método de pago")
    private MetodoPago metodo;

    private String concepto;
}
