package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;

public record PlanEstudioResponse(
        Integer idPlan,
        String codigo,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin
) {}