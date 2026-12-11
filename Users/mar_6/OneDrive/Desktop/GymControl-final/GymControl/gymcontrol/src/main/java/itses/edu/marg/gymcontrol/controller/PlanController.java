package itses.edu.marg.gymcontrol.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itses.edu.marg.gymcontrol.dto.PlanDto;
import itses.edu.marg.gymcontrol.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// [REQUISITO - CRUD] Crear, Leer, Actualizar y Eliminar planes desde la interfaz web.
@Controller
@RequestMapping("/planes")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // [REQUISITO - CRUD] LEER: lista
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("planes", planService.listar());
        return "planes/lista";
    }

    // [REQUISITO - CRUD] CREAR: formulario vacío
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("plan", new PlanDto());
        return "planes/formulario";
    }

    // [REQUISITO - CRUD] ACTUALIZAR: formulario con los datos actuales
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable String id, Model model, RedirectAttributes flash) {
        PlanDto plan = planService.buscarPorId(id);
        if (plan == null) {
            flash.addFlashAttribute("error", "El plan no existe");
            return "redirect:/planes";
        }
        model.addAttribute("plan", plan);
        return "planes/formulario";
    }

    // [REQUISITO - CRUD] CREAR (sin id) o ACTUALIZAR (con id): guarda el formulario
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("plan") PlanDto plan,
                          BindingResult errores,
                          Model model,
                          RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "planes/formulario";
        }
        try {
            if (plan.getId() == null || plan.getId().isBlank()) {
                planService.crear(plan);
                flash.addFlashAttribute("mensaje", "Plan registrado correctamente");
            } else {
                planService.actualizar(plan.getId(), plan);
                flash.addFlashAttribute("mensaje", "Plan actualizado correctamente");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "planes/formulario";
        }
        return "redirect:/planes";
    }

    // [REQUISITO - CRUD] ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        planService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Plan eliminado correctamente");
        return "redirect:/planes";
    }
}
