package itses.edu.marg.gymcontrol.controller;

import java.time.LocalDate;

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

import itses.edu.marg.gymcontrol.dto.PagoDto;
import itses.edu.marg.gymcontrol.model.MetodoPago;
import itses.edu.marg.gymcontrol.service.PagoService;
import itses.edu.marg.gymcontrol.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// [REQUISITO - CRUD] Crear, Leer, Actualizar y Eliminar pagos desde la interfaz web.
@Controller
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;
    private final SocioService socioService;

    // GET /pagos?metodo=EFECTIVO
    // [REQUISITO - CRUD] LEER: lista
    @GetMapping
    public String listar(@RequestParam(required = false) MetodoPago metodo, Model model) {
        model.addAttribute("pagos", pagoService.buscar(metodo));
        model.addAttribute("metodoSel", metodo);
        model.addAttribute("metodos", MetodoPago.values());
        return "pagos/lista";
    }

    // GET /pagos/nuevo?socioId=...  (el socioId es opcional, viene desde el detalle del socio)
    // [REQUISITO - CRUD] CREAR: formulario vacío
    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) String socioId, Model model) {
        PagoDto pago = new PagoDto();
        pago.setFecha(LocalDate.now());
        pago.setSocioId(socioId);
        model.addAttribute("pago", pago);
        cargarListas(model);
        return "pagos/formulario";
    }

    // [REQUISITO - CRUD] ACTUALIZAR: formulario con los datos actuales
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable String id, Model model, RedirectAttributes flash) {
        PagoDto pago = pagoService.buscarPorId(id);
        if (pago == null) {
            flash.addFlashAttribute("error", "El pago no existe");
            return "redirect:/pagos";
        }
        model.addAttribute("pago", pago);
        cargarListas(model);
        return "pagos/formulario";
    }

    // [REQUISITO - CRUD] CREAR (sin id) o ACTUALIZAR (con id): guarda el formulario
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pago") PagoDto pago,
                          BindingResult errores,
                          Model model,
                          RedirectAttributes flash) {
        if (errores.hasErrors()) {
            cargarListas(model);
            return "pagos/formulario";
        }
        try {
            if (pago.getId() == null || pago.getId().isBlank()) {
                pagoService.crear(pago);
                flash.addFlashAttribute("mensaje", "Pago registrado correctamente");
            } else {
                pagoService.actualizar(pago.getId(), pago);
                flash.addFlashAttribute("mensaje", "Pago actualizado correctamente");
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            cargarListas(model);
            return "pagos/formulario";
        }
        return "redirect:/pagos";
    }

    // [REQUISITO - CRUD] ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        pagoService.eliminar(id);
        flash.addFlashAttribute("mensaje", "Pago eliminado correctamente");
        return "redirect:/pagos";
    }

    private void cargarListas(Model model) {
        model.addAttribute("socios", socioService.listar());
        model.addAttribute("metodos", MetodoPago.values());
    }
}
