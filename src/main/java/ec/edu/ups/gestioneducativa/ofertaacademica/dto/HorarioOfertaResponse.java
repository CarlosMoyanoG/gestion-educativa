
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record HorarioOfertaResponse(
        Integer idSesion,
        Short diaSemana,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalTime horaInicio,
        LocalTime horaFin,
        Boolean presencial,
        Integer idEspacio,
        String codigoEspacio
) {
}
