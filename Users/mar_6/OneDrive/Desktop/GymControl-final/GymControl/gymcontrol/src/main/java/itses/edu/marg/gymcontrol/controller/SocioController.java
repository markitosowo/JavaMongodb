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

import itses.edu.marg.gymcontrol.dto.SocioDto;
import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.service.EntrenadorService;
import itses.edu.marg.gymcontrol.service.PagoService;
import itses.edu.marg.gymcontrol.service.PlanService;
import itses.edu.marg.gymcontrol.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// [REQUISITO - CRUD] Crear, Leer, Actualizar y Eliminar socios desde la interfaz web.
@Controller
@RequestMapping("/socios")
@RequiredArgsConstructor
public class SocioController {

    private final SocioService socioService;
    private final EntrenadorService entrenadorService;
    private final PlanService planService;
    private final PagoService pagoService;

    // GET /socios?texto=ana&estado=ACTIVO  -> tabla con buscador y filtro
    // [REQUISITO - CRUD] LEER: lista
    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) Estado estado,
                         Model model) {
        model.addAttribute("socios", socioService.buscar(texto, estado));
        model.addAttribute("texto", texto);
        model.addAttribute("estadoSel", estado);
        model.addAttribute("estados", Estado.values());
        return "socios/lista";
    }

    // [REQUISITO - CRUD] CREAR: formulario vacío
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("socio", new SocioDto());
        cargarListas(model);
        return "socios/formulario";
    }

    // [REQUISITO - CRUD] ACTUALIZAR: formulario con los datos actuales
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable String id, Model model, RedirectAttributes flash) {
        SocioDto socio = socioService.buscarPorId(id);
        if (socio == null) {
            flash.addFlashAttribute("error", "El socio no existe");
            return "redirect:/socios";
        }
        model.addAttribute("socio", socio);
        cargarListas(model);
        return "socios/formulario";
    }

    // Crea si no trae id, actualiza si trae id.
    // [REQUISITO - CRUD] CREAR (sin id) o ACTUALIZAR (con id): guarda el formulario
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("socio") SocioDto socio,
                          BindingResult errores,
                          Model model,
                          RedirectAttributes flash) {
        if (errores.hasErrors()) {
            cargarListas(model);
            return "socios/formulario";
        }
        try {
            if (socio.getId() == null || socio.getId().isBlank()) {
                socioService.crear(socio);
                flash.addFlashAttribute("mensaje", "Socio registrado correctamente");
            } else {
                socioService.actualizar(socio.getId(), socio);
                flash.addFlashAttribute("mensaje", "Socio actualizado correctamente");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            cargarListas(model);
            return "socios/formulario";
        }
        return "redirect:/socios";
    }

    // Detalle: datos + membresía + entrenador + historial de pagos
    // [REQUISITO - CRUD] LEER: detalle de un registro
    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable String id, Model model, RedirectAttributes flash) {
        SocioDto socio = socioService.buscarPorId(id);
        if (socio == null) {
            flash.addFlashAttribute("error", "El socio no existe");
            return "redirect:/socios";
        }
        model.addAttribute("socio", socio);
        if (socio.getEntrenadorId() != null) {
            model.addAttribute("entrenador", entrenadorService.buscarPorId(socio.getEntrenadorId()));
        }
        model.addAttribute("pagos", pagoService.historialDeSocio(id));
        return "socios/detalle";
    }

    // [REQUISITO - CRUD] ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        socioService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Socio eliminado correctamente");
        return "redirect:/socios";
    }

    private void cargarListas(Model model) {
        model.addAttribute("estados", Estado.values());
        model.addAttribute("entrenadores", entrenadorService.listar());
        model.addAttribute("planes", planService.listar());
    }
}
