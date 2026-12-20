package ec.edu.ups.gestioneducativa.personas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearDocenteRequest(

        @NotBlank(message = "El identificador del docente es obligatorio")
        @Size(max = 20, message = "El identificador no puede superar los 20 caracteres")
        String idDocente,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 80, message = "Los nombres no pueden superar los 80 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 80, message = "Los apellidos no pueden superar los 80 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
        String correo,

        @NotBlank(message = "El estado es obligatorio")
        String estado,

        @NotBlank(message = "El área académica es obligatoria")
        @Size(max = 80, message = "El área académica no puede superar los 80 caracteres")
        String areaAcademica,

        @Size(max = 10, message = "La cédula no puede superar los 10 caracteres")
        String cedula

) {}