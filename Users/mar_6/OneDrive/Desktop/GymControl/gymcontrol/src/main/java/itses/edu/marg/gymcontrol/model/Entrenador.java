package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import itses.edu.marg.gymcontrol.model.enums.EstadoEntrenador;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Document(collection = "entrenadores")
public class Entrenador {
    @Id
    private ObjectId id;

    private String nombre;
    private String apellido;
    @Indexed(unique = true)
    private String correo;
    private String telefono;
    private String especialidad;
    private LocalDate fechaRegistro;
    private EstadoEntrenador estado;
}
