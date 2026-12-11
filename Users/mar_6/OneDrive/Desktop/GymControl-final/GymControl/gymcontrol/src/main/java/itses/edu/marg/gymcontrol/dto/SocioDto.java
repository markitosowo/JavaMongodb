package itses.edu.marg.gymcontrol.dto;

import java.time.LocalDate;

import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.model.Membresia;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SocioDto {

    private String id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido")
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "[0-9]{10}", message = "El teléfono debe tener 10 dígitos")
    private String telefono;

    private LocalDate fechaRegistro;
    private Estado estado = Estado.ACTIVO;
    private String entrenadorId;

    private String planId;          // lo que se elige en el formulario
    private Membresia membresia;    // solo para mostrar
}
