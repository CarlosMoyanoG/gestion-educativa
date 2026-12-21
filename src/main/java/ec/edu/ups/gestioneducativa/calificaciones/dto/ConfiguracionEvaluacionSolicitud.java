package ec.edu.ups.gestioneducativa.calificaciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record ConfiguracionEvaluacionSolicitud(
        @NotNull @Digits(integer = 3, fraction = 2) BigDecimal escalaMin,
        @NotNull @Digits(integer = 3, fraction = 2) BigDecimal escalaMax,
        @NotEmpty List<@Valid ComponenteEvaluacionSolicitud> componentes) { }
