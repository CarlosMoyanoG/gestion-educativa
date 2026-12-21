package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.util.List;

public record CalificacionesRespuesta(Integer idDetalle, Integer idGrupo, Integer idConfiguracion,
        Integer version, List<CalificacionComponenteRespuesta> componentes) {
    public CalificacionesRespuesta { componentes = List.copyOf(componentes); }
}
