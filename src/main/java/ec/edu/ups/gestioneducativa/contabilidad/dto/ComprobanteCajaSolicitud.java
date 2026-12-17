package ec.edu.ups.gestioneducativa.contabilidad.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record ComprobanteCajaSolicitud(
        @NotBlank @Size(max = 20) String numero,
        @Size(max = 20) String idEstudiante,
        @NotBlank @Size(max = 120) String adquirente,
        @NotEmpty List<@NotNull @Valid LineaSolicitud> lineas,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) BigDecimal total) {
    public ComprobanteCajaSolicitud {
        if (lineas != null) lineas = Collections.unmodifiableList(new ArrayList<>(lineas));
    }

    public record LineaSolicitud(@Positive Integer idRubro,
                                 @NotBlank @Size(max = 120) String concepto,
                                 @NotNull @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal valor) {
    }
}
