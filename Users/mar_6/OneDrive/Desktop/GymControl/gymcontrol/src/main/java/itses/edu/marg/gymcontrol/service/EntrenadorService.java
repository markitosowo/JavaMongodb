package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.entrenadorDto;
import itses.edu.marg.gymcontrol.dto.socioDto;
import itses.edu.marg.gymcontrol.model.Entrenador;
import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.model.enums.EstadoEntrenador;
import itses.edu.marg.gymcontrol.repository.EntrenadoresRepository;
import itses.edu.marg.gymcontrol.repository.socioRepository;



@Service
public class EntrenadorService {

    private final EntrenadoresRepository entrenadorRepository;
    private final socioRepository socioRepository;

    public EntrenadorService(
            EntrenadoresRepository entrenadorRepository,
            socioRepository socioRepository) {

        this.entrenadorRepository = entrenadorRepository;
        this.socioRepository = socioRepository;
    }

    // Registrar entrenador
    public entrenadorDto registrarEntrenador(entrenadorDto entrenador) {

        if (entrenadorRepository.existsByCorreo(entrenador.getCorreo())) {
            throw new IllegalArgumentException(
                "Ya existe un entrenador registrado con ese correo"
            );
        }

        Entrenador modelo = toModel(entrenador);
        modelo.setId(null);
        modelo.setFechaRegistro(LocalDate.now());
        modelo.setEstado(EstadoEntrenador.ACTIVO);

        return toDto(entrenadorRepository.save(modelo));
    }

    // Listar todos los entrenadores
    public List<entrenadorDto> listarEntrenadores() {
        return toDtoList(entrenadorRepository.findAll());
    }

    // Buscar entrenador por ID
    public entrenadorDto buscarPorId(String id) {

        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException(
                "El ID del entrenador no es válido"
            );
        }

        ObjectId objectId = new ObjectId(id);

