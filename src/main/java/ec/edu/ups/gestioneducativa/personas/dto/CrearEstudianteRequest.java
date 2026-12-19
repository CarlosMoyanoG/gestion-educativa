
package ec.edu.ups.gestioneducativa.personas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrearEstudianteRequest(

        @NotBlank(message = "El identificador es obligatorio")
        @Size(max = 20, message = "El identificador no puede superar los 20 caracteres")
        String idEstudiante,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 80, message = "Los nombres no pueden superar los 80 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 80, message = "Los apellidos no pueden superar los 80 caracteres")
        String apellidos,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        LocalDate fechaNacimiento,

        @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
        String correo,

        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
        String telefono,

        @Size(max = 10, message = "La cédula no puede superar los 10 caracteres")
        String cedula,

        @Size(max = 15, message = "El tipo de documento no puede superar los 15 caracteres")
        String tipoDocumento,

        @Size(max = 30, message = "El número de documento no puede superar los 30 caracteres")
        String numeroDocumento

) {}
