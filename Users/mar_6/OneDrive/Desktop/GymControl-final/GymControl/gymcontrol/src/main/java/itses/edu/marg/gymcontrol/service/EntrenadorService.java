package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.EntrenadorDto;
import itses.edu.marg.gymcontrol.model.Entrenador;
import itses.edu.marg.gymcontrol.repository.EntrenadorRepository;
import itses.edu.marg.gymcontrol.repository.SocioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EntrenadorService {

    private final EntrenadorRepository entrenadorRepository;
    private final SocioRepository socioRepository;

    public List<EntrenadorDto> listar() {
        return entrenadorRepository.findAll().stream().map(this::toDto).toList();
    }

    // Filtro por especialidad (si viene vacío, regresa todos).
    public List<EntrenadorDto> buscar(String especialidad) {
        if (especialidad == null || especialidad.isBlank()) {
            return listar();
        }
        return entrenadorRepository.buscarPorEspecialidad(especialidad.trim())
                .stream().map(this::toDto).toList();
    }

    public EntrenadorDto buscarPorId(String id) {
        return entrenadorRepository.findById(id).map(this::toDto).orElse(null);
    }

    public void crear(EntrenadorDto dto) {
        if (entrenadorRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un entrenador con ese correo");
        }
        Entrenador e = new Entrenador();
        copiarDatos(dto, e);
        e.setFechaRegistro(LocalDate.now());
        entrenadorRepository.save(e);
    }

    public void actualizar(String id, EntrenadorDto dto) {
        Entrenador e = entrenadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El entrenador no existe"));

        boolean cambioCorreo = !e.getCorreo().equalsIgnoreCase(dto.getCorreo());
        if (cambioCorreo && entrenadorRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un entrenador con ese correo");
        }
        copiarDatos(dto, e);
        entrenadorRepository.save(e);
    }

    // No se puede eliminar si todavía tiene socios asignados.
    public void eliminar(String id) {
        if (!socioRepository.buscarPorEntrenador(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "No se puede eliminar: el entrenador tiene socios asignados");
        }
        entrenadorRepository.deleteById(id);
    }

    private void copiarDatos(EntrenadorDto dto, Entrenador e) {
        e.setNombre(dto.getNombre());
        e.setApellido(dto.getApellido());
        e.setCorreo(dto.getCorreo());
        e.setTelefono(dto.getTelefono());
        e.setEspecialidad(dto.getEspecialidad());
        e.setEstado(dto.getEstado());
    }

    private EntrenadorDto toDto(Entrenador e) {
        EntrenadorDto dto = new EntrenadorDto();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        dto.setApellido(e.getApellido());
        dto.setCorreo(e.getCorreo());
        dto.setTelefono(e.getTelefono());
        dto.setEspecialidad(e.getEspecialidad());
        dto.setFechaRegistro(e.getFechaRegistro());
        dto.setEstado(e.getEstado());
        return dto;
    }
}
