package ec.edu.ups.gestioneducativa.horarios.dto;

import java.time.LocalDate;
import java.util.List;

public record HorarioResponse(
        Integer idPeriodo,
        String codigoPeriodo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<HorarioSesionResponse> sesiones
) {
    public HorarioResponse {
        sesiones = List.copyOf(sesiones);
    }
}