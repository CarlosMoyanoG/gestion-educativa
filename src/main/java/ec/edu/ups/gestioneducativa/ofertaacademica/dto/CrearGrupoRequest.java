package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import ec.edu.ups.gestioneducativa.ofertaacademica.model.ModalidadGrupo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CrearGrupoRequest(

        @NotNull
        Integer idAsignatura,

        @NotNull
        Integer idPeriodo,

        @NotBlank
        @Size(max = 10)
        String codigo,

        @NotNull
        ModalidadGrupo modalidad,

        @NotNull
        @Positive
        Integer cupo
) {
}
