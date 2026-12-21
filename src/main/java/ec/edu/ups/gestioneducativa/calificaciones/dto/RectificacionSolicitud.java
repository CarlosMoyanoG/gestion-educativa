package ec.edu.ups.gestioneducativa.calificaciones.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RectificacionSolicitud(
        @NotNull @Digits(integer = 3, fraction = 2) BigDecimal nuevoValor,
        @NotBlank @Size(max = 500) String motivo) { }
