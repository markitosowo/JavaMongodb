package itses.edu.marg.gymcontrol.controller;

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

import itses.edu.marg.gymcontrol.dto.EntrenadorDto;
import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.service.EntrenadorService;
import itses.edu.marg.gymcontrol.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// [REQUISITO - CRUD] Crear, Leer, Actualizar y Eliminar entrenadores desde la interfaz web.
@Controller
@RequestMapping("/entrenadores")
@RequiredArgsConstructor
public class EntrenadorController {

    private final EntrenadorService entrenadorService;
    private final SocioService socioService;

    // GET /entrenadores?especialidad=yoga
    // [REQUISITO - CRUD] LEER: lista
    @GetMapping
    public String listar(@RequestParam(required = false) String especialidad, Model model) {
        model.addAttribute("entrenadores", entrenadorService.buscar(especialidad));
        model.addAttribute("especialidad", especialidad);
        return "entrenadores/lista";
    }

    // [REQUISITO - CRUD] CREAR: formulario vacío
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("entrenador", new EntrenadorDto());
        model.addAttribute("estados", Estado.values());
        return "entrenadores/formulario";
    }

    // [REQUISITO - CRUD] ACTUALIZAR: formulario con los datos actuales
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable String id, Model model, RedirectAttributes flash) {
        EntrenadorDto entrenador = entrenadorService.buscarPorId(id);
        if (entrenador == null) {
            flash.addFlashAttribute("error", "El entrenador no existe");
            return "redirect:/entrenadores";
        }
        model.addAttribute("entrenador", entrenador);
        model.addAttribute("estados", Estado.values());
        return "entrenadores/formulario";
    }

    // [REQUISITO - CRUD] CREAR (sin id) o ACTUALIZAR (con id): guarda el formulario
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("entrenador") EntrenadorDto entrenador,
                          BindingResult errores,
                          Model model,
                          RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("estados", Estado.values());
            return "entrenadores/formulario";
        }
        try {
            if (entrenador.getId() == null || entrenador.getId().isBlank()) {
                entrenadorService.crear(entrenador);
                flash.addFlashAttribute("mensaje", "Entrenador registrado correctamente");
            } else {
                entrenadorService.actualizar(entrenador.getId(), entrenador);
                flash.addFlashAttribute("mensaje", "Entrenador actualizado correctamente");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("estados", Estado.values());
            return "entrenadores/formulario";
        }
        return "redirect:/entrenadores";
    }

    // Detalle + socios asignados
    // [REQUISITO - CRUD] LEER: detalle de un registro
    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable String id, Model model, RedirectAttributes flash) {
        EntrenadorDto entrenador = entrenadorService.buscarPorId(id);
        if (entrenador == null) {
            flash.addFlashAttribute("error", "El entrenador no existe");
            return "redirect:/entrenadores";
        }
        model.addAttribute("entrenador", entrenador);
        model.addAttribute("socios", socioService.buscarPorEntrenador(id));
        return "entrenadores/detalle";
    }

    // [REQUISITO - CRUD] ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        try {
            entrenadorService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Entrenador eliminado correctamente");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/entrenadores";
    }
}
