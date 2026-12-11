package itses.edu.marg.gymcontrol.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import itses.edu.marg.gymcontrol.dto.ResumenDto;
import itses.edu.marg.gymcontrol.model.MetodoPago;
import itses.edu.marg.gymcontrol.model.Pago;

// [REQUISITO - CRUD] MongoRepository da save/findById/findAll/deleteById para la colección pagos.
// [REQUISITO - Consultas Avanzadas] @QUERY 7 y 8 con sintaxis JSON nativa de MongoDB.
// [REQUISITO - Agregaciones] AGGREGATION PIPELINE 1 y 2 (alimentan la vista /reportes).
public interface PagoRepository extends MongoRepository<Pago, String> {

    // @QUERY 7: historial de pagos de un socio, del más reciente al más viejo.
    @Query(value = "{ socioId: ?0 }", sort = "{ fecha: -1 }")
    List<Pago> historialDeSocio(String socioId);

    // @QUERY 8: filtrar pagos por método de pago. Usada en el filtro de pagos.
    @Query(value = "{ metodo: ?0 }", sort = "{ fecha: -1 }")
    List<Pago> buscarPorMetodo(MetodoPago metodo);

    // [REQUISITO - Agregaciones] $group por mes + $sum de montos + conteo.
    // AGGREGATION PIPELINE 1: ingresos agrupados por mes (2026-11, 2026-12...).
    @Aggregation(pipeline = {
        "{ $group: { _id: { $dateToString: { format: '%Y-%m', date: '$fecha' } }, total: { $sum: '$monto' }, cantidad: { $sum: 1 } } }",
        "{ $sort: { _id: 1 } }"
    })
    List<ResumenDto> ingresosPorMes();

    // [REQUISITO - Agregaciones] $group por método de pago + $sum de montos + conteo.
    // AGGREGATION PIPELINE 2: ingresos agrupados por método de pago.
    @Aggregation(pipeline = {
        "{ $group: { _id: '$metodo', total: { $sum: '$monto' }, cantidad: { $sum: 1 } } }",
        "{ $sort: { total: -1 } }"
    })
    List<ResumenDto> ingresosPorMetodo();
}
