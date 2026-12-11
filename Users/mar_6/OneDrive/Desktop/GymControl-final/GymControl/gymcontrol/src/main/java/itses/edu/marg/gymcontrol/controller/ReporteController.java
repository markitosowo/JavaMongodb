package itses.edu.marg.gymcontrol.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import itses.edu.marg.gymcontrol.service.ReporteService;
import lombok.RequiredArgsConstructor;

// [REQUISITO - Agregaciones] Vista estadística /reportes alimentada por Aggregation Pipelines.
@Controller
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/reportes")
    public String reportes(Model model) {
        model.addAttribute("totalSocios", reporteService.totalSocios());
        model.addAttribute("activos", reporteService.sociosActivos());
        model.addAttribute("inactivos", reporteService.sociosInactivos());
        model.addAttribute("ingresosTotales", reporteService.ingresosTotales());
        model.addAttribute("porMes", reporteService.ingresosPorMes());
        model.addAttribute("porMetodo", reporteService.ingresosPorMetodo());
        model.addAttribute("vencidas", reporteService.membresiasVencidas());
        return "reportes/index";
    }
}
