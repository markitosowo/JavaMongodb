package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.SocioDto;
import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.model.Membresia;
import itses.edu.marg.gymcontrol.model.Plan;
import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.repository.PlanRepository;
import itses.edu.marg.gymcontrol.repository.SocioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SocioService {

    private final SocioRepository socioRepository;
    private final PlanRepository planRepository;

    public List<SocioDto> listar() {
        return toDtoList(socioRepository.findAll());
    }

    // Buscador + filtro: si escriben texto busca por nombre; si eligen estado filtra; si no, todos.
    public List<SocioDto> buscar(String texto, Estado estado) {
        if (texto != null && !texto.isBlank()) {
            return toDtoList(socioRepository.buscarPorNombre(texto.trim()));
        }
        if (estado != null) {
            return toDtoList(socioRepository.buscarPorEstado(estado));
        }
        return listar();
    }

    public List<SocioDto> buscarPorEntrenador(String entrenadorId) {
        return toDtoList(socioRepository.buscarPorEntrenador(entrenadorId));
    }

    public SocioDto buscarPorId(String id) {
        return socioRepository.findById(id).map(this::toDto).orElse(null);
    }

    public void crear(SocioDto dto) {
        if (socioRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un socio con ese correo");
        }
        Socio socio = new Socio();
        copiarDatos(dto, socio);
        socio.setFechaRegistro(LocalDate.now());
        socioRepository.save(socio);
    }

    public void actualizar(String id, SocioDto dto) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El socio no existe"));

        boolean cambioCorreo = !socio.getCorreo().equalsIgnoreCase(dto.getCorreo());
        if (cambioCorreo && socioRepository.existsByCorreo(dto.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un socio con ese correo");
        }
        copiarDatos(dto, socio);
        socioRepository.save(socio);
    }

    public void eliminar(String id) {
        socioRepository.deleteById(id);
    }

    // ---------- Lógica de la membresía (documento embebido) ----------

    private void copiarDatos(SocioDto dto, Socio socio) {
        socio.setNombre(dto.getNombre());
        socio.setApellido(dto.getApellido());
        socio.setCorreo(dto.getCorreo());
        socio.setTelefono(dto.getTelefono());
        socio.setEstado(dto.getEstado());
        socio.setEntrenadorId(vacioANull(dto.getEntrenadorId()));

        String planId = vacioANull(dto.getPlanId());

        if (planId == null) {
            socio.setMembresia(null);                       // sin membresía
        } else if (socio.getMembresia() == null
                || !planId.equals(socio.getMembresia().getPlanId())) {
            socio.setMembresia(crearMembresia(planId));     // plan nuevo -> empieza hoy
        }
        // si eligió el mismo plan que ya tenía, se deja igual
    }

    private Membresia crearMembresia(String planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("El plan no existe"));

        Membresia m = new Membresia();
        m.setPlanId(plan.getId());
        m.setNombrePlan(plan.getNombre());
        m.setPrecio(plan.getPrecio());
        m.setFechaInicio(LocalDate.now());
        m.setFechaFin(LocalDate.now().plusDays(plan.getDuracionDias()));
        return m;
    }

    // ---------- Conversión Model -> DTO ----------

    private SocioDto toDto(Socio socio) {
        SocioDto dto = new SocioDto();
        dto.setId(socio.getId());
        dto.setNombre(socio.getNombre());
        dto.setApellido(socio.getApellido());
        dto.setCorreo(socio.getCorreo());
        dto.setTelefono(socio.getTelefono());
        dto.setFechaRegistro(socio.getFechaRegistro());
        dto.setEstado(socio.getEstado());
        dto.setEntrenadorId(socio.getEntrenadorId());
        dto.setMembresia(socio.getMembresia());
        if (socio.getMembresia() != null) {
            dto.setPlanId(socio.getMembresia().getPlanId());
        }
        return dto;
    }

    private List<SocioDto> toDtoList(List<Socio> socios) {
        return socios.stream().map(this::toDto).toList();
    }

    // Los <select> mandan "" cuando eliges "Sin ...".
    private String vacioANull(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor;
    }
}
