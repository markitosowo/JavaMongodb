package itses.edu.marg.gymcontrol.dto;

import java.time.LocalDate;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;

import itses.edu.marg.gymcontrol.model.enums.EstadoEntrenador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class entrenadorDto {

    @Id
    private ObjectId id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido")
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(
        regexp = "[0-9]{10}",
        message = "El teléfono debe contener 10 dígitos"
    )
    private String telefono;

    @NotBlank(message = "La especialidad es obligatoria")
    private String especialidad;

    private LocalDate fechaRegistro;

    private EstadoEntrenador estado;
}