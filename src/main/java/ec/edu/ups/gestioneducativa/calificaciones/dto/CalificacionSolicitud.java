package ec.edu.ups.gestioneducativa.calificaciones.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CalificacionSolicitud(@NotNull @Digits(integer = 3, fraction = 2) BigDecimal valor) { }
