package ec.edu.ups.gestioneducativa.ofertaacademica.dto;

public record AsignaturaResponse(
        Integer idAsignatura,
        Integer idNivel,
        String codigo,
        String nombre,
        Integer cargaHoraria
) {}