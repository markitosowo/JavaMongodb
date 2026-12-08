package itses.edu.marg.gymcontrol.repository;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import itses.edu.marg.gymcontrol.model.Entrenador;
import itses.edu.marg.gymcontrol.model.enums.EstadoEntrenador;

public interface EntrenadoresRepository extends MongoRepository<Entrenador, ObjectId> {

    List<Entrenador> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
        String nombre,
        String apellido
    );

    Optional<Entrenador> findByCorreo(String correo);

    List<Entrenador> findByEstado(EstadoEntrenador estado);

    boolean existsByCorreo(String correo);
}
