
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;

public record AsignacionDocenteResponse(

        Integer idAsignacion,
        Integer idGrupo,
        String idDocente,
        String rol,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin
) {
}
