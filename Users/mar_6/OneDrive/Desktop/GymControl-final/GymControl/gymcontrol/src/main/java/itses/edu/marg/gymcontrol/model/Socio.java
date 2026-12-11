package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

// Colección "socios".
// [REQUISITO - Modelado NoSQL] Colección 1 de 4 (socios, entrenadores, planes, pagos).
// [REQUISITO - Embebidas y Referenciadas] Tiene la membresía EMBEBIDA y el entrenador REFERENCIADO (ver abajo).
@Data
@Document(collection = "socios")
public class Socio {

    @Id
    private String id;

    private String nombre;
    private String apellido;

    // [REQUISITO - Indexación] Índice único: evita correos de socio duplicados.
    @Indexed(unique = true)          // ÍNDICE 1: correo único
    private String correo;

    private String telefono;
    private LocalDate fechaRegistro;
    private Estado estado;

    // [REQUISITO - Referenciada] Guarda solo el id del entrenador (colección entrenadores).
    private String entrenadorId;     // REFERENCIA al entrenador (colección entrenadores)

    // [REQUISITO - Embebida] Subdocumento guardado dentro del socio: { membresia: { planId, nombrePlan, ... } }.
    private Membresia membresia;     // DOCUMENTO EMBEBIDO
}
