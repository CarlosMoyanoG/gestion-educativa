package ec.edu.ups.gestioneducativa.personas.dto;

import java.time.LocalDate;

public record GrupoDocenteResponse(
        Integer idGrupo,
        String codigoGrupo,
        String modalidad,
        Integer cupo,
        Integer cuposDisponibles,
        Integer idAsignatura,
        String codigoAsignatura,
        String nombreAsignatura,
        Integer idPeriodo,
        String codigoPeriodo,
        String rol,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin
) {
}