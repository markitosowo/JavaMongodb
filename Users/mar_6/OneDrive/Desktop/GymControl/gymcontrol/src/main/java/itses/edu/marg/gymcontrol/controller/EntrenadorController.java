package itses.edu.marg.gymcontrol.controller;

import itses.edu.marg.gymcontrol.dto.entrenadorDto;
import itses.edu.marg.gymcontrol.service.EntrenadorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenadores")
public class EntrenadorController {

    private final EntrenadorService entrenadorService;

    public EntrenadorController(EntrenadorService entrenadorService) {
        this.entrenadorService = entrenadorService;
    }

    @GetMapping
    public String listarEntrenadores(Model model) {
        model.addAttribute("entrenadores", entrenadorService.listarEntrenadores());
        return "entrenadores/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("entrenadorDto", new entrenadorDto());
        return "entrenadores/formulario";
    }

    @PostMapping("/guardar")
    public String registrarEntrenador(
            @Valid @ModelAttribute("entrenadorDto") entrenadorDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "entrenadores/formulario";
        }

        try {
            entrenadorService.registrarEntrenador(dto);
            redirectAttributes.addFlashAttribute("mensaje", "Entrenador registrado correctamente");
            return "redirect:/entrenadores";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "entrenadores/formulario";
        }
    }

    @GetMapping("/{id}")
    public String verDetalle(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("entrenadorDto", entrenadorService.buscarPorId(id));
            model.addAttribute("socios", entrenadorService.consultarSociosAsignados(id));
            return "entrenadores/detalle";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/entrenadores";
        }
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("entrenadorDto", entrenadorService.buscarPorId(id));
            return "entrenadores/formulario";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/entrenadores";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarEntrenador(
            @PathVariable String id,
            @Valid @ModelAttribute("entrenadorDto") entrenadorDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "entrenadores/formulario";
        }

        try {
            entrenadorService.actualizarEntrenador(id, dto);
            redirectAttributes.addFlashAttribute("mensaje", "Entrenador actualizado correctamente");
            return "redirect:/entrenadores/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "entrenadores/formulario";
        }
    }

    @PostMapping("/dar-de-baja/{id}")
    public String darDeBaja(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        try {
            entrenadorService.darDeBaja(id);
            redirectAttributes.addFlashAttribute("mensaje", "Entrenador dado de baja correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/entrenadores";
    }

    @PostMapping("/reactivar/{id}")
    public String reactivarEntrenador(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        try {
            entrenadorService.reactivarEntrenador(id);
            redirectAttributes.addFlashAttribute(
                "mensaje",
                "Entrenador reactivado correctamente"
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/entrenadores";
    }

    @GetMapping("/{id}/socios")
    public String mostrarSocios(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("entrenadorDto", entrenadorService.buscarPorId(id));
            model.addAttribute("sociosAsignados", entrenadorService.consultarSociosAsignados(id));
            model.addAttribute("sociosDisponibles", entrenadorService.listarSociosDisponibles());
            return "entrenadores/socios-asignados";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/entrenadores";
        }
    }

    @PostMapping("/{id}/asignar-socio")
    public String asignarSocio(
            @PathVariable String id,
            @RequestParam String socioId,
            RedirectAttributes redirectAttributes) {
        try {
            entrenadorService.asignarSocio(socioId, id);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/entrenadores/" + id + "/socios";
    }

    @PostMapping("/{id}/quitar-socio")
    public String quitarAsignacion(
            @PathVariable String id,
            @RequestParam String socioId,
            RedirectAttributes redirectAttributes) {
        try {
            entrenadorService.quitarAsignacion(socioId);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/entrenadores/" + id + "/socios";
    }
}
