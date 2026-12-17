package ec.edu.ups.gestioneducativa.seguridad.dto;

public record PermisoPerfilResponse(
    Integer idPerfil,
    String modulo,
    Boolean leer,
    Boolean crear,
    Boolean editar,
    Boolean aprobar
) {}