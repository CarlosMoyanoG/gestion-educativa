package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

public record GrupoResponse(
        Integer idGrupo,
        Integer idAsignatura,
        Integer idPeriodo,
        String codigo,
        String modalidad,
        Integer cupo,
        Integer cuposDisponibles
) {
}
