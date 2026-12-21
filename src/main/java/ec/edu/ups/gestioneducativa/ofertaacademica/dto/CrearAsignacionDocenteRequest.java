
package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearAsignacionDocenteRequest(

        @NotNull
        Integer idGrupo,

        @NotBlank
        @Size(max = 20)
        String idDocente,

        @NotBlank
        @Size(max = 40)
        String rol,

        @NotNull
        LocalDate vigenciaInicio,

        @NotNull
        LocalDate vigenciaFin
) {
}
