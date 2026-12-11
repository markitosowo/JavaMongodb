package itses.edu.marg.gymcontrol.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itses.edu.marg.gymcontrol.dto.PagoDto;
import itses.edu.marg.gymcontrol.model.MetodoPago;
import itses.edu.marg.gymcontrol.model.Pago;
import itses.edu.marg.gymcontrol.model.Socio;
import itses.edu.marg.gymcontrol.repository.PagoRepository;
import itses.edu.marg.gymcontrol.repository.SocioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final SocioRepository socioRepository;

    public List<PagoDto> listar() {
        return pagoRepository.findAll().stream().map(this::toDto).toList();
    }

    // Filtro por método de pago (si viene null, regresa todos).
    public List<PagoDto> buscar(MetodoPago metodo) {
        if (metodo == null) {
            return listar();
        }
        return pagoRepository.buscarPorMetodo(metodo).stream().map(this::toDto).toList();
    }

    public List<PagoDto> historialDeSocio(String socioId) {
        return pagoRepository.historialDeSocio(socioId).stream().map(this::toDto).toList();
    }

    public PagoDto buscarPorId(String id) {
        return pagoRepository.findById(id).map(this::toDto).orElse(null);
    }

    public void crear(PagoDto dto) {
        Pago pago = new Pago();
        copiarDatos(dto, pago);
        pagoRepository.save(pago);
    }

    public void actualizar(String id, PagoDto dto) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El pago no existe"));
        copiarDatos(dto, pago);
        pagoRepository.save(pago);
    }

    public void eliminar(String id) {
        pagoRepository.deleteById(id);
    }

    private void copiarDatos(PagoDto dto, Pago pago) {
        Socio socio = socioRepository.findById(dto.getSocioId())
                .orElseThrow(() -> new IllegalArgumentException("El socio no existe"));

        pago.setSocioId(socio.getId());
        pago.setNombreSocio(socio.getNombre() + " " + socio.getApellido());
        pago.setMonto(dto.getMonto());
        pago.setFecha(dto.getFecha());
        pago.setMetodo(dto.getMetodo());
        pago.setConcepto(dto.getConcepto());
    }

    private PagoDto toDto(Pago pago) {
        PagoDto dto = new PagoDto();
        dto.setId(pago.getId());
        dto.setSocioId(pago.getSocioId());
        dto.setNombreSocio(pago.getNombreSocio());
        dto.setMonto(pago.getMonto());
        dto.setFecha(pago.getFecha());
        dto.setMetodo(pago.getMetodo());
        dto.setConcepto(pago.getConcepto());
        return dto;
    }
}
