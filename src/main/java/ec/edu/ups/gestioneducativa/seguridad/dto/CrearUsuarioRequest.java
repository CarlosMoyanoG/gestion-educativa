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
    String contrasena

) {
    @Override
    public String toString() {
        return "CrearUsuarioRequest[contrasena=PROTEGIDA]";
    }
}