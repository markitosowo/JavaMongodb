
package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import itses.edu.marg.gymcontrol.model.enums.EstadoSocio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Representa un socio dentro de la colección socios.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "socios")
public class Socio {

    // Identificador único del socio en MongoDB.
    @Id
    private ObjectId id;



    // Nombre del socio.
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;



    // Apellido del socio.
    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;



    // Correo electrónico del socio.
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido")
    @Indexed(unique = true)
    private String correo;



    // Número telefónico de 10 dígitos.
    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(
        regexp = "[0-9]{10}",
        message = "El teléfono debe contener 10 dígitos"
    )
    private String telefono;



    // Fecha en que se registró el socio.
    private LocalDate fechaRegistro;



    // Estado del socio: ACTIVO o INACTIVO.
    private EstadoSocio estado;



    // Identificador del entrenador asignado.
    private ObjectId entrenadorId;

    

    // Información de la membresía actual.
    @Valid
    private MembresiaActual membresiaActual;
}
