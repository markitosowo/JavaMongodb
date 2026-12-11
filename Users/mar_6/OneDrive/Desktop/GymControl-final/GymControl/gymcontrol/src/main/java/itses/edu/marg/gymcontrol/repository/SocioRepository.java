package itses.edu.marg.gymcontrol.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.model.Socio;

// [REQUISITO - CRUD] MongoRepository da save/findById/findAll/deleteById para la colección socios.
// [REQUISITO - Consultas Avanzadas] @QUERY 1 a 5 con sintaxis JSON nativa de MongoDB.
public interface SocioRepository extends MongoRepository<Socio, String> {

    boolean existsByCorreo(String correo);

    // @QUERY 1: buscar por nombre O apellido (sin importar mayúsculas). Usada en el buscador de socios.
    @Query("{ $or: [ { nombre: { $regex: ?0, $options: 'i' } }, { apellido: { $regex: ?0, $options: 'i' } } ] }")
    List<Socio> buscarPorNombre(String texto);

    // @QUERY 2: filtrar socios por estado (ACTIVO / INACTIVO). Usada en el filtro de socios.
    @Query("{ estado: ?0 }")
    List<Socio> buscarPorEstado(Estado estado);

    // @QUERY 3: socios asignados a un entrenador. Usada en el detalle del entrenador.
    @Query("{ entrenadorId: ?0 }")
    List<Socio> buscarPorEntrenador(String entrenadorId);

    // @QUERY 4: contar socios por estado. Usada en Reportes.
    @Query(value = "{ estado: ?0 }", count = true)
    long contarPorEstado(Estado estado);

    // @QUERY 5: membresías vencidas (consulta sobre el documento EMBEBIDO). Usada en Reportes.
    @Query("{ 'membresia.fechaFin': { $lt: ?0 } }")
    List<Socio> buscarMembresiasVencidas(LocalDate hoy);
}
