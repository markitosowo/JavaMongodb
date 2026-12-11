package itses.edu.marg.gymcontrol.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import itses.edu.marg.gymcontrol.model.Entrenador;

public interface EntrenadorRepository extends MongoRepository<Entrenador, String> {

    boolean existsByCorreo(String correo);

    // @QUERY 6: buscar entrenadores por especialidad. Usada en el filtro de entrenadores.
    @Query("{ especialidad: { $regex: ?0, $options: 'i' } }")
    List<Entrenador> buscarPorEspecialidad(String especialidad);
}
