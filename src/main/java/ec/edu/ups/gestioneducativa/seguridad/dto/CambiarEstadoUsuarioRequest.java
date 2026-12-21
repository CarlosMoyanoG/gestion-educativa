package ec.edu.ups.gestioneducativa.seguridad.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoUsuarioRequest(

    @NotNull
    Boolean activo

) {}