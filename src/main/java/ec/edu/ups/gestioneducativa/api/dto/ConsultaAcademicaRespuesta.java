package ec.edu.ups.gestioneducativa.api.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ConsultaAcademicaRespuesta(String idSolicitud, OffsetDateTime consultadoEn,
                                        String idEstudiante, Integer idPeriodo,
                                        List<AsignaturaAcademicaRespuesta> asignaturas) {
    public ConsultaAcademicaRespuesta { asignaturas = List.copyOf(asignaturas); }
}
