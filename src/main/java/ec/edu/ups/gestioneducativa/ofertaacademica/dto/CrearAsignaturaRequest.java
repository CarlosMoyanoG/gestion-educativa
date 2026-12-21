package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CrearAsignaturaRequest(

        @NotNull
        Integer idNivel,

        @NotBlank
        @Size(max = 15)
        String codigo,

        @NotBlank
        @Size(max = 100)
        String nombre,

        @NotNull
        @Positive
        Integer cargaHoraria
) {
}