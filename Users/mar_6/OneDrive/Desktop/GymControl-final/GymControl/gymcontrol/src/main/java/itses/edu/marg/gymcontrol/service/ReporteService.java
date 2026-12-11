package itses.edu.marg.gymcontrol.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.ResumenDto;
import itses.edu.marg.gymcontrol.model.Estado;
import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.repository.PagoRepository;
import itses.edu.marg.gymcontrol.repository.SocioRepository;
import lombok.RequiredArgsConstructor;

// [REQUISITO - Agregaciones] Servicio del reporte estadístico: usa los pipelines de PagoRepository
// y las @Query 4 y 5 de SocioRepository.
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final SocioRepository socioRepository;
    private final PagoRepository pagoRepository;

    public long totalSocios()     { return socioRepository.count(); }
    public long sociosActivos()   { return socioRepository.contarPorEstado(Estado.ACTIVO); }
    public long sociosInactivos() { return socioRepository.contarPorEstado(Estado.INACTIVO); }

    public List<Socio> membresiasVencidas() {
        return socioRepository.buscarMembresiasVencidas(LocalDate.now());
    }

    public List<ResumenDto> ingresosPorMes()    { return pagoRepository.ingresosPorMes(); }
    public List<ResumenDto> ingresosPorMetodo() { return pagoRepository.ingresosPorMetodo(); }

    // Suma de los meses que regresó la agregación.
    public double ingresosTotales() {
        return ingresosPorMes().stream().mapToDouble(ResumenDto::getTotal).sum();
    }
}
