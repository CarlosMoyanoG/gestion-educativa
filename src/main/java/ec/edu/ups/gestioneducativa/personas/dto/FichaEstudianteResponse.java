package ec.edu.ups.gestioneducativa.personas.dto;

import java.time.LocalDate;

public record FichaEstudianteResponse(
        String idEstudiante,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String correo,
        String telefono,
        String cedula,
        String tipoDocumento,
        String numeroDocumento,
        String estadoInscripcion
) {
}