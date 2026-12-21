package ec.edu.ups.gestioneducativa.personas.dto;

public record FichaDocenteResponse(
        String idDocente,
        String nombres,
        String apellidos,
        String correo,
        String estado,
        String areaAcademica,
        String cedula
) {
}