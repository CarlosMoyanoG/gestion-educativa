package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public record CrearSesionRequest(

        @NotNull
        Integer idGrupo,

        Integer idEspacio,

        @NotNull
        @Min(1)
        @Max(7)
        Short diaSemana,

        @NotNull
        LocalDate fechaInicio,

        @NotNull
        LocalDate fechaFin,

        @NotNull
        LocalTime horaInicio,

        @NotNull
        LocalTime horaFin,

        @NotNull
        Boolean presencial
) {
}