        Entrenador entrenador = entrenadorRepository.findById(objectId)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró el entrenador"));
        return toDto(entrenador);
    }

    // Buscar por nombre o apellido
    public List<entrenadorDto> buscarPorNombreOApellido(String busqueda) {

        List<Entrenador> entrenadores = entrenadorRepository
            .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                busqueda, busqueda
            );
        return toDtoList(entrenadores);
    }

    // Filtrar por estado
    public List<entrenadorDto> listarPorEstado(EstadoEntrenador estado) {
        return toDtoList(entrenadorRepository.findByEstado(estado));
    }

    // Actualizar entrenador
    public entrenadorDto actualizarEntrenador(
            String id,
            entrenadorDto datosActualizados) {

        Entrenador entrenadorExistente = buscarModeloPorId(id);

        if (!entrenadorExistente.getCorreo()
                .equalsIgnoreCase(datosActualizados.getCorreo())
                && entrenadorRepository.existsByCorreo(
                    datosActualizados.getCorreo())) {

            throw new IllegalArgumentException(
                "El correo electrónico ya está registrado"
            );
        }

        entrenadorExistente.setNombre(datosActualizados.getNombre());
        entrenadorExistente.setApellido(datosActualizados.getApellido());
        entrenadorExistente.setCorreo(datosActualizados.getCorreo());
        entrenadorExistente.setTelefono(datosActualizados.getTelefono());
        entrenadorExistente.setEspecialidad(datosActualizados.getEspecialidad());

        return toDto(entrenadorRepository.save(entrenadorExistente));
    }

    // Dar de baja a un entrenador
    public entrenadorDto darDeBaja(String id) {

        Entrenador entrenador = buscarModeloPorId(id);

        List<Socio> sociosAsignados =
            socioRepository.findByEntrenadorId(entrenador.getId());

        if (!sociosAsignados.isEmpty()) {
            throw new IllegalArgumentException(
                "No se puede dar de baja al entrenador porque tiene socios asignados"
            );
        }

        entrenador.setEstado(EstadoEntrenador.INACTIVO);

        return toDto(entrenadorRepository.save(entrenador));
    }

    public entrenadorDto reactivarEntrenador(String id) {
        Entrenador entrenador = buscarModeloPorId(id);
        entrenador.setEstado(EstadoEntrenador.ACTIVO);
        return toDto(entrenadorRepository.save(entrenador));
    }

    // Consultar socios asignados a un entrenador
    public List<socioDto> consultarSociosAsignados(String idEntrenador) {

        Entrenador entrenador = buscarModeloPorId(idEntrenador);

        return socioToDtoList(socioRepository.findByEntrenadorId(entrenador.getId()));
    }

    // Comprobar si existe un correo
    public boolean existeCorreo(String correo) {
        return entrenadorRepository.existsByCorreo(correo);
    }

    private Entrenador buscarModeloPorId(String id) {
        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del entrenador no es válido");
        }
        return entrenadorRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new IllegalArgumentException("No se encontró el entrenador"));
    }

    private Entrenador toModel(entrenadorDto dto) {
        Entrenador entrenador = new Entrenador();
        entrenador.setId(dto.getId());
        entrenador.setNombre(dto.getNombre());
        entrenador.setApellido(dto.getApellido());
        entrenador.setCorreo(dto.getCorreo());
        entrenador.setTelefono(dto.getTelefono());
        entrenador.setEspecialidad(dto.getEspecialidad());
        entrenador.setFechaRegistro(dto.getFechaRegistro());
        entrenador.setEstado(dto.getEstado());
        return entrenador;
    }

    private entrenadorDto toDto(Entrenador entrenador) {
        entrenadorDto dto = new entrenadorDto();
        dto.setId(entrenador.getId());
        dto.setNombre(entrenador.getNombre());
        dto.setApellido(entrenador.getApellido());
        dto.setCorreo(entrenador.getCorreo());
        dto.setTelefono(entrenador.getTelefono());
        dto.setEspecialidad(entrenador.getEspecialidad());
        dto.setFechaRegistro(entrenador.getFechaRegistro());
        dto.setEstado(entrenador.getEstado());
        return dto;
    }

    private List<entrenadorDto> toDtoList(List<Entrenador> entrenadores) {
        List<entrenadorDto> dtos = new ArrayList<>();
        for (Entrenador entrenador : entrenadores) {
            dtos.add(toDto(entrenador));
        }
        return dtos;
    }

    private List<socioDto> socioToDtoList(List<Socio> socios) {
        List<socioDto> dtos = new ArrayList<>();
        for (Socio socio : socios) {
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
            dtos.add(dto);
        }
        return dtos;
    }
    public socioDto asignarSocio(String idSocio, String idEntrenador) {
        Socio socio = buscarSocioPorId(idSocio);
        Entrenador entrenador = buscarModeloPorId(idEntrenador);

        if (entrenador.getEstado() != EstadoEntrenador.ACTIVO) {
            throw new IllegalArgumentException(
                "No se puede asignar un socio a un entrenador inactivo"
            );
        }
        if (socio.getEntrenadorId() != null) {
            throw new IllegalArgumentException(
                "El socio ya está asignado a un entrenador"
            );
        }

        socio.setEntrenadorId(entrenador.getId());
        return toSocioDto(socioRepository.save(socio));
    }

    public socioDto quitarAsignacion(String idSocio) {
        Socio socio = buscarSocioPorId(idSocio);
        socio.setEntrenadorId(null);
        return toSocioDto(socioRepository.save(socio));
    }

    public List<socioDto> listarSociosDisponibles() {
        return socioToDtoList(socioRepository.findByEntrenadorIdIsNull());
    }

    private Socio buscarSocioPorId(String id) {
        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("El ID del socio no es válido");
        }
        return socioRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new IllegalArgumentException("No se encontró el socio"));
    }

    private socioDto toSocioDto(Socio socio) {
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

}