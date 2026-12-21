package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SesionResponse(
        Integer idSesion,
        Integer idGrupo,
        Integer idEspacio,
        Short diaSemana,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalTime horaInicio,
        LocalTime horaFin,
        Boolean presencial
) {
}