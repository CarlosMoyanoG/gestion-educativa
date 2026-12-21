package ec.edu.ups.gestioneducativa.seguridad.dto;

public record UsuarioResponse(
    Integer idUsuario,
    Integer idPerfil,
    String identificador,
    String nombre,
    String correo,
    Boolean activo
) {}