
package itses.edu.marg.gymcontrol.repository;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.model.enums.EstadoSocio;



@Repository
public interface socioRepository extends MongoRepository<Socio, ObjectId> {

    // Buscar socios por nombre o apellido, ignorando mayúsculas y minúsculas.
    List<Socio> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            String nombre,
            String apellido
    );

    // Consultar socios según su estado: ACTIVO o INACTIVO.
    List<Socio> findByEstado(EstadoSocio estado);

    // Buscar un socio por su correo electrónico.
    Optional<Socio> findByCorreo(String correo);

    // Comprobar si ya existe un socio registrado con determinado correo.
    boolean existsByCorreo(String correo);

    //Consultar todos los socios asign<dos a un entrenador
    List<Socio> findByEntrenadorId(ObjectId entrenadorId);

    //Consultar socios que no tienen entrenador
    List<Socio> findByEntrenadorIdIsNull();



}


