
package itses.edu.marg.gymcontrol.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

import itses.edu.marg.gymcontrol.dto.socioDto;
import itses.edu.marg.gymcontrol.service.socioService;

@Controller
@RequestMapping("/socios")
public class socioController {

    // Servicio encargado de la lógica de los socios.
    private final socioService socioService;

    // Inyección de dependencias mediante constructor.
    public socioController(socioService socioService) {
        this.socioService = socioService;
    }

    // 1. Mostrar todos los socios.
    @GetMapping
    public String listarSocios(Model model) {

        model.addAttribute("socios", socioService.listarSocios());

        return "socios/lista";
    }

    // 2. Mostrar formulario para registrar un socio.
    @GetMapping("/nuevo")
    public String mostrarFormularioRegistro(Model model) {

        model.addAttribute("socio", new socioDto());

        return "socios/formulario";
    }

    // 3. Guardar un nuevo socio.
    @PostMapping("/guardar")
    public String guardarSocio(
            @Valid @ModelAttribute("socio") socioDto socio,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "socios/formulario";
        }

        try {
            socioService.registrarSocio(socio);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Socio registrado correctamente"
            );

            return "redirect:/socios";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/socios/nuevo";
        }
    }

    // 4. Mostrar formulario para editar un socio.
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            socioDto socio = socioService.buscarPorId(id);

            model.addAttribute("socio", socio);

            return "socios/formulario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/socios";
        }
    }

    // 5. Actualizar información de un socio.
    @PostMapping("/actualizar/{id}")
    public String actualizarSocio(
            @PathVariable String id,
            @Valid @ModelAttribute("socio") socioDto socio,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "socios/formulario";
        }

        try {
            socioService.actualizarSocio(id, socio);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Socio actualizado correctamente"
            );

            return "redirect:/socios";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/socios/editar/" + id;
        }
    }

    // 6. Mostrar detalles de un socio.
    @GetMapping("/detalle/{id}")
    public String mostrarDetalle(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            socioDto socio = socioService.buscarPorId(id);

            model.addAttribute("socio", socio);

            return "socios/detalle";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/socios";
        }
    }

    // 7. Dar de baja a un socio (baja lógica).
    @PostMapping("/eliminar/{id}")
    public String eliminarSocio(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {

        try {
            socioService.darDeBaja(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Socio dado de baja correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/socios";
    }

    @PostMapping("/reactivar/{id}")
    public String reactivarSocio(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        try {
            socioService.reactivarSocio(id);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Socio reactivado correctamente"
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/socios";
    }

    // 8. Buscar socios por nombre o apellido.
    @GetMapping("/buscar")
    public String buscarSocios(
            @RequestParam(defaultValue = "") String busqueda,
            Model model) {

        List<socioDto> socios;

        if (busqueda.trim().isEmpty()) {
            socios = socioService.listarSocios();
        } else {
            socios = socioService.buscarPorNombreOApellido(
                    busqueda.trim()
            );
        }

        model.addAttribute("socios", socios);
        model.addAttribute("busqueda", busqueda);

        return "socios/lista";
    }
}
