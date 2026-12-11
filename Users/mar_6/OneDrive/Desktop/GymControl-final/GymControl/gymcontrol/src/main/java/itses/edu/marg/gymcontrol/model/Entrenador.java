package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

// Colección "entrenadores".
// [REQUISITO - Modelado NoSQL] Colección 2 de 4.
@Data
@Document(collection = "entrenadores")
public class Entrenador {

    @Id
    private String id;

    private String nombre;
    private String apellido;

    // [REQUISITO - Indexación] Índice único: evita correos de entrenador duplicados.
    @Indexed(unique = true)          // ÍNDICE 2: correo único
    private String correo;

    private String telefono;
    private String especialidad;
    private LocalDate fechaRegistro;
    private Estado estado;
}
