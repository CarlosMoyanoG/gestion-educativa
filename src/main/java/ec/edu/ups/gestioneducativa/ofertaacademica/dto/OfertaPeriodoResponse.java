
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;
import java.util.List;

public record OfertaPeriodoResponse(
        Integer idPeriodo,
        String codigoPeriodo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<GrupoOfertaResponse> grupos
) {
    public OfertaPeriodoResponse {
        grupos = List.copyOf(grupos);
    }
}
