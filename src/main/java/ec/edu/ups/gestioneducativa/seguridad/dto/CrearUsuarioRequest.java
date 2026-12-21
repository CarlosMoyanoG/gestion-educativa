package ec.edu.ups.gestioneducativa.seguridad.dto;

import jakarta.validation.constraints.*;

public record CrearUsuarioRequest(

    @NotBlank
    @Size(max = 40)
    String identificador,

    @NotBlank
    @Size(max = 120)
    String nombre,

    @NotBlank
    @Email
    @Size(max = 120)
    String correo,

    @NotNull
    @Positive
    Integer idPerfil,

    @NotBlank
    String contrasena,
    @Size(max = 20) @jakarta.validation.constraints.Pattern(regexp = "\\S+") String idEstudiante,
    @Size(max = 20) @jakarta.validation.constraints.Pattern(regexp = "\\S+") String idDocente

) {
    @Override
    public String toString() {
        return "CrearUsuarioRequest[contrasena=PROTEGIDA]";
    }
}