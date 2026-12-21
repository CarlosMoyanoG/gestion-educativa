package ec.edu.ups.gestioneducativa.seguridad.dto;

import jakarta.validation.constraints.NotNull;

public record ActualizarPermisoRequest(

    @NotNull
    Boolean leer,

    @NotNull
    Boolean crear,

    @NotNull
    Boolean editar,

    @NotNull
    Boolean aprobar

) {}