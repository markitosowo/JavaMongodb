
package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.bson.types.ObjectId;

import itses.edu.marg.gymcontrol.model.enums.EstadoMembresia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Esta clase representa la membresía actual de un socio.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MembresiaActual {

    // Identificador del plan al que pertenece la membresia.
    private ObjectId planId;


    // Nombre del plan
    private String nombrePlan;


    // Fecha en que comienza la membresia.
    private LocalDate fechaInicio;

    
    // Fecha en que termina la membresia.
    private LocalDate fechaFin;


    // Estado actual de la membresia.
    private EstadoMembresia estado;
}
