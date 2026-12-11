package itses.edu.marg.gymcontrol.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.PlanDto;
import itses.edu.marg.gymcontrol.model.Plan;
import itses.edu.marg.gymcontrol.repository.PlanRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;

    public List<PlanDto> listar() {
        return planRepository.findAll().stream().map(this::toDto).toList();
    }

    public PlanDto buscarPorId(String id) {
        return planRepository.findById(id).map(this::toDto).orElse(null);
    }

    public void crear(PlanDto dto) {
        if (planRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe un plan con ese nombre");
        }
        Plan plan = new Plan();
        copiarDatos(dto, plan);
        planRepository.save(plan);
    }

    public void actualizar(String id, PlanDto dto) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El plan no existe"));

        boolean cambioNombre = !plan.getNombre().equalsIgnoreCase(dto.getNombre());
        if (cambioNombre && planRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe un plan con ese nombre");
        }
        copiarDatos(dto, plan);
        planRepository.save(plan);
    }

    public void eliminar(String id) {
        planRepository.deleteById(id);
    }

    private void copiarDatos(PlanDto dto, Plan plan) {
        plan.setNombre(dto.getNombre());
        plan.setPrecio(dto.getPrecio());
        plan.setDuracionDias(dto.getDuracionDias());
        plan.setDescripcion(dto.getDescripcion());
    }

    private PlanDto toDto(Plan plan) {
        PlanDto dto = new PlanDto();
        dto.setId(plan.getId());
        dto.setNombre(plan.getNombre());
        dto.setPrecio(plan.getPrecio());
        dto.setDuracionDias(plan.getDuracionDias());
        dto.setDescripcion(plan.getDescripcion());
        return dto;
    }
}
