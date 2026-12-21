package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearPlanEstudioRequest(

        @NotBlank
        @Size(max = 15)
        String codigo,

        @NotNull
        LocalDate vigenciaInicio,

        @NotNull
        LocalDate vigenciaFin
) {
}