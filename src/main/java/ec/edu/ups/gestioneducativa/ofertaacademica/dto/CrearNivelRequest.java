package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CrearNivelRequest(

        @NotNull
        Integer idPlan,

        @NotNull
        @Positive
        Short numero,

        @NotBlank
        @Size(max = 40)
        String nombre
) {
}