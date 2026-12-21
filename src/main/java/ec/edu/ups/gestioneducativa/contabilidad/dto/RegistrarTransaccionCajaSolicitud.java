package ec.edu.ups.gestioneducativa.contabilidad.dto;

import ec.edu.ups.gestioneducativa.contabilidad.model.TipoTransaccionCaja;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record RegistrarTransaccionCajaSolicitud(
        @NotNull UUID idTransaccion,
        @NotNull TipoTransaccionCaja tipo,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 8, fraction = 2) BigDecimal importe,
        @NotBlank @Size(max = 60) String concepto,
        @NotBlank @Size(max = 255) String respaldo,
        @NotNull Boolean servicioEducativo,
        @Valid ComprobanteCajaSolicitud comprobante) {
}
