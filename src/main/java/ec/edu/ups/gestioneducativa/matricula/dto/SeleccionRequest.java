package ec.edu.ups.gestioneducativa.matricula.dto;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record SeleccionRequest(
        @Schema(example = "EST-01") @NotBlank @Size(max = 20) String idEstudiante,
        @Schema(example = "1") @NotNull @Positive Integer idPeriodo,
        @Schema(example = "[12,15]") @NotEmpty List<@NotNull @Positive Integer> grupos) {}
