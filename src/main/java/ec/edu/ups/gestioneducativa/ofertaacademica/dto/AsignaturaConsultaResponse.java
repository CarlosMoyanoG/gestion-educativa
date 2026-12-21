package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;

public record AsignaturaConsultaResponse(
        String codigo,
        String nombre,
        Integer cargaHoraria,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin
) {
}