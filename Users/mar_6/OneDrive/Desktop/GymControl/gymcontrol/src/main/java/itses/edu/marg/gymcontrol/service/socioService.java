
package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.socioDto;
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
    public socioDto registrarSocio(socioDto dto) {

        // Verificar que el correo no esté registrado.
        if (socioRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException(
                    "Ya existe un socio registrado con ese correo"
            );
        }

        // Asignar la fecha de registro.
        Socio socio = toModel(dto);
        socio.setId(null);
        socio.setFechaRegistro(LocalDate.now());

        // Establecer el estado inicial del socio.
        socio.setEstado(EstadoSocio.ACTIVO);

        // Guardar el socio en MongoDB.
        return toDto(socioRepository.save(socio));
    }

    // Obtener todos los socios.
    public List<socioDto> listarSocios() {
        return toDtoList(socioRepository.findAll());
    }

    // Buscar un socio por su identificador.
    public socioDto buscarPorId(String id) {

        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }

        ObjectId objectId = new ObjectId(id);

        Socio socio = socioRepository.findById(objectId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el socio"));
        return toDto(socio);
    }

    // Buscar socios por nombre o apellido.
    public List<socioDto> buscarPorNombreOApellido(String busqueda) {
        List<Socio> socios = socioRepository
                .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                        busqueda,
                        busqueda
                );
        return toDtoList(socios);
    }

    // Consultar socios según su estado.
    public List<socioDto> listarPorEstado(EstadoSocio estado) {
        return toDtoList(socioRepository.findByEstado(estado));
    }

    // Actualizar los datos de un socio.
    public socioDto actualizarSocio(String id, socioDto socio) {

        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }

        Socio socioExistente = socioRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el socio"));

        // Verificar si el correo fue modificado y ya pertenece a otro socio.
        if (!socioExistente.getCorreo().equalsIgnoreCase(socio.getCorreo())
                && socioRepository.existsByCorreo(socio.getCorreo())) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado"
            );
        }

        socioExistente.setNombre(socio.getNombre());
        socioExistente.setApellido(socio.getApellido());
        socioExistente.setCorreo(socio.getCorreo());
        socioExistente.setTelefono(socio.getTelefono());
        socioExistente.setEntrenadorId(socio.getEntrenadorId());

        // Guardar los cambios.
        return toDto(socioRepository.save(socioExistente));
    }

    // Dar de baja a un socio sin eliminar su historial.
    public socioDto darDeBaja(String id) {

        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }

        Socio socio = socioRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el socio"));

        socio.setEstado(EstadoSocio.INACTIVO);

        return toDto(socioRepository.save(socio));
    }

    public socioDto reactivarSocio(String id) {
        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }

        Socio socio = socioRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el socio"));

        socio.setEstado(EstadoSocio.ACTIVO);
        return toDto(socioRepository.save(socio));
    }

    // Comprobar si un correo ya está registrado.
    public boolean existeCorreo(String correo) {
        return socioRepository.existsByCorreo(correo);
    }

    private Socio toModel(socioDto dto) {
        Socio socio = new Socio();
        socio.setId(dto.getId());
        socio.setNombre(dto.getNombre());
        socio.setApellido(dto.getApellido());
        socio.setCorreo(dto.getCorreo());
        socio.setTelefono(dto.getTelefono());
        socio.setFechaRegistro(dto.getFechaRegistro());
        socio.setEstado(dto.getEstado());
        socio.setEntrenadorId(dto.getEntrenadorId());
        socio.setMembresiaActual(dto.getMembresiaActual());
        return socio;
    }

    private socioDto toDto(Socio socio) {
        socioDto dto = new socioDto();
        dto.setId(socio.getId());
        dto.setNombre(socio.getNombre());
        dto.setApellido(socio.getApellido());
        dto.setCorreo(socio.getCorreo());
        dto.setTelefono(socio.getTelefono());
        dto.setFechaRegistro(socio.getFechaRegistro());
        dto.setEstado(socio.getEstado());
        dto.setEntrenadorId(socio.getEntrenadorId());
        dto.setMembresiaActual(socio.getMembresiaActual());
        return dto;
    }

    private List<socioDto> toDtoList(List<Socio> socios) {
        List<socioDto> dtos = new ArrayList<>();
        for (Socio socio : socios) {
            dtos.add(toDto(socio));
        }
        return dtos;
    }
}
