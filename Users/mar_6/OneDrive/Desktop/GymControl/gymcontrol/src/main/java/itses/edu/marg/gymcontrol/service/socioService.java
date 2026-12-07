
package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.model.enums.EstadoSocio;
import itses.edu.marg.gymcontrol.repository.socioRepository;



@Service
public class socioService {

    // Repositorio que permite acceder a la colección de socios.
    private final socioRepository socioRepository;

    // Constructor para inyectar el repositorio.
    public socioService(socioRepository socioRepository) {
        this.socioRepository = socioRepository;
    }

    // Registrar un nuevo socio.
    public Socio registrarSocio(Socio socio) {

        // Verificar que el correo no esté registrado.
        if (socioRepository.existsByCorreo(socio.getCorreo())) {
            throw new IllegalArgumentException(
                    "Ya existe un socio registrado con ese correo"
            );
        }

        // Asignar la fecha de registro.
        socio.setFechaRegistro(LocalDate.now());

        // Establecer el estado inicial del socio.
        socio.setEstado(EstadoSocio.ACTIVO);

        // Guardar el socio en MongoDB.
        return socioRepository.save(socio);
    }

    // Obtener todos los socios.
    public List<Socio> listarSocios() {
        return socioRepository.findAll();
    }

    // Buscar un socio por su identificador.
    public Socio buscarPorId(String id) {

        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }

        ObjectId objectId = new ObjectId(id);

        return socioRepository.findById(objectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("No se encontró el socio")
                );
    }

    // Buscar socios por nombre o apellido.
    public List<Socio> buscarPorNombreOApellido(String busqueda) {
        return socioRepository
                .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                        busqueda,
                        busqueda
                );
    }

    // Consultar socios según su estado.
    public List<Socio> listarPorEstado(EstadoSocio estado) {
        return socioRepository.findByEstado(estado);
    }

    // Actualizar los datos de un socio.
    public Socio actualizarSocio(String id, Socio datosActualizados) {

        Socio socioExistente = buscarPorId(id);

        // Verificar si el correo fue modificado y ya pertenece a otro socio.
        if (!socioExistente.getCorreo().equalsIgnoreCase(datosActualizados.getCorreo())
                && socioRepository.existsByCorreo(datosActualizados.getCorreo())) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado"
            );
        }

        socioExistente.setNombre(datosActualizados.getNombre());
        socioExistente.setApellido(datosActualizados.getApellido());
        socioExistente.setCorreo(datosActualizados.getCorreo());
        socioExistente.setTelefono(datosActualizados.getTelefono());
        socioExistente.setEntrenadorId(datosActualizados.getEntrenadorId());

        // Guardar los cambios.
        return socioRepository.save(socioExistente);
    }

    // Dar de baja a un socio sin eliminar su historial.
    public Socio darDeBaja(String id) {

        Socio socio = buscarPorId(id);

        socio.setEstado(EstadoSocio.INACTIVO);

        return socioRepository.save(socio);
    }

    // Comprobar si un correo ya está registrado.
    public boolean existeCorreo(String correo) {
        return socioRepository.existsByCorreo(correo);
    }
}
