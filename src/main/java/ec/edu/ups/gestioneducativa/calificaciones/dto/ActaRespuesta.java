package ec.edu.ups.gestioneducativa.calificaciones.dto;

import java.time.OffsetDateTime;

public record ActaRespuesta(Integer idActa, Integer idGrupo, Integer idConfiguracion, String estado,
        OffsetDateTime fechaCierre, Integer notasPendientes) { }
