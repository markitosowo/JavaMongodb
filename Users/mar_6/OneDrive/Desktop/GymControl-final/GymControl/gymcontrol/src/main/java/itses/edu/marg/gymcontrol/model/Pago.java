package itses.edu.marg.gymcontrol.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

// Colección "pagos".
// [REQUISITO - Modelado NoSQL] Colección 4 de 4.
@Data
@Document(collection = "pagos")
// [REQUISITO - Indexación] Índice compuesto: acelera el historial de pagos de un socio ordenado por fecha.
@CompoundIndex(name = "socio_fecha", def = "{ 'socioId': 1, 'fecha': -1 }") // ÍNDICE 4: compuesto
public class Pago {

    @Id
    private String id;

    // [REQUISITO - Referenciada] Guarda solo el id del socio (colección socios).
    private String socioId;          // REFERENCIA al socio
    private String nombreSocio;      // copia del nombre para mostrarlo en la tabla
    private Double monto;
    private LocalDate fecha;
    private MetodoPago metodo;
    private String concepto;
}
