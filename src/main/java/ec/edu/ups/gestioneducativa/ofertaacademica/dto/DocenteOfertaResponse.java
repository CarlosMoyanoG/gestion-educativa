
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;

public record DocenteOfertaResponse(
        String idDocente,
        String nombres,
        String apellidos,
        String rol,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin
) {
}
