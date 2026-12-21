
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.util.List;

public record GrupoOfertaResponse(
        Integer idGrupo,
        String codigoGrupo,
        Integer idAsignatura,
        String codigoAsignatura,
        String nombreAsignatura,
        String modalidad,
        Integer cupo,
        Integer cuposDisponibles,
        List<DocenteOfertaResponse> docentes,
        List<HorarioOfertaResponse> horarios
) {
    public GrupoOfertaResponse {
        docentes = List.copyOf(docentes);
        horarios = List.copyOf(horarios);
    }
}
