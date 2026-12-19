
package ec.edu.ups.gestioneducativa.configuracion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearPeriodoRequest(

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 15, message = "El código no puede superar los 15 caracteres")
        String codigo,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaFin,

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "ACTIVO|INACTIVO",
                message = "El estado debe ser ACTIVO o INACTIVO")
        String estado

) {}
