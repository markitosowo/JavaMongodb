
package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import itses.edu.marg.gymcontrol.model.enums.EstadoSocio;

import lombok.Data;


// Representa un socio dentro de la colección socios.
@Data
@Document(collection = "socios")
public class Socio {
    @Id
    private ObjectId id;

    private String nombre;
    private String apellido;
    @Indexed(unique = true)
    private String correo;
    private String telefono;
    private LocalDate fechaRegistro;
    private EstadoSocio estado;
    private ObjectId entrenadorId;
    private MembresiaActual membresiaActual;
}
