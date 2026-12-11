package itses.edu.marg.gymcontrol.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

// Colección "planes": planes de membresía (Mensual, Trimestral, etc.).
// [REQUISITO - Modelado NoSQL] Colección 3 de 4.
@Data
@Document(collection = "planes")
public class Plan {

    @Id
    private String id;

    // [REQUISITO - Indexación] Índice único: no se repiten nombres de plan.
    @Indexed(unique = true)          // ÍNDICE 3: no se repite el nombre del plan
    private String nombre;

    private Double precio;
    private Integer duracionDias;
    private String descripcion;
}
