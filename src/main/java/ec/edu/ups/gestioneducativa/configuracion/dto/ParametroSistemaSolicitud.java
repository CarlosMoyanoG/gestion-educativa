package ec.edu.ups.gestioneducativa.configuracion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParametroSistemaSolicitud(@NotBlank @Size(max = 40) String ambito,
        @NotBlank @Size(max = 60) String clave, @NotBlank String valor) { }
